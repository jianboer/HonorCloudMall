package com.honorcloudmall.search.service.impl;

import com.honorcloudmall.search.service.*;

import com.honorcloudmall.search.service.ProductSearchService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.ProductCatalogClient;
import com.honorcloudmall.search.client.dto.RemoteCatalogProduct;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.mapper.SearchProductIndexMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductSearchServiceImpl implements ProductSearchService {
  private final SearchProductIndexMapper indexMapper;
  private final ProductCatalogClient productCatalogClient;

  public ProductSearchServiceImpl(SearchProductIndexMapper indexMapper, ProductCatalogClient productCatalogClient) {
    this.indexMapper = indexMapper;
    this.productCatalogClient = productCatalogClient;
  }

  @Transactional
  public int importAll() {
    indexMapper.delete(null);
    int total = 0;
    int page = 1;
    final int size = 50;
    while (true) {
      ApiResponse<PageResult<RemoteCatalogProduct>> res = productCatalogClient.catalogPage(page, size);
      if (res == null || res.code() != 0 || res.data() == null) {
        throw new BusinessException(ErrorCodes.INTERNAL, "拉取商品目录失败");
      }
      List<RemoteCatalogProduct> records = res.data().records();
      if (records == null || records.isEmpty()) {
        break;
      }
      for (RemoteCatalogProduct p : records) {
        upsertFromRemote(p);
        total++;
      }
      if (records.size() < size) {
        break;
      }
      page++;
    }
    return total;
  }

  public PageResult<SearchProductIndex> search(
      String keyword,
      Long brandId,
      Long categoryId,
      Long shopId,
      java.math.BigDecimal minPrice,
      java.math.BigDecimal maxPrice,
      Integer sort,
      int page,
      int size) {
    LambdaQueryWrapper<SearchProductIndex> qw = new LambdaQueryWrapper<>();
    if (keyword != null && !keyword.isBlank()) {
      qw.and(w -> w.like(SearchProductIndex::getName, keyword)
          .or()
          .like(SearchProductIndex::getSubtitle, keyword));
    }
    if (brandId != null) {
      qw.eq(SearchProductIndex::getBrandId, brandId);
    }
    if (categoryId != null) {
      qw.eq(SearchProductIndex::getCategoryId, categoryId);
    }
    if (shopId != null) {
      qw.eq(SearchProductIndex::getShopId, shopId);
    }
    if (minPrice != null) {
      qw.ge(SearchProductIndex::getMinPrice, minPrice);
    }
    if (maxPrice != null) {
      qw.le(SearchProductIndex::getMinPrice, maxPrice);
    }
    int sortMode = sort == null ? 0 : sort;
    switch (sortMode) {
      case 1 -> qw.orderByDesc(SearchProductIndex::getIndexedAt);
      case 2 -> qw.orderByDesc(SearchProductIndex::getSalesCount);
      case 3 -> qw.orderByAsc(SearchProductIndex::getMinPrice);
      case 4 -> qw.orderByDesc(SearchProductIndex::getMinPrice);
      default -> qw.orderByDesc(SearchProductIndex::getProductId);
    }
    Page<SearchProductIndex> p = indexMapper.selectPage(Page.of(page, size), qw);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  public void syncProductById(Long productId) {
    if (productId == null) {
      return;
    }
    ApiResponse<RemoteCatalogProduct> res = productCatalogClient.catalogProduct(productId);
    if (res == null || res.code() != 0 || res.data() == null) {
      removeProduct(productId);
      return;
    }
    upsertFromRemote(res.data());
  }

  public void removeProduct(Long productId) {
    if (productId != null) {
      indexMapper.deleteById(productId);
    }
  }

  private void upsertFromRemote(RemoteCatalogProduct p) {
    if (p == null || p.getId() == null) {
      return;
    }
    SearchProductIndex existing = indexMapper.selectById(p.getId());
    SearchProductIndex doc = existing != null ? existing : new SearchProductIndex();
    doc.setProductId(p.getId());
    doc.setName(p.getName());
    doc.setSubtitle(p.getSubtitle());
    doc.setBrandId(p.getBrandId());
    doc.setCategoryId(p.getCategoryId());
    doc.setShopId(p.getShopId());
    doc.setMinPrice(p.getMinPrice());
    doc.setSalesCount(p.getSalesCount() != null ? p.getSalesCount() : 0);
    doc.setCoverUrl(p.getCoverUrl());
    doc.setIndexedAt(LocalDateTime.now());
    if (existing == null) {
      indexMapper.insert(doc);
    } else {
      indexMapper.updateById(doc);
    }
  }
}
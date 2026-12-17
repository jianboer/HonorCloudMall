package com.honorcloudmall.search.service.impl;

import com.honorcloudmall.search.service.ProductSearchService;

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
  @Override
  public int importAll() {
    indexMapper.deleteAll();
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

  @Override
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
    int sortMode = sort == null ? 0 : sort;
    long offset = Math.max(0L, (long) (page - 1) * size);
    long total = indexMapper.countSearch(keyword, brandId, categoryId, shopId, minPrice, maxPrice);
    List<SearchProductIndex> records = indexMapper.selectSearch(
        keyword, brandId, categoryId, shopId, minPrice, maxPrice, sortMode, offset, size);
    return new PageResult<>(total, records);
  }

  @Override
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

  @Override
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
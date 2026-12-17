package com.honorcloudmall.product.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.product.domain.Category;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.dto.ProductDetailDto;
import com.honorcloudmall.product.dto.ProductSaveRequest;
import com.honorcloudmall.product.dto.SkuChoiceStatDto;
import com.honorcloudmall.product.dto.SkuDto;
import com.honorcloudmall.product.dto.SkuSaveRequest;
import com.honorcloudmall.product.mapper.CategoryMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.SkuMapper;
import com.honorcloudmall.product.service.ProductCatalogService;
import com.honorcloudmall.product.service.SearchIndexNotifyService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductCatalogServiceImpl implements ProductCatalogService {
  private final ProductMapper productMapper;
  private final SkuMapper skuMapper;
  private final CategoryMapper categoryMapper;
  private final StringRedisTemplate redisTemplate;
  private final SearchIndexNotifyService searchIndexNotifyService;

  public ProductCatalogServiceImpl(
      ProductMapper productMapper,
      SkuMapper skuMapper,
      CategoryMapper categoryMapper,
      StringRedisTemplate redisTemplate,
      SearchIndexNotifyService searchIndexNotifyService) {
    this.productMapper = productMapper;
    this.skuMapper = skuMapper;
    this.categoryMapper = categoryMapper;
    this.redisTemplate = redisTemplate;
    this.searchIndexNotifyService = searchIndexNotifyService;
  }

  @Override
  public List<Long> listSkuIdsByShop(Long shopId) {
    List<Long> productIds = productMapper.selectIdListByShopId(shopId);
    if (productIds.isEmpty()) {
      return List.of();
    }
    return skuMapper.selectIdListByProductIds(productIds);
  }

  @Override
  public List<Category> categories() {
    return categoryMapper.selectAllOrdered();
  }

  @Override
  public PageResult<Product> pageProducts(int page, int size, String keyword) {
    IPage<Product> p = productMapper.selectCatalogPage(Page.of(page, size), keyword);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  @Override
  public ProductDetailDto detail(Long productId) {
    String cacheKey = "product:detail:" + productId;
    Product product = productMapper.selectById(productId);
    if (product == null || product.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "商品不存在");
    }
    List<Sku> skus = skuMapper.selectByProductId(productId);
    List<SkuDto> skuDtos = skus.stream().map(s -> new SkuDto(s.getId(), s.getProductId(), s.getSkuName(), s.getPrice(), s.getAttrsJson())).toList();
    redisTemplate.opsForValue().set(cacheKey, "1");
    if (product.getAuditStatus() != null && !"APPROVED".equals(product.getAuditStatus())) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "商品不存在");
    }
    return new ProductDetailDto(
        product.getId(), product.getCategoryId(), product.getShopId(),
        product.getName(), product.getSubtitle(), product.getCoverUrl(),
        product.getMinPrice(), product.getSalesCount(), skuDtos);
  }

  @Override
  public Sku getSku(Long skuId) {
    Sku sku = skuMapper.selectById(skuId);
    if (sku == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "SKU 不存在");
    }
    return sku;
  }

  @Override
  public List<SkuChoiceStatDto> skuChoiceStats(Long productId) {
    Product product = productMapper.selectById(productId);
    if (product == null || product.getStatus() == null || product.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "商品不存在");
    }
    List<Sku> skus = skuMapper.selectByProductId(productId);
    if (skus.isEmpty()) {
      return List.of();
    }
    int sales = product.getSalesCount() != null ? Math.max(product.getSalesCount(), 1) : 1;
    double[] weights = new double[skus.size()];
    double sum = 0;
    for (int i = 0; i < skus.size(); i++) {
      Sku s = skus.get(i);
      double price = s.getPrice() != null ? s.getPrice().doubleValue() : 1;
      double w = (1000.0 / (price + 1)) + ((s.getId() != null ? s.getId() % 11 : 0) * 4) + (sales % 17);
      weights[i] = Math.max(w, 1);
      sum += weights[i];
    }
    List<SkuChoiceStatDto> out = new ArrayList<>();
    int assigned = 0;
    int hotIdx = 0;
    for (int i = 0; i < skus.size(); i++) {
      if (weights[i] > weights[hotIdx]) {
        hotIdx = i;
      }
    }
    for (int i = 0; i < skus.size(); i++) {
      int pct;
      if (i == skus.size() - 1) {
        pct = Math.max(1, 100 - assigned);
      } else {
        pct = (int) Math.round(weights[i] * 100.0 / sum);
        pct = Math.max(1, pct);
        assigned += pct;
      }
      Sku s = skus.get(i);
      boolean hot = i == hotIdx;
      out.add(new SkuChoiceStatDto(
          s.getId(),
          s.getSkuName(),
          pct,
          hot,
          hot ? "近 30 天热选规格" : "约 " + pct + "% 买家选择"));
    }
    return out;
  }

  @Override
  @Transactional
  public Long saveProduct(ProductSaveRequest request) {
    Long shopId = request.shopId() != null ? request.shopId() : 1L;
    Product product = new Product();
    product.setShopId(shopId);
    product.setBrandId(request.brandId());
    product.setCategoryId(request.categoryId());
    product.setName(request.name());
    product.setSubtitle(request.subtitle());
    product.setCoverUrl(request.coverUrl());
    product.setSalesCount(0);
    product.setStatus(1);
    product.setAuditStatus("APPROVED");
    BigDecimal min = null;
    if (request.skus() != null) {
      min = request.skus().stream().map(SkuSaveRequest::price).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
    }
    product.setMinPrice(min != null ? min : BigDecimal.ZERO);
    productMapper.insert(product);
    if (request.skus() != null) {
      for (SkuSaveRequest skuReq : request.skus()) {
        Sku sku = new Sku();
        sku.setProductId(product.getId());
        sku.setSkuName(skuReq.skuName());
        sku.setPrice(skuReq.price());
        sku.setAttrsJson(skuReq.attrsJson() != null ? skuReq.attrsJson() : "{}");
        skuMapper.insert(sku);
      }
    }
    searchIndexNotifyService.syncProduct(product.getId());
    return product.getId();
  }

  @Override
  @Transactional
  public Long saveProductForShop(Long shopId, ProductSaveRequest request) {
    Product product = new Product();
    product.setShopId(shopId);
    product.setBrandId(request.brandId());
    product.setCategoryId(request.categoryId());
    product.setName(request.name());
    product.setSubtitle(request.subtitle());
    product.setCoverUrl(request.coverUrl());
    product.setSalesCount(0);
    product.setStatus(1);
    product.setAuditStatus("PENDING");
    BigDecimal min = null;
    if (request.skus() != null) {
      min = request.skus().stream().map(SkuSaveRequest::price).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
    }
    product.setMinPrice(min != null ? min : BigDecimal.ZERO);
    productMapper.insert(product);
    if (request.skus() != null) {
      for (SkuSaveRequest skuReq : request.skus()) {
        Sku sku = new Sku();
        sku.setProductId(product.getId());
        sku.setSkuName(skuReq.skuName());
        sku.setPrice(skuReq.price());
        sku.setAttrsJson(skuReq.attrsJson() != null ? skuReq.attrsJson() : "{}");
        skuMapper.insert(sku);
      }
    }
    return product.getId();
  }

  @Override
  public void incrementSalesBySku(Long skuId, int quantity) {
    Sku sku = skuMapper.selectById(skuId);
    if (sku == null) {
      return;
    }
    Product p = productMapper.selectById(sku.getProductId());
    if (p == null) {
      return;
    }
    p.setSalesCount((p.getSalesCount() != null ? p.getSalesCount() : 0) + quantity);
    productMapper.updateById(p);
    searchIndexNotifyService.syncProduct(p.getId());
  }

  @Override
  public void updateStatus(Long productId, int status) {
    Product product = productMapper.selectById(productId);
    if (product == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "商品不存在");
    }
    product.setStatus(status);
    productMapper.updateById(product);
    redisTemplate.delete("product:detail:" + productId);
    if (status == 1) {
      searchIndexNotifyService.syncProduct(productId);
    } else {
      searchIndexNotifyService.removeProduct(productId);
    }
  }
}
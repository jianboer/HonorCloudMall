package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.product.domain.Category;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.dto.ProductDetailDto;
import com.honorcloudmall.product.dto.ProductSaveRequest;
import com.honorcloudmall.product.dto.SkuDto;
import com.honorcloudmall.product.dto.SkuSaveRequest;
import com.honorcloudmall.product.mapper.CategoryMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.SkuMapper;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductCatalogService {
  private final ProductMapper productMapper;
  private final SkuMapper skuMapper;
  private final CategoryMapper categoryMapper;
  private final StringRedisTemplate redisTemplate;
  private final SearchIndexNotifyService searchIndexNotifyService;

  public List<Long> listSkuIdsByShop(Long shopId) {
    List<Long> productIds = productMapper.selectList(new LambdaQueryWrapper<Product>()
            .eq(Product::getShopId, shopId).select(Product::getId))
        .stream().map(Product::getId).toList();
    if (productIds.isEmpty()) {
      return List.of();
    }
    return skuMapper.selectList(new LambdaQueryWrapper<Sku>().in(Sku::getProductId, productIds).select(Sku::getId))
        .stream().map(Sku::getId).toList();
  }

  public ProductCatalogService(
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

  public List<Category> categories() {
    return categoryMapper.selectList(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
  }

  public PageResult<Product> pageProducts(int page, int size, String keyword) {
    LambdaQueryWrapper<Product> qw = new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1);
    if (keyword != null && !keyword.isBlank()) {
      qw.like(Product::getName, keyword);
    }
    qw.orderByDesc(Product::getId);
    Page<Product> p = productMapper.selectPage(Page.of(page, size), qw);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  public ProductDetailDto detail(Long productId) {
    String cacheKey = "product:detail:" + productId;
    Product product = productMapper.selectById(productId);
    if (product == null || product.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "商品不存在");
    }
    List<Sku> skus = skuMapper.selectList(new LambdaQueryWrapper<Sku>().eq(Sku::getProductId, productId));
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

  public Sku getSku(Long skuId) {
    Sku sku = skuMapper.selectById(skuId);
    if (sku == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "SKU 不存在");
    }
    return sku;
  }

  @Transactional
  public Long saveProduct(ProductSaveRequest request) {
    ProductSaveRequest ignored = request;
    Long shopId = ignored.shopId() != null ? ignored.shopId() : 1L;
    Product product = new Product();
    product.setShopId(shopId);
    product.setBrandId(ignored.brandId());
    product.setCategoryId(ignored.categoryId());
    product.setName(ignored.name());
    product.setSubtitle(ignored.subtitle());
    product.setCoverUrl(ignored.coverUrl());
    product.setSalesCount(0);
    product.setStatus(1);
    product.setAuditStatus("APPROVED");
    BigDecimal min = null;
    if (ignored.skus() != null) {
      min = ignored.skus().stream().map(SkuSaveRequest::price).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
    }
    product.setMinPrice(min != null ? min : BigDecimal.ZERO);
    productMapper.insert(product);
    if (ignored.skus() != null) {
      for (SkuSaveRequest skuReq : ignored.skus()) {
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
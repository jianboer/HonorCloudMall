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

public interface ProductCatalogService {
  public List<Long> listSkuIdsByShop(Long shopId);
  public List<Category> categories();
  public PageResult<Product> pageProducts(int page, int size, String keyword);
  public ProductDetailDto detail(Long productId);
  public Sku getSku(Long skuId);
  public Long saveProduct(ProductSaveRequest request);
  public Long saveProductForShop(Long shopId, ProductSaveRequest request);
  public void incrementSalesBySku(Long skuId, int quantity);
  public void updateStatus(Long productId, int status);
}

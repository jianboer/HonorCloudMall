package com.honorcloudmall.product.service;

import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.product.domain.Category;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.dto.ProductDetailDto;
import com.honorcloudmall.product.dto.ProductSaveRequest;
import com.honorcloudmall.product.dto.SkuChoiceStatDto;
import java.util.List;

public interface ProductCatalogService {

  List<Long> listSkuIdsByShop(Long shopId);

  List<Category> categories();

  PageResult<Product> pageProducts(int page, int size, String keyword);

  ProductDetailDto detail(Long productId);

  Sku getSku(Long skuId);

  List<SkuChoiceStatDto> skuChoiceStats(Long productId);

  Long saveProduct(ProductSaveRequest request);

  Long saveProductForShop(Long shopId, ProductSaveRequest request);

  void incrementSalesBySku(Long skuId, int quantity);

  void updateStatus(Long productId, int status);
}
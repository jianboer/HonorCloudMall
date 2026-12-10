package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.product.client.dto.RemoteCatalogProduct;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.service.MallCatalogService;
import com.honorcloudmall.product.service.ProductCatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/internal")
public class ProductInternalController {
  private final ProductCatalogService catalogService;
  private final MallCatalogService mallCatalogService;

  public ProductInternalController(ProductCatalogService catalogService, MallCatalogService mallCatalogService) {
    this.catalogService = catalogService;
    this.mallCatalogService = mallCatalogService;
  }

  @GetMapping("/shops/owner/{userId}")
  public ApiResponse<Shop> shopByOwner(@PathVariable Long userId) {
    return ApiResponse.ok(mallCatalogService.shopByOwner(userId));
  }

  /** 校验店主后返回指定店铺；未传 shopId 时仅当该用户只有一家店才返回 */
  @GetMapping("/shops/resolve")
  public ApiResponse<Shop> resolveShop(
      @RequestParam Long userId, @RequestParam(required = false) Long shopId) {
    return ApiResponse.ok(mallCatalogService.resolveOwnedShop(userId, shopId));
  }

  @PostMapping("/sales")
  public ApiResponse<Void> sales(@RequestParam Long skuId, @RequestParam int quantity) {
    catalogService.incrementSalesBySku(skuId, quantity);
    return ApiResponse.ok();
  }

  @GetMapping("/shops/{shopId}/sku-ids")
  public ApiResponse<java.util.List<Long>> skuIdsByShop(@PathVariable Long shopId) {
    return ApiResponse.ok(catalogService.listSkuIdsByShop(shopId));
  }

  /** 供 search-service 全量导入索引（对标 mall-search importAll） */
  @GetMapping("/catalog/page")
  public ApiResponse<PageResult<Product>> catalogPage(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "50") int size) {
    return ApiResponse.ok(mallCatalogService.searchProducts(page, size, null, null, null, null, null, null, null, true));
  }

  @GetMapping("/catalog/{productId}")
  public ApiResponse<RemoteCatalogProduct> catalogProduct(@PathVariable Long productId) {
    RemoteCatalogProduct doc = mallCatalogService.catalogProductForSearch(productId);
    if (doc == null) {
      return ApiResponse.fail(ErrorCodes.NOT_FOUND, "商品不可索引");
    }
    return ApiResponse.ok(doc);
  }
}
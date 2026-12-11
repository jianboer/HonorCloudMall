package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.product.client.dto.RemoteCatalogProduct;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.domain.Sku;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.SkuMapper;
import com.honorcloudmall.product.service.FootprintService;
import com.honorcloudmall.product.service.MallCatalogService;
import com.honorcloudmall.product.service.ProductCatalogService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/internal")
public class ProductInternalController {
  private final ProductCatalogService catalogService;
  private final MallCatalogService mallCatalogService;
  private final FootprintService footprintService;
  private final SkuMapper skuMapper;
  private final ProductMapper productMapper;

  public ProductInternalController(
      ProductCatalogService catalogService,
      MallCatalogService mallCatalogService,
      FootprintService footprintService,
      SkuMapper skuMapper,
      ProductMapper productMapper) {
    this.catalogService = catalogService;
    this.mallCatalogService = mallCatalogService;
    this.footprintService = footprintService;
    this.skuMapper = skuMapper;
    this.productMapper = productMapper;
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

  /** 用户最近浏览商品（画像推荐） */
  @GetMapping("/users/{userId}/footprints")
  public ApiResponse<List<Product>> footprints(
      @PathVariable Long userId, @RequestParam(defaultValue = "30") int limit) {
    return ApiResponse.ok(footprintService.recentProducts(userId, limit));
  }

  /** 商品默认 SKU（取每个商品价格最低的规格），供结算页一键加购 */
  @PostMapping("/products/default-skus")
  public ApiResponse<List<Map<String, Object>>> defaultSkus(@RequestBody Map<String, Object> body) {
    @SuppressWarnings("unchecked")
    List<Object> raw = body.get("productIds") instanceof List<?> list ? (List<Object>) list : List.of();
    List<Map<String, Object>> out = new ArrayList<>();
    for (Object o : raw) {
      if (o == null) {
        continue;
      }
      Long productId = Long.valueOf(o.toString());
      Product p = productMapper.selectById(productId);
      if (p == null || (p.getStatus() != null && p.getStatus() == 0)) {
        continue;
      }
      List<Sku> skus = skuMapper.selectList(new LambdaQueryWrapper<Sku>()
          .eq(Sku::getProductId, productId)
          .orderByAsc(Sku::getPrice)
          .last("LIMIT 1"));
      if (skus.isEmpty()) {
        continue;
      }
      Sku sku = skus.get(0);
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("productId", productId);
      row.put("name", p.getName());
      row.put("coverUrl", p.getCoverUrl());
      row.put("skuId", sku.getId());
      row.put("skuName", sku.getSkuName());
      row.put("price", sku.getPrice());
      out.add(row);
    }
    return ApiResponse.ok(out);
  }

  /** skuId → productId / name，供订单行反查商品 */
  @PostMapping("/skus/resolve")
  public ApiResponse<List<Map<String, Object>>> resolveSkus(@RequestBody Map<String, Object> body) {
    @SuppressWarnings("unchecked")
    List<Object> raw = body.get("skuIds") instanceof List<?> list ? (List<Object>) list : List.of();
    List<Map<String, Object>> out = new ArrayList<>();
    Map<Long, Product> productCache = new HashMap<>();
    for (Object o : raw) {
      if (o == null) {
        continue;
      }
      Long skuId = Long.valueOf(o.toString());
      Sku sku = skuMapper.selectById(skuId);
      if (sku == null || sku.getProductId() == null) {
        continue;
      }
      Product p = productCache.computeIfAbsent(sku.getProductId(), productMapper::selectById);
      if (p == null) {
        continue;
      }
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("skuId", skuId);
      row.put("productId", p.getId());
      row.put("name", p.getName());
      row.put("subtitle", p.getSubtitle());
      row.put("categoryId", p.getCategoryId());
      row.put("brandId", p.getBrandId());
      out.add(row);
    }
    return ApiResponse.ok(out);
  }
}
package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.product.domain.Banner;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.dto.BannerSaveRequest;
import com.honorcloudmall.product.dto.CategorySaveRequest;
import com.honorcloudmall.product.dto.CategoryTreeNode;
import com.honorcloudmall.product.dto.ProductSaveRequest;
import com.honorcloudmall.product.service.BannerService;
import com.honorcloudmall.product.service.MallCatalogService;
import com.honorcloudmall.product.service.ProductCatalogService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/merchant")
@RequireRole({ServiceConstants.ROLE_MERCHANT, ServiceConstants.ROLE_ADMIN})
public class MerchantCatalogController {
  private final MallCatalogService mallCatalogService;
  private final ProductCatalogService productCatalogService;
  private final BannerService bannerService;

  public MerchantCatalogController(
      MallCatalogService mallCatalogService,
      ProductCatalogService productCatalogService,
      BannerService bannerService) {
    this.mallCatalogService = mallCatalogService;
    this.productCatalogService = productCatalogService;
    this.bannerService = bannerService;
  }

  @GetMapping("/shops")
  public ApiResponse<List<Shop>> myShops(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(mallCatalogService.shopsByOwner(userId));
  }

  @GetMapping("/shop")
  public ApiResponse<Shop> myShop(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId) {
    Shop shop = mallCatalogService.resolveOwnedShop(userId, shopId);
    if (shop == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "尚未绑定店铺");
    }
    return ApiResponse.ok(shop);
  }

  @GetMapping("/brands")
  public ApiResponse<List<Brand>> myBrands(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId) {
    Shop shop = requireShop(userId, shopId);
    return ApiResponse.ok(mallCatalogService.brandsForShop(shop.getId()));
  }

  @GetMapping("/products")
  public ApiResponse<PageResult<Product>> myProducts(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "20") int size) {
    Shop shop = requireShop(userId, shopId);
    return ApiResponse.ok(mallCatalogService.searchProducts(
        page, size, null, null, null, shop.getId(), null, null, null, false));
  }

  @PostMapping("/products")
  public ApiResponse<Long> publish(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId,
      @Valid @RequestBody ProductSaveRequest request) {
    Shop shop = requireShop(userId, shopId);
    return ApiResponse.ok(productCatalogService.saveProductForShop(shop.getId(), request));
  }

  @GetMapping("/categories/tree")
  public ApiResponse<List<CategoryTreeNode>> categories() {
    return ApiResponse.ok(mallCatalogService.categoryTree());
  }

  @PostMapping("/categories")
  public ApiResponse<Long> saveCategory(@Valid @RequestBody CategorySaveRequest request) {
    return ApiResponse.ok(mallCatalogService.saveCategory(request.name(), request.parentId(), request.sortOrder()));
  }

  @GetMapping("/banners")
  public ApiResponse<List<Banner>> banners(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId) {
    Shop shop = requireShop(userId, shopId);
    return ApiResponse.ok(bannerService.activeList(shop.getId()));
  }

  @PostMapping("/banners")
  public ApiResponse<Long> saveBanner(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId,
      @Valid @RequestBody BannerSaveRequest request) {
    Shop shop = requireShop(userId, shopId);
    return ApiResponse.ok(bannerService.save(request, shop.getId()));
  }

  @PostMapping("/hot-keywords")
  public ApiResponse<Long> hotKeyword(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId,
      @RequestParam String keyword) {
    Shop shop = requireShop(userId, shopId);
    return ApiResponse.ok(mallCatalogService.saveHotKeyword(keyword, shop.getId()));
  }

  private Shop requireShop(Long userId, Long shopId) {
    Shop shop = mallCatalogService.resolveOwnedShop(userId, shopId);
    if (shop == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "尚未绑定店铺");
    }
    return shop;
  }
}
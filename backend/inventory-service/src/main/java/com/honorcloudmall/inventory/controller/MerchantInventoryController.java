package com.honorcloudmall.inventory.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.inventory.client.ProductInternalClient;
import com.honorcloudmall.inventory.client.dto.RemoteShop;
import com.honorcloudmall.inventory.domain.SkuStock;
import com.honorcloudmall.inventory.service.InventoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory/merchant")
@RequireRole({ServiceConstants.ROLE_MERCHANT, ServiceConstants.ROLE_ADMIN})
public class MerchantInventoryController {
  private final InventoryService inventoryService;
  private final ProductInternalClient productInternalClient;

  public MerchantInventoryController(InventoryService inventoryService, ProductInternalClient productInternalClient) {
    this.inventoryService = inventoryService;
    this.productInternalClient = productInternalClient;
  }

  @GetMapping("/low-stock")
  public ApiResponse<List<SkuStock>> lowStock(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId,
      @RequestParam(defaultValue = "10") int threshold,
      @RequestParam(defaultValue = "50") int limit) {
    RemoteShop shop = unwrap(productInternalClient.resolveShop(userId, shopId), "店铺不可用");
    if (shop == null || shop.getId() == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "尚未绑定店铺");
    }
    List<Long> skuIds = unwrap(productInternalClient.skuIdsByShop(shop.getId()), "SKU 列表不可用");
    return ApiResponse.ok(inventoryService.listLowStockForSkus(skuIds, threshold, limit));
  }

  private static <T> T unwrap(ApiResponse<T> resp, String msg) {
    if (resp == null || resp.code() != 0) {
      int code = resp != null ? resp.code() : ErrorCodes.INTERNAL;
      String text = resp != null && resp.message() != null ? resp.message() : msg;
      throw new BusinessException(code, text);
    }
    return resp.data();
  }
}
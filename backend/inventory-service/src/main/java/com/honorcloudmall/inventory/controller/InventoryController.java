package com.honorcloudmall.inventory.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.inventory.domain.SkuStock;
import com.honorcloudmall.inventory.dto.DeductRequest;
import com.honorcloudmall.inventory.dto.StockAdjustRequest;
import com.honorcloudmall.inventory.service.InventoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
  private final InventoryService inventoryService;

  public InventoryController(InventoryService inventoryService) {
    this.inventoryService = inventoryService;
  }

  @GetMapping("/{skuId}")
  public ApiResponse<SkuStock> get(@PathVariable Long skuId) {
    return ApiResponse.ok(inventoryService.get(skuId));
  }

  @PostMapping("/deduct")
  public ApiResponse<Void> deduct(@Valid @RequestBody DeductRequest request) {
    inventoryService.deduct(request.skuId(), request.quantity());
    return ApiResponse.ok();
  }

  @PostMapping("/admin/adjust")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Void> adjust(@Valid @RequestBody StockAdjustRequest request) {
    inventoryService.adjust(request.skuId(), request.available());
    return ApiResponse.ok();
  }

  @GetMapping("/admin/low-stock")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<List<SkuStock>> lowStock(
      @RequestParam(defaultValue = "10") int threshold,
      @RequestParam(defaultValue = "50") int limit) {
    return ApiResponse.ok(inventoryService.listLowStock(threshold, limit));
  }

  @GetMapping("/admin/low-stock/count")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Long> lowStockCount(
      @RequestParam(defaultValue = "10") int threshold) {
    return ApiResponse.ok(inventoryService.countLowStock(threshold));
  }

  @PostMapping("/restock")
  public ApiResponse<Void> restock(@Valid @RequestBody DeductRequest request) {
    inventoryService.restock(request.skuId(), request.quantity());
    return ApiResponse.ok();
  }
}
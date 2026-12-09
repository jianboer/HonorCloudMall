package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.DeductStockRequest;
import com.honorcloudmall.trade.client.dto.RemoteStock;
import org.springframework.stereotype.Component;

@Component
public class InventoryClientFallback implements InventoryClient {
  private static final String HINT =
      "无法连接 inventory-service：请确认已启动(端口8083)、Nacos(8848)已注册该服务，且 MySQL honor_inventory 可连";

  @Override
  public ApiResponse<RemoteStock> getStock(Long skuId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, HINT);
  }

  @Override
  public ApiResponse<Void> deduct(DeductStockRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, HINT);
  }

  @Override
  public ApiResponse<Void> restock(DeductStockRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, HINT);
  }
}
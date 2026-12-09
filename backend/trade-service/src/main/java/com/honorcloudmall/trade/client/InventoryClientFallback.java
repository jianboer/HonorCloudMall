package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.DeductStockRequest;
import com.honorcloudmall.trade.client.dto.RemoteStock;
import org.springframework.stereotype.Component;

@Component
public class InventoryClientFallback implements InventoryClient {
  @Override
  public ApiResponse<RemoteStock> getStock(Long skuId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "库存服务暂不可用");
  }

  @Override
  public ApiResponse<Void> deduct(DeductStockRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "库存服务暂不可用，请稍后重试");
  }

  @Override
  public ApiResponse<Void> restock(DeductStockRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "库存服务暂不可用");
  }
}
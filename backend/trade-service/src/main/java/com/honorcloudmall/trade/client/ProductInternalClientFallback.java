package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductInternalClientFallback implements ProductInternalClient {
  @Override
  public ApiResponse<Void> bumpSales(Long skuId, int quantity) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务暂不可用");
  }
}
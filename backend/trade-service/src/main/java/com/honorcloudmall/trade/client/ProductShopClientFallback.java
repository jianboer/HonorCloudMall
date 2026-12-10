package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.RemoteShop;
import org.springframework.stereotype.Component;

@Component
public class ProductShopClientFallback implements ProductShopClient {
  @Override
  public ApiResponse<RemoteShop> shopByOwner(Long userId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务暂不可用");
  }

  @Override
  public ApiResponse<RemoteShop> resolveShop(Long userId, Long shopId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务暂不可用");
  }
}
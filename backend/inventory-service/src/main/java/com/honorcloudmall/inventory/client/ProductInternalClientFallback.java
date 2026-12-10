package com.honorcloudmall.inventory.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.inventory.client.dto.RemoteShop;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProductInternalClientFallback implements ProductInternalClient {
  @Override
  public ApiResponse<RemoteShop> shopByOwner(Long userId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务暂不可用");
  }

  @Override
  public ApiResponse<RemoteShop> resolveShop(Long userId, Long shopId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务暂不可用");
  }

  @Override
  public ApiResponse<List<Long>> skuIdsByShop(Long shopId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务暂不可用");
  }
}
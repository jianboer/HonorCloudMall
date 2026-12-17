package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.RemoteProductDetail;
import com.honorcloudmall.trade.client.dto.RemoteSku;
import org.springframework.stereotype.Component;

@Component
public class ProductClientFallback implements ProductClient {
  @Override
  public ApiResponse<RemoteSku> getSku(Long skuId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务暂不可用");
  }

  @Override
  public ApiResponse<RemoteProductDetail> getProduct(Long id) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务暂不可用");
  }
}
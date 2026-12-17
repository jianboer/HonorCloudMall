package com.honorcloudmall.product.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import org.springframework.stereotype.Component;

@Component
public class SearchIndexClientFallback implements SearchIndexClient {
  @Override
  public ApiResponse<Void> sync(Long productId) {
    return ApiResponse.ok();
  }

  @Override
  public ApiResponse<Void> remove(Long productId) {
    return ApiResponse.ok();
  }
}
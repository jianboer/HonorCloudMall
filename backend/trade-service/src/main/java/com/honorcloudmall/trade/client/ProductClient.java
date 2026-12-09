package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.RemoteProductDetail;
import com.honorcloudmall.trade.client.dto.RemoteSku;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", contextId = "tradeProductClient", fallback = ProductClientFallback.class)
public interface ProductClient {
  @GetMapping("/api/products/skus/{skuId}")
  ApiResponse<RemoteSku> getSku(@PathVariable("skuId") Long skuId);

  @GetMapping("/api/products/{id}")
  ApiResponse<RemoteProductDetail> getProduct(@PathVariable("id") Long id);
}
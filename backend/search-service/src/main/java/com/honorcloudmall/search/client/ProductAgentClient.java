package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.AgentProductDetailWire;
import com.honorcloudmall.search.client.dto.AgentSceneBundleWire;
import com.honorcloudmall.search.client.dto.AgentSkuWire;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", contextId = "searchProductAgent", fallback = ProductAgentClientFallback.class)
public interface ProductAgentClient {
  @GetMapping("/api/products/{id}")
  ApiResponse<AgentProductDetailWire> productDetail(@PathVariable("id") Long id);

  @GetMapping("/api/products/skus/{skuId}")
  ApiResponse<AgentSkuWire> sku(@PathVariable("skuId") Long skuId);

  @GetMapping("/api/products/scene-bundles")
  ApiResponse<List<AgentSceneBundleWire>> sceneBundles();
}
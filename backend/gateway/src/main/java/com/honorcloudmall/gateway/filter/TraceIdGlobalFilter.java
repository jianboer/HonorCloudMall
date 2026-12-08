package com.honorcloudmall.gateway.filter;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import java.util.UUID;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class TraceIdGlobalFilter implements GlobalFilter, Ordered {
  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String traceId = exchange.getRequest().getHeaders().getFirst(ServiceConstants.HEADER_TRACE_ID);
    if (traceId == null || traceId.isBlank()) {
      traceId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
    ServerHttpRequest mutated = exchange.getRequest().mutate()
        .header(ServiceConstants.HEADER_TRACE_ID, traceId)
        .build();
    exchange.getResponse().getHeaders().set(ServiceConstants.HEADER_TRACE_ID, traceId);
    return chain.filter(exchange.mutate().request(mutated).build());
  }

  @Override
  public int getOrder() {
    return -120;
  }
}
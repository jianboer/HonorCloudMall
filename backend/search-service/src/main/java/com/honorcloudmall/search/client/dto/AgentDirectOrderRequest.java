package com.honorcloudmall.search.client.dto;

public record AgentDirectOrderRequest(
    Long skuId,
    Integer quantity,
    Long addressId,
    String remark) {}
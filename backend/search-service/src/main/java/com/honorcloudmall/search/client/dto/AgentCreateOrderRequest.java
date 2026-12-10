package com.honorcloudmall.search.client.dto;

import java.util.List;

public record AgentCreateOrderRequest(
    String couponCode,
    Long addressId,
    String remark,
    Integer pointsToUse,
    List<Long> skuIds) {}
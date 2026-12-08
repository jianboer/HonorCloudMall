package com.honorcloudmall.trade.dto;

import java.util.List;

public record LogisticsTraceDto(
    String shippingCompany,
    String trackingNo,
    List<LogisticsNodeDto> nodes,
    Double destLat,
    Double destLng,
    Double currentLat,
    Double currentLng) {}
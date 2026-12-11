package com.honorcloudmall.product.dto;

public record ShopHealthDto(
    Long shopId,
    String shopName,
    double ratingScore,
    double replyScore,
    double serviceScore,
    double overall,
    long reviewCount,
    long replyCount,
    boolean selfOperated,
    String summary) {}

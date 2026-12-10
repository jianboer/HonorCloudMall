package com.honorcloudmall.product.dto;

import com.honorcloudmall.product.domain.Product;
import java.util.List;

public record PreferenceAreaDto(
    Long id, String name, String subtitle, String imageUrl, List<Product> products) {}
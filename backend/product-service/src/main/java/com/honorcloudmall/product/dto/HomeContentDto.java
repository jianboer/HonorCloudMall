package com.honorcloudmall.product.dto;

import com.honorcloudmall.product.domain.Banner;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Subject;
import java.util.List;

public record HomeContentDto(
    List<Banner> banners,
    List<Brand> recommendBrands,
    List<Product> hotProducts,
    List<Product> newProducts,
    List<Product> recommendProducts,
    List<Subject> subjects) {}
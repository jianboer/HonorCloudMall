package com.honorcloudmall.product.dto;

import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Subject;
import java.util.List;

public record SubjectDetailDto(Subject subject, List<Product> products) {}
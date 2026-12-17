package com.honorcloudmall.product.service;

import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Subject;
import com.honorcloudmall.product.dto.HomeContentDto;
import com.honorcloudmall.product.dto.SubjectDetailDto;
import java.util.List;

public interface HomeContentService {

  HomeContentDto content();

  List<Product> hotProducts(int limit);

  List<Product> newProducts(int limit);

  List<Product> recommendProducts(int limit);

  List<Brand> recommendBrands(int limit);

  List<Subject> listSubjects(int limit);

  SubjectDetailDto subjectDetail(Long subjectId);

  Brand getBrand(Long brandId);
}
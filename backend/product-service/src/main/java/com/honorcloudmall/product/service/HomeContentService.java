package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.product.domain.Banner;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.HomeBrandPick;
import com.honorcloudmall.product.domain.HomeProductPick;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Subject;
import com.honorcloudmall.product.domain.SubjectProduct;
import com.honorcloudmall.product.dto.HomeContentDto;
import com.honorcloudmall.product.dto.SubjectDetailDto;
import com.honorcloudmall.product.mapper.BrandMapper;
import com.honorcloudmall.product.mapper.HomeBrandPickMapper;
import com.honorcloudmall.product.mapper.HomeProductPickMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.SubjectMapper;
import com.honorcloudmall.product.mapper.SubjectProductMapper;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

public interface HomeContentService {
  public HomeContentDto content();
  public List<Product> hotProducts(int limit);
  public List<Product> newProducts(int limit);
  public List<Product> recommendProducts(int limit);
  public List<Brand> recommendBrands(int limit);
  public List<Subject> listSubjects(int limit);
  public SubjectDetailDto subjectDetail(Long subjectId);
  public Brand getBrand(Long brandId);
}

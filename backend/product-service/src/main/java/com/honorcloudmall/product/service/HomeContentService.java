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

@Service
public class HomeContentService {
  private final BannerService bannerService;
  private final HomeProductPickMapper homeProductPickMapper;
  private final HomeBrandPickMapper homeBrandPickMapper;
  private final ProductMapper productMapper;
  private final BrandMapper brandMapper;
  private final SubjectMapper subjectMapper;
  private final SubjectProductMapper subjectProductMapper;

  public HomeContentService(
      BannerService bannerService,
      HomeProductPickMapper homeProductPickMapper,
      HomeBrandPickMapper homeBrandPickMapper,
      ProductMapper productMapper,
      BrandMapper brandMapper,
      SubjectMapper subjectMapper,
      SubjectProductMapper subjectProductMapper) {
    this.bannerService = bannerService;
    this.homeProductPickMapper = homeProductPickMapper;
    this.homeBrandPickMapper = homeBrandPickMapper;
    this.productMapper = productMapper;
    this.brandMapper = brandMapper;
    this.subjectMapper = subjectMapper;
    this.subjectProductMapper = subjectProductMapper;
  }

  public HomeContentDto content() {
    List<Banner> banners = bannerService.activeList(0L);
    return new HomeContentDto(
        banners,
        recommendBrands(6),
        hotProducts(6),
        newProducts(6),
        recommendProducts(6),
        listSubjects(6));
  }

  public List<Product> hotProducts(int limit) {
    return productsByPick("HOT", limit, true);
  }

  public List<Product> newProducts(int limit) {
    List<Product> curated = productsByPick("NEW", limit, false);
    return mergeWithLatestOnSale(curated, limit);
  }

  public List<Product> recommendProducts(int limit) {
    return productsByPick("RECOMMEND", limit, true);
  }

  public List<Brand> recommendBrands(int limit) {
    List<HomeBrandPick> picks = homeBrandPickMapper.selectList(new LambdaQueryWrapper<HomeBrandPick>()
        .orderByAsc(HomeBrandPick::getSortOrder)
        .last("LIMIT " + limit));
    if (!picks.isEmpty()) {
      List<Brand> out = new ArrayList<>();
      for (HomeBrandPick pick : picks) {
        Brand b = brandMapper.selectById(pick.getBrandId());
        if (b != null) {
          out.add(b);
        }
      }
      if (!out.isEmpty()) {
        return out;
      }
    }
    return brandMapper.selectList(new LambdaQueryWrapper<Brand>().orderByAsc(Brand::getId).last("LIMIT " + limit));
  }

  public List<Subject> listSubjects(int limit) {
    return subjectMapper.selectList(new LambdaQueryWrapper<Subject>()
        .eq(Subject::getStatus, 1)
        .orderByAsc(Subject::getSortOrder)
        .last("LIMIT " + limit));
  }

  public SubjectDetailDto subjectDetail(Long subjectId) {
    Subject subject = subjectMapper.selectById(subjectId);
    if (subject == null || subject.getStatus() == null || subject.getStatus() != 1) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "专题不存在");
    }
    List<SubjectProduct> links = subjectProductMapper.selectList(new LambdaQueryWrapper<SubjectProduct>()
        .eq(SubjectProduct::getSubjectId, subjectId));
    List<Product> products = new ArrayList<>();
    for (SubjectProduct link : links) {
      Product p = productMapper.selectById(link.getProductId());
      if (p != null && p.getStatus() != null && p.getStatus() == 1) {
        products.add(p);
      }
    }
    return new SubjectDetailDto(subject, products);
  }

  public Brand getBrand(Long brandId) {
    Brand brand = brandMapper.selectById(brandId);
    if (brand == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "品牌不存在");
    }
    return brand;
  }

  private List<Product> productsByPick(String pickType, int limit, boolean fallbackSales) {
    List<HomeProductPick> picks = homeProductPickMapper.selectList(new LambdaQueryWrapper<HomeProductPick>()
        .eq(HomeProductPick::getPickType, pickType)
        .orderByAsc(HomeProductPick::getSortOrder)
        .last("LIMIT " + limit));
    if (!picks.isEmpty()) {
      List<Product> out = loadOnSaleProducts(picks.stream().map(HomeProductPick::getProductId).toList());
      if (!out.isEmpty()) {
        return out;
      }
    }
    LambdaQueryWrapper<Product> qw = onSaleQuery();
    if ("NEW".equals(pickType)) {
      qw.orderByDesc(Product::getCreatedAt).orderByDesc(Product::getId);
    } else if (fallbackSales) {
      qw.orderByDesc(Product::getSalesCount).orderByDesc(Product::getId);
    } else {
      qw.orderByDesc(Product::getId);
    }
    return productMapper.selectList(qw.last("LIMIT " + limit));
  }

  private List<Product> loadOnSaleProducts(List<Long> ids) {
    Set<Long> ordered = new LinkedHashSet<>(ids);
    List<Product> out = new ArrayList<>();
    for (Long id : ordered) {
      Product p = productMapper.selectById(id);
      if (p != null && p.getStatus() != null && p.getStatus() == 1) {
        if (p.getAuditStatus() == null || "APPROVED".equals(p.getAuditStatus())) {
          out.add(p);
        }
      }
    }
    return out;
  }

  private static LambdaQueryWrapper<Product> onSaleQuery() {
    return new LambdaQueryWrapper<Product>()
        .eq(Product::getStatus, 1)
        .and(w -> w.eq(Product::getAuditStatus, "APPROVED").or().isNull(Product::getAuditStatus));
  }

  /** 编辑推荐优先，其余坑位用最新上架商品补足 */
  private List<Product> mergeWithLatestOnSale(List<Product> curated, int limit) {
    Set<Long> seen = new LinkedHashSet<>();
    List<Product> out = new ArrayList<>();
    for (Product p : curated) {
      if (out.size() >= limit) {
        break;
      }
      if (seen.add(p.getId())) {
        out.add(p);
      }
    }
    if (out.size() < limit) {
      List<Product> latest = productMapper.selectList(
          onSaleQuery().orderByDesc(Product::getCreatedAt).orderByDesc(Product::getId).last("LIMIT " + limit * 3));
      for (Product p : latest) {
        if (out.size() >= limit) {
          break;
        }
        if (seen.add(p.getId())) {
          out.add(p);
        }
      }
    }
    return out;
  }
}
package com.honorcloudmall.product.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.HomeBrandPick;
import com.honorcloudmall.product.domain.HomeProductPick;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Subject;
import com.honorcloudmall.product.domain.SubjectProduct;
import com.honorcloudmall.product.mapper.HomeBrandPickMapper;
import com.honorcloudmall.product.mapper.HomeProductPickMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.SubjectMapper;
import com.honorcloudmall.product.mapper.SubjectProductMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
public class HomeContentDataInitializer implements CommandLineRunner {
  private final SubjectMapper subjectMapper;
  private final SubjectProductMapper subjectProductMapper;
  private final HomeProductPickMapper homeProductPickMapper;
  private final HomeBrandPickMapper homeBrandPickMapper;
  private final ProductMapper productMapper;

  public HomeContentDataInitializer(
      SubjectMapper subjectMapper,
      SubjectProductMapper subjectProductMapper,
      HomeProductPickMapper homeProductPickMapper,
      HomeBrandPickMapper homeBrandPickMapper,
      ProductMapper productMapper) {
    this.subjectMapper = subjectMapper;
    this.subjectProductMapper = subjectProductMapper;
    this.homeProductPickMapper = homeProductPickMapper;
    this.homeBrandPickMapper = homeBrandPickMapper;
    this.productMapper = productMapper;
  }

  @Override
  public void run(String... args) {
    seedSubjects();
    seedPicks();
  }

  private void seedSubjects() {
    ensureSubject("数码尖货专题", "平板 · 手机 · 耳机一站逛", "数码专题",
        "https://placehold.co/800x320/2563eb/ffffff?text=Digital",
        productIdByName("荣耀平板"), productIdByName("荣耀 Magic 手机"), productIdByName("荣耀 Buds 无线耳机"));
    ensureSubject("品质生活馆", "居家好物省心购", "生活专题",
        "https://placehold.co/800x320/0d9488/ffffff?text=Life",
        productIdByName("保温杯"), productIdByName("全棉四件套"), productIdByName("智能电饭煲"));
  }

  private void ensureSubject(String title, String subtitle, String label, String cover, Long... productIds) {
    Subject existing = subjectMapper.selectOne(new LambdaQueryWrapper<Subject>().eq(Subject::getTitle, title));
    if (existing != null) {
      return;
    }
    Subject s = new Subject();
    s.setTitle(title);
    s.setSubtitle(subtitle);
    s.setCategoryLabel(label);
    s.setCoverUrl(cover);
    s.setSortOrder(1);
    s.setStatus(1);
    subjectMapper.insert(s);
    int order = 1;
    for (Long productId : productIds) {
      if (productId == null) {
        continue;
      }
      SubjectProduct sp = new SubjectProduct();
      sp.setSubjectId(s.getId());
      sp.setProductId(productId);
      subjectProductMapper.insert(sp);
      order++;
    }
  }

  private void seedPicks() {
    if (homeBrandPickMapper.selectCount(null) == 0) {
      for (long brandId = 1; brandId <= 3; brandId++) {
        HomeBrandPick pick = new HomeBrandPick();
        pick.setBrandId(brandId);
        pick.setSortOrder((int) brandId);
        homeBrandPickMapper.insert(pick);
      }
    }
    ensureProductPick("HOT", "保温杯", 1);
    ensureProductPick("HOT", "荣耀 Buds 无线耳机", 2);
    ensureProductPick("HOT", "荣耀平板", 3);
    ensureProductPick("NEW", "荣耀 Magic 手机", 1);
    ensureProductPick("NEW", "荣耀蓝牙键盘", 2);
    ensureProductPick("NEW", "智能电饭煲", 3);
    ensureProductPick("RECOMMEND", "荣耀平板", 1);
    ensureProductPick("RECOMMEND", "人体工学办公椅", 2);
    ensureProductPick("RECOMMEND", "全棉四件套", 3);
  }

  private void ensureProductPick(String type, String productName, int sort) {
    Long productId = productIdByName(productName);
    if (productId == null) {
      return;
    }
    Long exists = homeProductPickMapper.selectCount(new LambdaQueryWrapper<HomeProductPick>()
        .eq(HomeProductPick::getPickType, type)
        .eq(HomeProductPick::getProductId, productId));
    if (exists != null && exists > 0) {
      return;
    }
    HomeProductPick pick = new HomeProductPick();
    pick.setPickType(type);
    pick.setProductId(productId);
    pick.setSortOrder(sort);
    homeProductPickMapper.insert(pick);
  }

  private Long productIdByName(String name) {
    Product p = productMapper.selectOne(new LambdaQueryWrapper<Product>().eq(Product::getName, name));
    return p == null ? null : p.getId();
  }
}
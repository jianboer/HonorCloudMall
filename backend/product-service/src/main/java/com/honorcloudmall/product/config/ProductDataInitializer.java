package com.honorcloudmall.product.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Category;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.mapper.CategoryMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.SkuMapper;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ProductDataInitializer implements CommandLineRunner {
  private final CategoryMapper categoryMapper;
  private final ProductMapper productMapper;
  private final SkuMapper skuMapper;

  public ProductDataInitializer(CategoryMapper categoryMapper, ProductMapper productMapper, SkuMapper skuMapper) {
    this.categoryMapper = categoryMapper;
    this.productMapper = productMapper;
    this.skuMapper = skuMapper;
  }

  @Override
  public void run(String... args) {
    if (categoryMapper.selectCount(null) == 0) {
      Category c1 = new Category();
      c1.setName("数码");
      c1.setParentId(0L);
      categoryMapper.insert(c1);
      Category c2 = new Category();
      c2.setName("生活");
      c2.setParentId(0L);
      categoryMapper.insert(c2);
    }
    if (productMapper.selectCount(null) > 0) {
      return;
    }
    Category digital = categoryMapper.selectOne(new LambdaQueryWrapper<Category>().eq(Category::getName, "数码"));
    Product p1 = new Product();
    p1.setCategoryId(digital.getId());
    p1.setName("荣耀平板");
    p1.setSubtitle("学习娱乐平板");
    p1.setCoverUrl("https://placehold.co/400x400?text=Tablet");
    p1.setStatus(1);
    productMapper.insert(p1);
    insertSku(p1.getId(), "8G+128G 灰", "1999.00");
    insertSku(p1.getId(), "8G+256G 蓝", "2299.00");
    Category life = categoryMapper.selectOne(new LambdaQueryWrapper<Category>().eq(Category::getName, "生活"));
    Product p2 = new Product();
    p2.setCategoryId(life.getId());
    p2.setName("保温杯");
    p2.setSubtitle("500ml 不锈钢");
    p2.setCoverUrl("https://placehold.co/400x400?text=Mug");
    p2.setStatus(1);
    productMapper.insert(p2);
    insertSku(p2.getId(), "白色 500ml", "89.00");
  }

  private void insertSku(Long productId, String name, String price) {
    Sku sku = new Sku();
    sku.setProductId(productId);
    sku.setSkuName(name);
    sku.setPrice(new BigDecimal(price));
    sku.setAttrsJson("{}");
    skuMapper.insert(sku);
  }
}
package com.honorcloudmall.product.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.Category;
import com.honorcloudmall.product.domain.HotKeyword;
import com.honorcloudmall.product.domain.NavEntry;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.mapper.BrandMapper;
import com.honorcloudmall.product.mapper.CategoryMapper;
import com.honorcloudmall.product.mapper.HotKeywordMapper;
import com.honorcloudmall.product.mapper.NavEntryMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.ShopMapper;
import com.honorcloudmall.product.mapper.SkuMapper;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ProductDataInitializer implements CommandLineRunner {
  /** 与 identity 种子用户 merchant1 的插入顺序一致（第 3 个用户） */
  private static final long MERCHANT_USER_ID = 3L;

  private final CategoryMapper categoryMapper;
  private final ProductMapper productMapper;
  private final SkuMapper skuMapper;
  private final ShopMapper shopMapper;
  private final BrandMapper brandMapper;
  private final NavEntryMapper navEntryMapper;
  private final HotKeywordMapper hotKeywordMapper;

  public ProductDataInitializer(
      CategoryMapper categoryMapper,
      ProductMapper productMapper,
      SkuMapper skuMapper,
      ShopMapper shopMapper,
      BrandMapper brandMapper,
      NavEntryMapper navEntryMapper,
      HotKeywordMapper hotKeywordMapper) {
    this.categoryMapper = categoryMapper;
    this.productMapper = productMapper;
    this.skuMapper = skuMapper;
    this.shopMapper = shopMapper;
    this.brandMapper = brandMapper;
    this.navEntryMapper = navEntryMapper;
    this.hotKeywordMapper = hotKeywordMapper;
  }

  @Override
  public void run(String... args) {
    seedCategories();
    seedMallMeta();
    if (productMapper.selectCount(null) > 0) {
      return;
    }
    Brand honor = brandMapper.selectOne(new LambdaQueryWrapper<Brand>().eq(Brand::getName, "荣耀"));
    Brand daily = brandMapper.selectOne(new LambdaQueryWrapper<Brand>().eq(Brand::getName, "日用百选"));
    Shop shop = shopMapper.selectOne(new LambdaQueryWrapper<Shop>().eq(Shop::getName, "荣耀官方旗舰店"));
    long shopId = shop != null ? shop.getId() : 1L;

    Category tablet = categoryMapper.selectOne(new LambdaQueryWrapper<Category>().eq(Category::getName, "平板"));
    Product p1 = product("荣耀平板", "学习娱乐平板", tablet.getId(), shopId, honor.getId(), "1999.00");
    insertSku(p1.getId(), "8G+128G 灰", "1999.00");
    insertSku(p1.getId(), "8G+256G 蓝", "2299.00");

    Category kitchen = categoryMapper.selectOne(new LambdaQueryWrapper<Category>().eq(Category::getName, "厨具"));
    Product p2 = product("保温杯", "500ml 不锈钢", kitchen.getId(), shopId, daily.getId(), "89.00");
    insertSku(p2.getId(), "白色 500ml", "89.00");
  }

  private void seedCategories() {
    if (categoryMapper.selectCount(null) > 0) {
      return;
    }
    Category digital = cat("数码", 0L, 1);
    Category life = cat("生活", 0L, 2);
    cat("手机", digital.getId(), 1);
    cat("平板", digital.getId(), 2);
    cat("家居", life.getId(), 1);
    cat("厨具", life.getId(), 2);
  }

  private void seedMallMeta() {
    if (shopMapper.selectCount(null) == 0) {
      Shop shop = new Shop();
      shop.setName("荣耀官方旗舰店");
      shop.setLogoUrl("https://placehold.co/80x80?text=Shop");
      shop.setOwnerUserId(MERCHANT_USER_ID);
      shop.setSelfOperated(0);
      shop.setStatus(1);
      shop.setIntro("官方授权数码与生活好物");
      shopMapper.insert(shop);
    }
    if (brandMapper.selectCount(null) == 0) {
      brand("荣耀", "https://placehold.co/64?text=H");
      brand("日用百选", "https://placehold.co/64?text=D");
    }
    if (navEntryMapper.selectCount(null) == 0) {
      String[][] nav = {
          {"秒杀", "/seckill"}, {"分类", "/categories"}, {"订单", "/orders"}, {"积分", "/profile"},
          {"店铺", "/shops"}, {"新品", "/"}, {"热卖", "/"}, {"品牌", "/categories"}
      };
      int order = 1;
      for (String[] row : nav) {
        NavEntry e = new NavEntry();
        e.setTitle(row[0]);
        e.setLinkPath(row[1]);
        e.setSortOrder(order++);
        e.setStatus(1);
        navEntryMapper.insert(e);
      }
    }
    if (hotKeywordMapper.selectCount(null) == 0) {
      for (String kw : new String[] {"平板", "保温杯", "荣耀", "数码", "秒杀"}) {
        HotKeyword hk = new HotKeyword();
        hk.setKeyword(kw);
        hk.setShopId(0L);
        hk.setStatus(1);
        hotKeywordMapper.insert(hk);
      }
    }
  }

  private Category cat(String name, Long parentId, int sort) {
    Category c = new Category();
    c.setName(name);
    c.setParentId(parentId);
    c.setSortOrder(sort);
    categoryMapper.insert(c);
    return c;
  }

  private void brand(String name, String logo) {
    Brand b = new Brand();
    b.setName(name);
    b.setLogoUrl(logo);
    brandMapper.insert(b);
  }

  private Product product(String name, String subtitle, Long categoryId, Long shopId, Long brandId, String minPrice) {
    Product p = new Product();
    p.setCategoryId(categoryId);
    p.setShopId(shopId);
    p.setBrandId(brandId);
    p.setName(name);
    p.setSubtitle(subtitle);
    p.setCoverUrl("https://placehold.co/400x400?text=" + name.substring(0, Math.min(4, name.length())));
    p.setStatus(1);
    p.setAuditStatus("APPROVED");
    p.setSalesCount(0);
    p.setMinPrice(new BigDecimal(minPrice));
    productMapper.insert(p);
    return p;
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
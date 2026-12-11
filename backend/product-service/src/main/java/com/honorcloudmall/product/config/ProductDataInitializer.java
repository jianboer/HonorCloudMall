package com.honorcloudmall.product.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.Category;
import com.honorcloudmall.product.domain.HotKeyword;
import com.honorcloudmall.product.domain.NavEntry;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.SceneBundle;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.mapper.BrandMapper;
import com.honorcloudmall.product.mapper.CategoryMapper;
import com.honorcloudmall.product.mapper.HotKeywordMapper;
import com.honorcloudmall.product.mapper.NavEntryMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.SceneBundleMapper;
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
  private final SceneBundleMapper sceneBundleMapper;

  public ProductDataInitializer(
      CategoryMapper categoryMapper,
      ProductMapper productMapper,
      SkuMapper skuMapper,
      ShopMapper shopMapper,
      BrandMapper brandMapper,
      NavEntryMapper navEntryMapper,
      HotKeywordMapper hotKeywordMapper,
      SceneBundleMapper sceneBundleMapper) {
    this.categoryMapper = categoryMapper;
    this.productMapper = productMapper;
    this.skuMapper = skuMapper;
    this.shopMapper = shopMapper;
    this.brandMapper = brandMapper;
    this.navEntryMapper = navEntryMapper;
    this.hotKeywordMapper = hotKeywordMapper;
    this.sceneBundleMapper = sceneBundleMapper;
  }

  @Override
  public void run(String... args) {
    seedCategories();
    seedMallMeta();
    seedDemoProducts();
    seedSceneBundles();
  }

  /** 修复场景套装中文标题乱码，并补齐生日礼物向套装 */
  private void seedSceneBundles() {
    ensureSceneBundle("office", "办公效率套装", "手机+平板+键盘", "2599.00");
    ensureSceneBundle("care", "康养心意礼盒", "保温杯+实用小家电心意组合", "528.00");
    ensureSceneBundle("fruit", "鲜果礼遇组合", "水果礼盒+榨汁好物", "527.00");
    ensureSceneBundle("digital", "数码陪伴礼盒", "耳机/平板等数码心意", "999.00");
  }

  private void ensureSceneBundle(String code, String title, String subtitle, String price) {
    SceneBundle existing = sceneBundleMapper.selectOne(
        new LambdaQueryWrapper<SceneBundle>().eq(SceneBundle::getCode, code));
    if (existing == null) {
      SceneBundle b = new SceneBundle();
      b.setCode(code);
      b.setTitle(title);
      b.setSubtitle(subtitle);
      b.setCoverUrl("https://placehold.co/600x300?text=" + code);
      b.setBundlePrice(new BigDecimal(price));
      b.setStatus(1);
      sceneBundleMapper.insert(b);
      return;
    }
    boolean garb = existing.getTitle() == null
        || existing.getTitle().isBlank()
        || existing.getTitle().chars().filter(c -> c == '?' || c == '\uFFFD').count() >= 3;
    if (garb || !title.equals(existing.getTitle())) {
      existing.setTitle(title);
      existing.setSubtitle(subtitle);
      if (existing.getStatus() == null) {
        existing.setStatus(1);
      }
      sceneBundleMapper.updateById(existing);
    }
  }

  private void seedDemoProducts() {
    Brand honor = brandMapper.selectOne(new LambdaQueryWrapper<Brand>().eq(Brand::getName, "荣耀"));
    Brand daily = brandMapper.selectOne(new LambdaQueryWrapper<Brand>().eq(Brand::getName, "日用百选"));
    Brand audio = brandMapper.selectOne(new LambdaQueryWrapper<Brand>().eq(Brand::getName, "声动科技"));
    Shop shop = shopMapper.selectOne(new LambdaQueryWrapper<Shop>().eq(Shop::getName, "荣耀官方旗舰店"));
    long shopId = shop != null ? shop.getId() : 1L;

    Category tablet = categoryMapper.selectOne(new LambdaQueryWrapper<Category>().eq(Category::getName, "平板"));
    Category phone = categoryMapper.selectOne(new LambdaQueryWrapper<Category>().eq(Category::getName, "手机"));
    Category kitchen = categoryMapper.selectOne(new LambdaQueryWrapper<Category>().eq(Category::getName, "厨具"));
    Category home = categoryMapper.selectOne(new LambdaQueryWrapper<Category>().eq(Category::getName, "家居"));

    if (tablet != null && honor != null) {
      Product p1 = ensureProduct("荣耀平板", "11 英寸 2.5K 护眼屏 · 学习办公", tablet.getId(), shopId, honor.getId(), "1999.00", 1280);
      ensureSku(p1.getId(), "8G+128G 星空灰", "1999.00");
      ensureSku(p1.getId(), "8G+256G 海洋蓝", "2299.00");
    }
    if (kitchen != null && daily != null) {
      Product p2 = ensureProduct("保温杯", "316 不锈钢 · 24h 保温", kitchen.getId(), shopId, daily.getId(), "89.00", 5620);
      ensureSku(p2.getId(), "珍珠白 500ml", "89.00");
      ensureSku(p2.getId(), "曜石黑 500ml", "99.00");
      // 同价颜色：方便规格后悔锁演示免费换
      ensureSku(p2.getId(), "雾灰 500ml", "89.00");
    }
    if (phone != null && honor != null) {
      Product p3 = ensureProduct("荣耀 Magic 手机", "旗舰影像 · 100W 快充", phone.getId(), shopId, honor.getId(), "3999.00", 890);
      ensureSku(p3.getId(), "12G+256G 冰岛白", "3999.00");
      ensureSku(p3.getId(), "12G+512G 墨玉黑", "4499.00");
      ensureSku(p3.getId(), "12G+256G 墨玉黑", "3999.00");
    }
    if (phone != null && audio != null) {
      Product p4 = ensureProduct("荣耀 Buds 无线耳机", "主动降噪 · 36h 续航", phone.getId(), shopId, audio.getId(), "499.00", 3210);
      ensureSku(p4.getId(), "陶瓷白", "499.00");
      ensureSku(p4.getId(), "钛空灰", "529.00");
      ensureSku(p4.getId(), "幻夜黑", "499.00");
    }
    if (home != null && daily != null) {
      Product p5 = ensureProduct("人体工学办公椅", "透气网面 · 腰托可调节", home.getId(), shopId, daily.getId(), "699.00", 430);
      ensureSku(p5.getId(), "黑色 标准版", "699.00");
      ensureSku(p5.getId(), "灰色 脚踏款", "799.00");
    }
    if (home != null && daily != null) {
      Product p6 = ensureProduct("全棉四件套", "60 支长绒棉 · 简约纯色", home.getId(), shopId, daily.getId(), "259.00", 2100);
      ensureSku(p6.getId(), "1.5m 床 · 晴空蓝", "259.00");
      ensureSku(p6.getId(), "1.8m 床 · 米杏色", "299.00");
    }
    if (tablet != null && honor != null) {
      Product p7 = ensureProduct("荣耀蓝牙键盘", "超薄静音 · 多设备切换", tablet.getId(), shopId, honor.getId(), "299.00", 1560);
      ensureSku(p7.getId(), "深空灰", "299.00");
    }
    if (kitchen != null && daily != null) {
      Product p8 = ensureProduct("智能电饭煲", "4L 容量 · APP 预约", kitchen.getId(), shopId, daily.getId(), "399.00", 980);
      ensureSku(p8.getId(), "白色", "399.00");
      ensureSku(p8.getId(), "黑色", "399.00");
      Product p9 = ensureProduct("红富士苹果礼盒", "精选新鲜苹果 · 送礼自用", kitchen.getId(), shopId, daily.getId(), "68.00", 2200);
      ensureSku(p9.getId(), "5 斤装", "68.00");
      ensureSku(p9.getId(), "10 斤装", "118.00");
      Product p10 = ensureProduct("原汁机榨汁机", "慢榨鲜果 · 易清洗", kitchen.getId(), shopId, daily.getId(), "459.00", 860);
      ensureSku(p10.getId(), "白色基础款", "459.00");
      ensureSku(p10.getId(), "银色大口径", "529.00");
      ensureSku(p10.getId(), "黑色基础款", "459.00");
      Product p11 = ensureProduct("不锈钢水果刀", "锋利耐用 · 厨房果切", kitchen.getId(), shopId, daily.getId(), "29.00", 4100);
      ensureSku(p11.getId(), "标准款", "29.00");
    }
  }

  private void seedCategories() {
    Category digital = ensureCategory("数码", 0L, 1);
    Category life = ensureCategory("生活", 0L, 2);
    ensureCategory("手机", digital.getId(), 1);
    ensureCategory("平板", digital.getId(), 2);
    ensureCategory("家居", life.getId(), 1);
    ensureCategory("厨具", life.getId(), 2);
  }

  private Category ensureCategory(String name, Long parentId, int sort) {
    Category existing = categoryMapper.selectOne(new LambdaQueryWrapper<Category>()
        .eq(Category::getName, name)
        .eq(Category::getParentId, parentId));
    if (existing != null) {
      return existing;
    }
    return cat(name, parentId, sort);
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
    } else {
      // 历史数据可能缺店主，导致商家端选择栏看不到已上线店铺
      Shop flagship = shopMapper.selectOne(new LambdaQueryWrapper<Shop>().eq(Shop::getName, "荣耀官方旗舰店"));
      if (flagship != null && (flagship.getOwnerUserId() == null || flagship.getOwnerUserId() <= 0)) {
        flagship.setOwnerUserId(MERCHANT_USER_ID);
        if (flagship.getStatus() == null) {
          flagship.setStatus(1);
        }
        shopMapper.updateById(flagship);
      }
    }
    if (brandMapper.selectCount(null) == 0) {
      brand("荣耀", "https://placehold.co/64?text=H");
      brand("日用百选", "https://placehold.co/64?text=D");
      brand("声动科技", "https://placehold.co/64?text=A");
    } else if (brandMapper.selectCount(new LambdaQueryWrapper<Brand>().eq(Brand::getName, "声动科技")) == 0) {
      brand("声动科技", "https://placehold.co/64?text=A");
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
      for (String kw : new String[] {"平板", "耳机", "手机", "荣耀", "秒杀", "四件套", "电饭煲"}) {
        HotKeyword hk = new HotKeyword();
        hk.setKeyword(kw);
        hk.setShopId(0L);
        hk.setStatus(1);
        hotKeywordMapper.insert(hk);
      }
    } else {
      for (String kw : new String[] {"耳机", "四件套", "电饭煲"}) {
        if (hotKeywordMapper.selectCount(new LambdaQueryWrapper<HotKeyword>().eq(HotKeyword::getKeyword, kw)) == 0) {
          HotKeyword hk = new HotKeyword();
          hk.setKeyword(kw);
          hk.setShopId(0L);
          hk.setStatus(1);
          hotKeywordMapper.insert(hk);
        }
      }
    }
  }

  private Product ensureProduct(
      String name,
      String subtitle,
      Long categoryId,
      Long shopId,
      Long brandId,
      String minPrice,
      int salesCount) {
    Product existing = productMapper.selectOne(new LambdaQueryWrapper<Product>().eq(Product::getName, name));
    if (existing != null) {
      return existing;
    }
    return product(name, subtitle, categoryId, shopId, brandId, minPrice, salesCount);
  }

  private void ensureSku(Long productId, String skuName, String price) {
    Long exists = skuMapper.selectCount(new LambdaQueryWrapper<Sku>()
        .eq(Sku::getProductId, productId)
        .eq(Sku::getSkuName, skuName));
    if (exists != null && exists > 0) {
      return;
    }
    insertSku(productId, skuName, price);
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

  private Product product(
      String name, String subtitle, Long categoryId, Long shopId, Long brandId, String minPrice, int salesCount) {
    Product p = new Product();
    p.setCategoryId(categoryId);
    p.setShopId(shopId);
    p.setBrandId(brandId);
    p.setName(name);
    p.setSubtitle(subtitle);
    p.setCoverUrl("https://placehold.co/600x600/2563eb/ffffff?text=" + encodeCoverLabel(name));
    p.setStatus(1);
    p.setAuditStatus("APPROVED");
    p.setSalesCount(salesCount);
    p.setMinPrice(new BigDecimal(minPrice));
    productMapper.insert(p);
    return p;
  }

  private static String encodeCoverLabel(String name) {
    String label = name.length() > 6 ? name.substring(0, 6) : name;
    try {
      return java.net.URLEncoder.encode(label, java.nio.charset.StandardCharsets.UTF_8);
    } catch (Exception ex) {
      return "Product";
    }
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
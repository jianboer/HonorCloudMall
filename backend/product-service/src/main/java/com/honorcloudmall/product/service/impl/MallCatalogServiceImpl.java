package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.product.service.*;

import com.honorcloudmall.product.service.MallCatalogService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.product.client.dto.RemoteCatalogProduct;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.Category;
import com.honorcloudmall.product.domain.HotKeyword;
import com.honorcloudmall.product.domain.NavEntry;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.domain.SpecAttr;
import com.honorcloudmall.product.domain.SpecAttrValue;
import com.honorcloudmall.product.dto.CategoryTreeNode;
import com.honorcloudmall.product.mapper.BrandMapper;
import com.honorcloudmall.product.mapper.CategoryMapper;
import com.honorcloudmall.product.mapper.HotKeywordMapper;
import com.honorcloudmall.product.mapper.NavEntryMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.ShopMapper;
import com.honorcloudmall.product.mapper.SpecAttrMapper;
import com.honorcloudmall.product.mapper.SpecAttrValueMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class MallCatalogServiceImpl implements MallCatalogService {
  private final CategoryMapper categoryMapper;
  private final ProductMapper productMapper;
  private final ShopMapper shopMapper;
  private final BrandMapper brandMapper;
  private final HotKeywordMapper hotKeywordMapper;
  private final NavEntryMapper navEntryMapper;
  private final SpecAttrMapper specAttrMapper;
  private final SpecAttrValueMapper specAttrValueMapper;
  private final SearchIndexNotifyService searchIndexNotifyService;

  public MallCatalogServiceImpl(
      CategoryMapper categoryMapper,
      ProductMapper productMapper,
      ShopMapper shopMapper,
      BrandMapper brandMapper,
      HotKeywordMapper hotKeywordMapper,
      NavEntryMapper navEntryMapper,
      SpecAttrMapper specAttrMapper,
      SpecAttrValueMapper specAttrValueMapper,
      SearchIndexNotifyService searchIndexNotifyService) {
    this.categoryMapper = categoryMapper;
    this.productMapper = productMapper;
    this.shopMapper = shopMapper;
    this.brandMapper = brandMapper;
    this.hotKeywordMapper = hotKeywordMapper;
    this.navEntryMapper = navEntryMapper;
    this.specAttrMapper = specAttrMapper;
    this.specAttrValueMapper = specAttrValueMapper;
    this.searchIndexNotifyService = searchIndexNotifyService;
  }

  public List<CategoryTreeNode> categoryTree() {
    List<Category> all = categoryMapper.selectList(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
    Map<Long, CategoryTreeNode> map = new HashMap<>();
    for (Category c : all) {
      CategoryTreeNode n = new CategoryTreeNode();
      n.setId(c.getId());
      n.setName(c.getName());
      n.setParentId(c.getParentId());
      map.put(c.getId(), n);
    }
    List<CategoryTreeNode> roots = new ArrayList<>();
    for (CategoryTreeNode n : map.values()) {
      if (n.getParentId() == null || n.getParentId() == 0) {
        roots.add(n);
      } else {
        CategoryTreeNode parent = map.get(n.getParentId());
        if (parent != null) {
          parent.getChildren().add(n);
        } else {
          roots.add(n);
        }
      }
    }
    return roots;
  }

  public PageResult<Product> searchProducts(
      int page, int size, String keyword, Long categoryId, Long brandId, Long shopId,
      BigDecimal minPrice, BigDecimal maxPrice, String sort) {
    return searchProducts(page, size, keyword, categoryId, brandId, shopId, minPrice, maxPrice, sort, true);
  }

  public PageResult<Product> searchProducts(
      int page, int size, String keyword, Long categoryId, Long brandId, Long shopId,
      BigDecimal minPrice, BigDecimal maxPrice, String sort, boolean onlyApproved) {
    LambdaQueryWrapper<Product> qw = new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1);
    if (onlyApproved) {
      qw.and(w -> w.eq(Product::getAuditStatus, "APPROVED").or().isNull(Product::getAuditStatus));
    }
    if (keyword != null && !keyword.isBlank()) {
      qw.like(Product::getName, keyword);
    }
    if (categoryId != null) {
      qw.eq(Product::getCategoryId, categoryId);
    }
    if (brandId != null) {
      qw.eq(Product::getBrandId, brandId);
    }
    if (shopId != null) {
      qw.eq(Product::getShopId, shopId);
    }
    if (minPrice != null) {
      qw.ge(Product::getMinPrice, minPrice);
    }
    if (maxPrice != null) {
      qw.le(Product::getMinPrice, maxPrice);
    }
    if ("sales".equalsIgnoreCase(sort)) {
      qw.orderByDesc(Product::getSalesCount);
    } else if ("new".equalsIgnoreCase(sort)) {
      qw.orderByDesc(Product::getCreatedAt).orderByDesc(Product::getId);
    } else if ("price_asc".equalsIgnoreCase(sort)) {
      qw.orderByAsc(Product::getMinPrice);
    } else if ("price_desc".equalsIgnoreCase(sort)) {
      qw.orderByDesc(Product::getMinPrice);
    } else {
      qw.orderByDesc(Product::getId);
    }
    Page<Product> p = productMapper.selectPage(Page.of(page, size), qw);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  public PageResult<Shop> listShops(int page, int size, String keyword) {
    LambdaQueryWrapper<Shop> qw = new LambdaQueryWrapper<Shop>().eq(Shop::getStatus, 1);
    if (keyword != null && !keyword.isBlank()) {
      qw.like(Shop::getName, keyword);
    }
    Page<Shop> p = shopMapper.selectPage(Page.of(page, size), qw);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  public Shop getShop(Long shopId) {
    Shop shop = shopMapper.selectById(shopId);
    if (shop == null || shop.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "店铺不存在");
    }
    return shop;
  }

  public List<NavEntry> navEntries() {
    return navEntryMapper.selectList(new LambdaQueryWrapper<NavEntry>()
        .eq(NavEntry::getStatus, 1).orderByAsc(NavEntry::getSortOrder));
  }

  public List<HotKeyword> hotKeywords(Long shopId) {
    LambdaQueryWrapper<HotKeyword> qw = new LambdaQueryWrapper<HotKeyword>()
        .eq(HotKeyword::getStatus, 1).orderByAsc(HotKeyword::getSortOrder);
    if (shopId != null) {
      qw.eq(HotKeyword::getShopId, shopId);
    } else {
      qw.eq(HotKeyword::getShopId, 0);
    }
    return hotKeywordMapper.selectList(qw);
  }

  public List<Brand> brands() {
    return brandMapper.selectList(null);
  }

  public Long saveBrand(String name) {
    Brand b = new Brand();
    b.setName(name);
    brandMapper.insert(b);
    return b.getId();
  }

  public Long saveShop(Shop shop) {
    shopMapper.insert(shop);
    return shop.getId();
  }

  public void auditShop(Long shopId, int status) {
    Shop shop = shopMapper.selectById(shopId);
    if (shop == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "店铺不存在");
    }
    shop.setStatus(status);
    shopMapper.updateById(shop);
  }

  public Long saveHotKeyword(String keyword, Long shopId) {
    HotKeyword hk = new HotKeyword();
    hk.setKeyword(keyword);
    hk.setShopId(shopId != null ? shopId : 0L);
    hk.setStatus(1);
    hotKeywordMapper.insert(hk);
    return hk.getId();
  }

  public Long saveSpecAttr(String name, List<String> values) {
    SpecAttr attr = new SpecAttr();
    attr.setName(name);
    specAttrMapper.insert(attr);
    if (values != null) {
      for (String v : values) {
        SpecAttrValue val = new SpecAttrValue();
        val.setAttrId(attr.getId());
        val.setValue(v);
        specAttrValueMapper.insert(val);
      }
    }
    return attr.getId();
  }

  public List<SpecAttr> listAttrs() {
    return specAttrMapper.selectList(null);
  }

  public List<SpecAttrValue> listAttrValues(Long attrId) {
    return specAttrValueMapper.selectList(new LambdaQueryWrapper<SpecAttrValue>().eq(SpecAttrValue::getAttrId, attrId));
  }

  public Shop shopByOwner(Long userId) {
    return shopMapper.selectOne(new LambdaQueryWrapper<Shop>().eq(Shop::getOwnerUserId, userId));
  }

  public Long saveCategory(String name, Long parentId, Integer sortOrder) {
    Category c = new Category();
    c.setName(name);
    c.setParentId(parentId != null ? parentId : 0L);
    c.setSortOrder(sortOrder != null ? sortOrder : 0);
    categoryMapper.insert(c);
    return c.getId();
  }

  public void deleteCategory(Long id) {
    Long children = categoryMapper.selectCount(new LambdaQueryWrapper<Category>().eq(Category::getParentId, id));
    if (children > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "请先删除子分类");
    }
    categoryMapper.deleteById(id);
  }

  public PageResult<Product> pendingProducts(int page, int size) {
    LambdaQueryWrapper<Product> qw = new LambdaQueryWrapper<Product>().eq(Product::getAuditStatus, "PENDING");
    Page<Product> p = productMapper.selectPage(Page.of(page, size), qw);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  public void auditProduct(Long productId, boolean pass) {
    Product p = productMapper.selectById(productId);
    if (p == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "商品不存在");
    }
    p.setAuditStatus(pass ? "APPROVED" : "REJECTED");
    if (!pass) {
      p.setStatus(0);
    }
    productMapper.updateById(p);
    if (pass && p.getStatus() != null && p.getStatus() == 1) {
      searchIndexNotifyService.syncProduct(productId);
    } else {
      searchIndexNotifyService.removeProduct(productId);
    }
  }

  public RemoteCatalogProduct catalogProductForSearch(Long productId) {
    Product p = productMapper.selectById(productId);
    if (p == null || p.getStatus() == null || p.getStatus() != 1) {
      return null;
    }
    String audit = p.getAuditStatus();
    if (audit != null && !audit.isBlank() && !"APPROVED".equals(audit)) {
      return null;
    }
    RemoteCatalogProduct doc = new RemoteCatalogProduct();
    doc.setId(p.getId());
    doc.setShopId(p.getShopId());
    doc.setBrandId(p.getBrandId());
    doc.setCategoryId(p.getCategoryId());
    doc.setName(p.getName());
    doc.setSubtitle(p.getSubtitle());
    doc.setCoverUrl(p.getCoverUrl());
    doc.setSalesCount(p.getSalesCount());
    doc.setMinPrice(p.getMinPrice());
    doc.setCreatedAt(p.getCreatedAt());
    return doc;
  }

  public void bumpSales(Long productId, int quantity) {
    Product p = productMapper.selectById(productId);
    if (p == null) {
      return;
    }
    p.setSalesCount((p.getSalesCount() != null ? p.getSalesCount() : 0) + quantity);
    productMapper.updateById(p);
  }
}
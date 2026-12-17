package com.honorcloudmall.product.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.product.client.dto.RemoteCatalogProduct;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.Category;
import com.honorcloudmall.product.domain.HomeProductPick;
import com.honorcloudmall.product.domain.HotKeyword;
import com.honorcloudmall.product.domain.NavEntry;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.domain.SpecAttr;
import com.honorcloudmall.product.domain.SpecAttrValue;
import com.honorcloudmall.product.dto.CategoryTreeNode;
import com.honorcloudmall.product.mapper.BrandMapper;
import com.honorcloudmall.product.mapper.CategoryMapper;
import com.honorcloudmall.product.mapper.HomeProductPickMapper;
import com.honorcloudmall.product.mapper.HotKeywordMapper;
import com.honorcloudmall.product.mapper.NavEntryMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.ShopMapper;
import com.honorcloudmall.product.mapper.SpecAttrMapper;
import com.honorcloudmall.product.mapper.SpecAttrValueMapper;
import com.honorcloudmall.product.service.MallCatalogService;
import com.honorcloudmall.product.service.SearchIndexNotifyService;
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
  private final HomeProductPickMapper homeProductPickMapper;

  public MallCatalogServiceImpl(
      CategoryMapper categoryMapper,
      ProductMapper productMapper,
      ShopMapper shopMapper,
      BrandMapper brandMapper,
      HotKeywordMapper hotKeywordMapper,
      NavEntryMapper navEntryMapper,
      SpecAttrMapper specAttrMapper,
      SpecAttrValueMapper specAttrValueMapper,
      SearchIndexNotifyService searchIndexNotifyService,
      HomeProductPickMapper homeProductPickMapper) {
    this.categoryMapper = categoryMapper;
    this.productMapper = productMapper;
    this.shopMapper = shopMapper;
    this.brandMapper = brandMapper;
    this.hotKeywordMapper = hotKeywordMapper;
    this.navEntryMapper = navEntryMapper;
    this.specAttrMapper = specAttrMapper;
    this.specAttrValueMapper = specAttrValueMapper;
    this.searchIndexNotifyService = searchIndexNotifyService;
    this.homeProductPickMapper = homeProductPickMapper;
  }

  @Override
  public List<CategoryTreeNode> categoryTree() {
    List<Category> all = categoryMapper.selectAllOrdered();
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

  @Override
  public PageResult<Product> searchProducts(
      int page, int size, String keyword, Long categoryId, Long brandId, Long shopId,
      BigDecimal minPrice, BigDecimal maxPrice, String sort) {
    return searchProducts(page, size, keyword, categoryId, brandId, shopId, minPrice, maxPrice, sort, true);
  }

  @Override
  public PageResult<Product> searchProducts(
      int page, int size, String keyword, Long categoryId, Long brandId, Long shopId,
      BigDecimal minPrice, BigDecimal maxPrice, String sort, boolean onlyApproved) {
    IPage<Product> p = productMapper.searchProductsPage(
        Page.of(page, size), onlyApproved, keyword, categoryId, brandId, shopId, minPrice, maxPrice, sort);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  @Override
  public PageResult<Shop> listShops(int page, int size, String keyword) {
    IPage<Shop> p = shopMapper.selectActivePage(Page.of(page, size), keyword);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  @Override
  public Shop getShop(Long shopId) {
    Shop shop = shopMapper.selectById(shopId);
    if (shop == null || shop.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "店铺不存在");
    }
    return shop;
  }

  @Override
  public List<NavEntry> navEntries() {
    return navEntryMapper.selectActiveOrdered();
  }

  @Override
  public List<HotKeyword> hotKeywords(Long shopId) {
    Long sid = shopId != null ? shopId : 0L;
    return hotKeywordMapper.selectActiveByShopId(sid);
  }

  @Override
  public List<Brand> brands() {
    return brandMapper.selectList(null);
  }

  @Override
  public Long saveBrand(String name, Long shopId, String logoUrl) {
    if (name == null || name.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "品牌名称不能为空");
    }
    Brand b = new Brand();
    b.setName(name.trim());
    b.setShopId(shopId);
    if (logoUrl != null) {
      b.setLogoUrl(logoUrl);
    }
    brandMapper.insert(b);
    return b.getId();
  }

  @Override
  public void updateBrand(Long id, String name, Long shopId, String logoUrl) {
    if (name == null || name.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "品牌名称不能为空");
    }
    Brand b = brandMapper.selectById(id);
    if (b == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "品牌不存在");
    }
    b.setName(name.trim());
    if (shopId != null) {
      b.setShopId(shopId);
    }
    if (logoUrl != null) {
      b.setLogoUrl(logoUrl);
    }
    brandMapper.updateById(b);
  }

  @Override
  public void deleteBrand(Long id) {
    Brand b = brandMapper.selectById(id);
    if (b == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "品牌不存在");
    }
    long used = productMapper.countByBrandId(id);
    if (used > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "品牌下仍有商品，无法删除");
    }
    brandMapper.deleteById(id);
  }

  @Override
  public List<Brand> brandsForShop(Long shopId) {
    List<Brand> listed = brandMapper.selectForShopListing(shopId);
    if (shopId != null) {
      List<Long> fromProducts = productMapper.selectDistinctBrandIdsByShopId(shopId);
      for (Long brandId : fromProducts) {
        if (listed.stream().noneMatch(b -> b.getId().equals(brandId))) {
          Brand extra = brandMapper.selectById(brandId);
          if (extra != null) {
            listed.add(extra);
          }
        }
      }
    }
    return listed;
  }

  @Override
  public Long saveShop(Shop shop) {
    if (shop.getOwnerUserId() == null || shop.getOwnerUserId() <= 0) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请选择店主账号");
    }
    if (shop.getStatus() == null) {
      shop.setStatus(1);
    }
    shopMapper.insert(shop);
    return shop.getId();
  }

  @Override
  public List<Shop> allShops() {
    return shopMapper.selectAllOrderedById();
  }

  @Override
  public void updateShop(Long id, Shop patch) {
    Shop shop = shopMapper.selectById(id);
    if (shop == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "店铺不存在");
    }
    if (patch.getName() != null && !patch.getName().isBlank()) {
      shop.setName(patch.getName().trim());
    }
    if (patch.getIntro() != null) {
      shop.setIntro(patch.getIntro());
    }
    if (patch.getOwnerUserId() != null) {
      if (patch.getOwnerUserId() <= 0) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "请选择店主账号");
      }
      shop.setOwnerUserId(patch.getOwnerUserId());
    }
    if (patch.getStatus() != null) {
      shop.setStatus(patch.getStatus());
    }
    shopMapper.updateById(shop);
  }

  @Override
  public void auditShop(Long shopId, int status) {
    Shop shop = shopMapper.selectById(shopId);
    if (shop == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "店铺不存在");
    }
    if (status == 1 && (shop.getOwnerUserId() == null || shop.getOwnerUserId() <= 0)) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请先绑定店主再上线，否则商家端切换栏看不到该店铺");
    }
    shop.setStatus(status);
    shopMapper.updateById(shop);
  }

  @Override
  public Long saveHotKeyword(String keyword, Long shopId) {
    HotKeyword hk = new HotKeyword();
    hk.setKeyword(keyword);
    hk.setShopId(shopId != null ? shopId : 0L);
    hk.setStatus(1);
    hotKeywordMapper.insert(hk);
    return hk.getId();
  }

  @Override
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

  @Override
  public List<SpecAttr> listAttrs() {
    return specAttrMapper.selectList(null);
  }

  @Override
  public List<SpecAttrValue> listAttrValues(Long attrId) {
    return specAttrValueMapper.selectByAttrId(attrId);
  }

  @Override
  public Shop shopByOwner(Long userId) {
    return shopMapper.selectFirstByOwnerUserId(userId);
  }

  @Override
  public List<Shop> shopsByOwner(Long userId) {
    return shopMapper.selectByOwnerUserIdOrdered(userId);
  }

  @Override
  public Shop resolveOwnedShop(Long userId, Long shopId) {
    if (shopId != null) {
      Shop shop = shopMapper.selectById(shopId);
      if (shop == null || !userId.equals(shop.getOwnerUserId())) {
        throw new BusinessException(ErrorCodes.FORBIDDEN, "无权操作该店铺");
      }
      return shop;
    }
    List<Shop> shops = shopsByOwner(userId);
    if (shops.isEmpty()) {
      return null;
    }
    if (shops.size() > 1) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "您拥有多个店铺，请指定 shopId");
    }
    return shops.get(0);
  }

  @Override
  public void markNewArrival(Long productId) {
    if (productId == null) {
      return;
    }
    long exists = homeProductPickMapper.countByPickTypeAndProductId("NEW", productId);
    if (exists > 0) {
      return;
    }
    HomeProductPick pick = new HomeProductPick();
    pick.setProductId(productId);
    pick.setPickType("NEW");
    pick.setSortOrder(0);
    homeProductPickMapper.insert(pick);
  }

  @Override
  public Long saveCategory(String name, Long parentId, Integer sortOrder) {
    Category c = new Category();
    c.setName(name);
    c.setParentId(parentId != null ? parentId : 0L);
    c.setSortOrder(sortOrder != null ? sortOrder : 0);
    categoryMapper.insert(c);
    return c.getId();
  }

  @Override
  public void deleteCategory(Long id) {
    long children = categoryMapper.countByParentId(id);
    if (children > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "请先删除子分类");
    }
    categoryMapper.deleteById(id);
  }

  @Override
  public PageResult<Product> pendingProducts(int page, int size) {
    IPage<Product> p = productMapper.selectPendingPage(Page.of(page, size));
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  @Override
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
      markNewArrival(productId);
    } else {
      searchIndexNotifyService.removeProduct(productId);
    }
  }

  @Override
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

  @Override
  public void bumpSales(Long productId, int quantity) {
    Product p = productMapper.selectById(productId);
    if (p == null) {
      return;
    }
    p.setSalesCount((p.getSalesCount() != null ? p.getSalesCount() : 0) + quantity);
    productMapper.updateById(p);
  }
}
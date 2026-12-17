package com.honorcloudmall.product.service;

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
import java.math.BigDecimal;
import java.util.List;

public interface MallCatalogService {

  List<CategoryTreeNode> categoryTree();

  PageResult<Product> searchProducts(
      int page, int size, String keyword, Long categoryId, Long brandId, Long shopId,
      BigDecimal minPrice, BigDecimal maxPrice, String sort);

  PageResult<Product> searchProducts(
      int page, int size, String keyword, Long categoryId, Long brandId, Long shopId,
      BigDecimal minPrice, BigDecimal maxPrice, String sort, boolean onlyApproved);

  PageResult<Shop> listShops(int page, int size, String keyword);

  Shop getShop(Long shopId);

  List<NavEntry> navEntries();

  List<HotKeyword> hotKeywords(Long shopId);

  List<Brand> brands();

  Long saveBrand(String name, Long shopId, String logoUrl);

  void updateBrand(Long id, String name, Long shopId, String logoUrl);

  void deleteBrand(Long id);

  List<Brand> brandsForShop(Long shopId);

  Long saveShop(Shop shop);

  List<Shop> allShops();

  void updateShop(Long id, Shop patch);

  void auditShop(Long shopId, int status);

  Long saveHotKeyword(String keyword, Long shopId);

  Long saveSpecAttr(String name, List<String> values);

  List<SpecAttr> listAttrs();

  List<SpecAttrValue> listAttrValues(Long attrId);

  Shop shopByOwner(Long userId);

  List<Shop> shopsByOwner(Long userId);

  Shop resolveOwnedShop(Long userId, Long shopId);

  void markNewArrival(Long productId);

  Long saveCategory(String name, Long parentId, Integer sortOrder);

  void deleteCategory(Long id);

  PageResult<Product> pendingProducts(int page, int size);

  void auditProduct(Long productId, boolean pass);

  RemoteCatalogProduct catalogProductForSearch(Long productId);

  void bumpSales(Long productId, int quantity);
}
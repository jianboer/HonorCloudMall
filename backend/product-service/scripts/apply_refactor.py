#!/usr/bin/env python3
"""Add mapper methods/XML and split services into interface + impl."""
from __future__ import annotations

import re
import textwrap
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "src/main/java/com/honorcloudmall/product"
XML_DIR = ROOT / "src/main/resources/mapper"
SERVICE_DIR = SRC / "service"
IMPL_DIR = SERVICE_DIR / "impl"

# --- Mapper Java interfaces ---
MAPPER_JAVA: dict[str, str] = {}

def mapper_java(name: str, methods: str) -> None:
    MAPPER_JAVA[name] = f"""package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.honorcloudmall.product.domain.{name.replace('Mapper', '')};
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface {name} extends BaseMapper<{name.replace('Mapper', '')}> {{
{methods}
}}
"""

mapper_java("ProductMapper", textwrap.indent("""
  List<Long> selectIdListByShopId(@Param("shopId") Long shopId);

  long countByBrandId(@Param("brandId") Long brandId);

  List<Long> selectDistinctBrandIdsByShopId(@Param("shopId") Long shopId);

  List<Long> selectIdListByShopIdLimited(@Param("shopId") Long shopId, @Param("limit") int limit);

  Product selectByName(@Param("name") String name);

  IPage<Product> selectCatalogPage(IPage<Product> page, @Param("keyword") String keyword);

  IPage<Product> searchProductsPage(
      IPage<Product> page,
      @Param("onlyApproved") boolean onlyApproved,
      @Param("keyword") String keyword,
      @Param("categoryId") Long categoryId,
      @Param("brandId") Long brandId,
      @Param("shopId") Long shopId,
      @Param("minPrice") BigDecimal minPrice,
      @Param("maxPrice") BigDecimal maxPrice,
      @Param("sort") String sort);

  IPage<Product> selectPendingPage(IPage<Product> page);

  List<Product> selectOnSaleOrdered(@Param("orderMode") String orderMode, @Param("limit") int limit);
""", "  "))

mapper_java("CategoryMapper", textwrap.indent("""
  List<Category> selectAllOrdered();

  long countByParentId(@Param("parentId") Long parentId);

  Category selectByNameAndParentId(@Param("name") String name, @Param("parentId") Long parentId);
""", "  "))

mapper_java("SkuMapper", textwrap.indent("""
  List<Long> selectIdListByProductIds(@Param("productIds") List<Long> productIds);

  List<Sku> selectByProductId(@Param("productId") Long productId);

  Sku selectCheapestByProductId(@Param("productId") Long productId);

  long countByProductIdAndSkuName(@Param("productId") Long productId, @Param("skuName") String skuName);
""", "  "))

mapper_java("ShopMapper", textwrap.indent("""
  Shop selectByName(@Param("name") String name);

  Shop selectFirstByOwnerUserId(@Param("userId") Long userId);

  List<Shop> selectByOwnerUserIdOrdered(@Param("userId") Long userId);

  List<Shop> selectAllOrderedById();

  IPage<Shop> selectActivePage(IPage<Shop> page, @Param("keyword") String keyword);
""", "  "))

mapper_java("BrandMapper", textwrap.indent("""
  Brand selectByName(@Param("name") String name);

  long countByName(@Param("name") String name);

  List<Brand> selectForShopListing(@Param("shopId") Long shopId);

  List<Brand> selectOrderedWithLimit(@Param("limit") int limit);
""", "  "))

mapper_java("BannerMapper", textwrap.indent("""
  List<Banner> selectActiveByShopId(@Param("shopId") Long shopId);
""", "  "))

mapper_java("BrandFollowMapper", textwrap.indent("""
  long countByUserAndBrand(@Param("userId") Long userId, @Param("brandId") Long brandId);

  int deleteByUserAndBrand(@Param("userId") Long userId, @Param("brandId") Long brandId);

  List<BrandFollow> selectByUserOrdered(@Param("userId") Long userId);
""", "  "))

mapper_java("ShopFollowMapper", textwrap.indent("""
  long countByUserAndShop(@Param("userId") Long userId, @Param("shopId") Long shopId);

  int deleteByUserAndShop(@Param("userId") Long userId, @Param("shopId") Long shopId);

  List<ShopFollow> selectByUserOrdered(@Param("userId") Long userId);
""", "  "))

mapper_java("SearchHistoryMapper", textwrap.indent("""
  List<SearchHistory> selectRecentByUser(@Param("userId") Long userId, @Param("limit") int limit);
""", "  "))

mapper_java("ProductFootprintMapper", textwrap.indent("""
  List<ProductFootprint> selectRecentByUser(@Param("userId") Long userId, @Param("limit") int limit);

  List<ProductFootprint> selectByUserSince(
      @Param("userId") Long userId,
      @Param("since") java.time.LocalDateTime since,
      @Param("limit") int limit);
""", "  "))

mapper_java("ProductReviewMapper", textwrap.indent("""
  List<ProductReview> selectByProductIdOrdered(@Param("productId") Long productId);

  long countByProductAndUser(@Param("productId") Long productId, @Param("userId") Long userId);

  List<ProductReview> selectByProductIdsLimited(@Param("productIds") List<Long> productIds, @Param("limit") int limit);
""", "  "))

mapper_java("PreferenceAreaMapper", textwrap.indent("""
  List<PreferenceArea> selectActiveOrdered();

  List<PreferenceArea> selectAllOrdered();
""", "  "))

mapper_java("PreferenceAreaProductMapper", textwrap.indent("""
  int deleteByAreaId(@Param("areaId") Long areaId);

  List<PreferenceAreaProduct> selectByAreaIdOrdered(@Param("areaId") Long areaId);
""", "  "))

mapper_java("SceneBundleMapper", textwrap.indent("""
  List<SceneBundle> selectActive();

  SceneBundle selectByCode(@Param("code") String code);
""", "  "))

mapper_java("SceneBundleItemMapper", textwrap.indent("""
  List<SceneBundleItem> selectByBundleId(@Param("bundleId") Long bundleId);
""", "  "))

mapper_java("DeviceProfileMapper", textwrap.indent("""
  long countByOrderId(@Param("orderId") Long orderId);

  List<DeviceProfile> selectByUserOrdered(@Param("userId") Long userId);
""", "  "))

mapper_java("WarrantyRecordMapper", textwrap.indent("""
  WarrantyRecord selectFirstByDeviceProfileId(@Param("deviceProfileId") Long deviceProfileId);
""", "  "))

mapper_java("UserProductAlertMapper", textwrap.indent("""
  List<UserProductAlert> selectByUserOrdered(@Param("userId") Long userId);

  UserProductAlert selectByUserProductAndType(
      @Param("userId") Long userId,
      @Param("productId") Long productId,
      @Param("alertType") String alertType);

  int deleteByUserProductAndType(
      @Param("userId") Long userId,
      @Param("productId") Long productId,
      @Param("alertType") String alertType);

  List<UserProductAlert> selectPending();
""", "  "))

mapper_java("HomeBrandPickMapper", textwrap.indent("""
  List<HomeBrandPick> selectOrderedWithLimit(@Param("limit") int limit);
""", "  "))

mapper_java("HomeProductPickMapper", textwrap.indent("""
  List<HomeProductPick> selectByPickTypeOrdered(@Param("pickType") String pickType, @Param("limit") int limit);

  long countByPickTypeAndProductId(@Param("pickType") String pickType, @Param("productId") Long productId);
""", "  "))

mapper_java("SubjectMapper", textwrap.indent("""
  List<Subject> selectActiveOrderedWithLimit(@Param("limit") int limit);

  Subject selectByTitle(@Param("title") String title);
""", "  "))

mapper_java("SubjectProductMapper", textwrap.indent("""
  List<SubjectProduct> selectBySubjectId(@Param("subjectId") Long subjectId);
""", "  "))

mapper_java("NavEntryMapper", textwrap.indent("""
  List<NavEntry> selectActiveOrdered();
""", "  "))

mapper_java("HotKeywordMapper", textwrap.indent("""
  long countByKeyword(@Param("keyword") String keyword);

  List<HotKeyword> selectActiveByShopId(@Param("shopId") Long shopId);
""", "  "))

mapper_java("SpecAttrValueMapper", textwrap.indent("""
  List<SpecAttrValue> selectByAttrId(@Param("attrId") Long attrId);
""", "  "))

# Mappers with only resultMap — minimal java (BaseMapper only) stay as-is for SpecAttrMapper

XML_SNIPPETS: dict[str, str] = {}

XML_SNIPPETS["ProductMapper"] = r"""
  <sql id="On_Sale_Where">
    status = 1
    AND (audit_status = 'APPROVED' OR audit_status IS NULL)
  </sql>

  <select id="selectIdListByShopId" resultType="long">
    SELECT id FROM products WHERE shop_id = #{shopId}
  </select>

  <select id="countByBrandId" resultType="long">
    SELECT COUNT(1) FROM products WHERE brand_id = #{brandId}
  </select>

  <select id="selectDistinctBrandIdsByShopId" resultType="long">
    SELECT DISTINCT brand_id FROM products
    WHERE shop_id = #{shopId} AND brand_id IS NOT NULL
  </select>

  <select id="selectIdListByShopIdLimited" resultType="long">
    SELECT id FROM products WHERE shop_id = #{shopId} LIMIT #{limit}
  </select>

  <select id="selectByName" resultMap="ProductResultMap">
    SELECT <include refid="Base_Column_List"/> FROM products WHERE name = #{name} LIMIT 1
  </select>

  <select id="selectCatalogPage" resultMap="ProductResultMap">
    SELECT <include refid="Base_Column_List"/> FROM products
  endif_placeholder
"""

if __name__ == "__main__":
    print("partial stub — run full version from shell")
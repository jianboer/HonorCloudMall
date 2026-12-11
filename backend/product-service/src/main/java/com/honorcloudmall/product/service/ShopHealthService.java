package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.ProductReview;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.dto.ShopHealthDto;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.ProductReviewMapper;
import com.honorcloudmall.product.mapper.ShopMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ShopHealthService {
  private final ShopMapper shopMapper;
  private final ProductMapper productMapper;
  private final ProductReviewMapper reviewMapper;

  public ShopHealthService(ShopMapper shopMapper, ProductMapper productMapper, ProductReviewMapper reviewMapper) {
    this.shopMapper = shopMapper;
    this.productMapper = productMapper;
    this.reviewMapper = reviewMapper;
  }

  public ShopHealthDto health(Long shopId) {
    Shop shop = shopMapper.selectById(shopId);
    if (shop == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "店铺不存在");
    }
    List<Product> products = productMapper.selectList(new LambdaQueryWrapper<Product>()
        .eq(Product::getShopId, shopId)
        .select(Product::getId)
        .last("LIMIT 200"));
    List<Long> productIds = products.stream().map(Product::getId).toList();
    List<ProductReview> reviews = productIds.isEmpty()
        ? List.of()
        : reviewMapper.selectList(new LambdaQueryWrapper<ProductReview>()
            .in(ProductReview::getProductId, productIds)
            .last("LIMIT 300"));

    long reviewCount = reviews.size();
    long replyCount = reviews.stream().filter(r -> r.getMerchantReply() != null && !r.getMerchantReply().isBlank()).count();
    double avgRating = reviewCount == 0
        ? 4.6
        : reviews.stream().mapToInt(r -> r.getRating() != null ? r.getRating() : 5).average().orElse(4.6);
    double ratingScore = Math.min(100, Math.round(avgRating / 5.0 * 1000) / 10.0);
    double replyScore = reviewCount == 0 ? 80 : Math.min(100, Math.round(replyCount * 1000.0 / reviewCount) / 10.0);
    boolean selfOperated = shop.getSelfOperated() != null && shop.getSelfOperated() == 1;
    double serviceScore = selfOperated ? 92 : 78;
    if (shop.getStatus() != null && shop.getStatus() == 1) {
      serviceScore = Math.min(100, serviceScore + 4);
    }
    double overall = Math.round((ratingScore * 0.45 + replyScore * 0.3 + serviceScore * 0.25) * 10) / 10.0;
    String summary = selfOperated
        ? "官方自营 · 评分稳健，售后响应较好"
        : (overall >= 85
            ? "口碑不错，适合放心下单"
            : "综合表现中等，可结合评价再决策");
    return new ShopHealthDto(
        shop.getId(),
        shop.getName(),
        ratingScore,
        replyScore,
        serviceScore,
        overall,
        reviewCount,
        replyCount,
        selfOperated,
        summary);
  }
}

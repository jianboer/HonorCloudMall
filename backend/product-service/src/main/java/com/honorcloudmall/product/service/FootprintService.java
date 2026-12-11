package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.ProductFootprint;
import com.honorcloudmall.product.dto.HesitationProductDto;
import com.honorcloudmall.product.mapper.ProductFootprintMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class FootprintService {
  private final ProductFootprintMapper footprintMapper;
  private final ProductMapper productMapper;

  public FootprintService(ProductFootprintMapper footprintMapper, ProductMapper productMapper) {
    this.footprintMapper = footprintMapper;
    this.productMapper = productMapper;
  }

  public void record(Long userId, Long productId) {
    if (userId == null || productId == null) {
      return;
    }
    ProductFootprint row = new ProductFootprint();
    row.setUserId(userId);
    row.setProductId(productId);
    row.setViewedAt(LocalDateTime.now());
    footprintMapper.insert(row);
  }

  public List<Product> recentProducts(Long userId) {
    return recentProducts(userId, 50);
  }

  public List<Product> recentProducts(Long userId, int limit) {
    int max = Math.max(1, Math.min(limit, 100));
    List<ProductFootprint> rows = footprintMapper.selectList(new LambdaQueryWrapper<ProductFootprint>()
        .eq(ProductFootprint::getUserId, userId).orderByDesc(ProductFootprint::getViewedAt).last("LIMIT " + max));
    Set<Long> ids = new LinkedHashSet<>();
    for (ProductFootprint row : rows) {
      ids.add(row.getProductId());
    }
    if (ids.isEmpty()) {
      return List.of();
    }
    List<Product> list = new ArrayList<>();
    for (Long id : ids) {
      Product p = productMapper.selectById(id);
      if (p != null) {
        list.add(p);
      }
    }
    return list;
  }

  /** 犹豫清单：近 14 天重复浏览 ≥2 次的商品 */
  public List<HesitationProductDto> hesitationProducts(Long userId, int limit) {
    int max = Math.max(1, Math.min(limit, 20));
    LocalDateTime since = LocalDateTime.now().minusDays(14);
    List<ProductFootprint> rows = footprintMapper.selectList(new LambdaQueryWrapper<ProductFootprint>()
        .eq(ProductFootprint::getUserId, userId)
        .ge(ProductFootprint::getViewedAt, since)
        .orderByDesc(ProductFootprint::getViewedAt)
        .last("LIMIT 200"));
    Map<Long, Integer> counts = new HashMap<>();
    Map<Long, LocalDateTime> latest = new HashMap<>();
    for (ProductFootprint row : rows) {
      counts.merge(row.getProductId(), 1, Integer::sum);
      latest.merge(row.getProductId(), row.getViewedAt(), (a, b) -> a.isAfter(b) ? a : b);
    }
    List<Map.Entry<Long, Integer>> ranked = counts.entrySet().stream()
        .filter(e -> e.getValue() >= 2)
        .sorted(Comparator
            .<Map.Entry<Long, Integer>>comparingInt(Map.Entry::getValue).reversed()
            .thenComparing(e -> latest.get(e.getKey()), Comparator.reverseOrder()))
        .limit(max)
        .toList();
    List<HesitationProductDto> out = new ArrayList<>();
    for (Map.Entry<Long, Integer> e : ranked) {
      Product p = productMapper.selectById(e.getKey());
      if (p == null) {
        continue;
      }
      int n = e.getValue();
      String hint = n >= 4
          ? "你已反复查看 " + n + " 次，今晚优惠可能变动，建议尽快决策"
          : "近两周看过 " + n + " 次，可加入对比或设置降价提醒";
      out.add(new HesitationProductDto(
          p.getId(),
          p.getName(),
          p.getSubtitle(),
          p.getCoverUrl(),
          p.getMinPrice(),
          p.getSalesCount(),
          n,
          hint));
    }
    return out;
  }
}
package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.ProductFootprint;
import com.honorcloudmall.product.mapper.ProductFootprintMapper;
import com.honorcloudmall.product.mapper.ProductMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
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
}
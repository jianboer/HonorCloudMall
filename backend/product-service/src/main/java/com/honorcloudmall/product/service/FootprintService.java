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

public interface FootprintService {
  public void record(Long userId, Long productId);
  public List<Product> recentProducts(Long userId);
}

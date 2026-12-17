package com.honorcloudmall.product.service;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.ProductFootprint;
import com.honorcloudmall.product.dto.HesitationProductDto;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

public interface FootprintService {
  void record(Long userId, Long productId);

  List<Product> recentProducts(Long userId);

  List<Product> recentProducts(Long userId, int limit);

  List<HesitationProductDto> hesitationProducts(Long userId, int limit);
}

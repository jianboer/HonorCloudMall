package com.honorcloudmall.product.service;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.ProductReview;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.dto.ShopHealthDto;
import java.util.List;
import org.springframework.stereotype.Service;

public interface ShopHealthService {
  ShopHealthDto health(Long shopId);
}

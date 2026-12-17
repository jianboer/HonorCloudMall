package com.honorcloudmall.product.service;

import com.honorcloudmall.product.dto.ProductAlertDto;
import java.math.BigDecimal;
import java.util.List;

public interface ProductAlertService {

  String TYPE_PRICE_DROP = "PRICE_DROP";
  String TYPE_ARRIVAL = "ARRIVAL";

  List<ProductAlertDto> listMine(Long userId);

  void subscribe(Long userId, Long productId, String alertType, BigDecimal targetPrice);

  void unsubscribe(Long userId, Long productId, String alertType);

  void scanPendingAlerts();
}
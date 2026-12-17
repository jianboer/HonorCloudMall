package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.client.IdentityNotificationClient;
import com.honorcloudmall.product.client.InventoryStockClient;
import com.honorcloudmall.product.client.dto.RemoteSkuStock;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.domain.UserProductAlert;
import com.honorcloudmall.product.dto.ProductAlertDto;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.SkuMapper;
import com.honorcloudmall.product.mapper.UserProductAlertMapper;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface ProductAlertService {
  String TYPE_PRICE_DROP = "PRICE_DROP";
  String TYPE_ARRIVAL = "ARRIVAL";
  public List<ProductAlertDto> listMine(Long userId);
  public void subscribe(Long userId, Long productId, String alertType, BigDecimal targetPrice);
  public void unsubscribe(Long userId, Long productId, String alertType);
  public void scanPendingAlerts();
}

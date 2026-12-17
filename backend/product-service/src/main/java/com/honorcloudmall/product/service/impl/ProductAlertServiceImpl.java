package com.honorcloudmall.product.service.impl;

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
import com.honorcloudmall.product.service.ProductAlertService;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductAlertServiceImpl implements ProductAlertService {
  private final UserProductAlertMapper alertMapper;
  private final ProductMapper productMapper;
  private final SkuMapper skuMapper;
  private final IdentityNotificationClient notificationClient;
  private final InventoryStockClient inventoryStockClient;

  public ProductAlertServiceImpl(
      UserProductAlertMapper alertMapper,
      ProductMapper productMapper,
      SkuMapper skuMapper,
      IdentityNotificationClient notificationClient,
      InventoryStockClient inventoryStockClient) {
    this.alertMapper = alertMapper;
    this.productMapper = productMapper;
    this.skuMapper = skuMapper;
    this.notificationClient = notificationClient;
    this.inventoryStockClient = inventoryStockClient;
  }

  @Override
  public List<ProductAlertDto> listMine(Long userId) {
    List<UserProductAlert> rows = alertMapper.selectByUserOrdered(userId);
    return rows.stream().map(this::toDto).toList();
  }

  @Override
  @Transactional
  public void subscribe(Long userId, Long productId, String alertType, BigDecimal targetPrice) {
    Product product = productMapper.selectById(productId);
    if (product == null || product.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "商品不存在");
    }
    if (!TYPE_PRICE_DROP.equals(alertType) && !TYPE_ARRIVAL.equals(alertType)) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "提醒类型无效");
    }
    UserProductAlert existing = alertMapper.selectByUserProductAndType(userId, productId, alertType);
    if (existing != null) {
      existing.setNotified(0);
      existing.setBaselinePrice(product.getMinPrice());
      if (TYPE_PRICE_DROP.equals(alertType)) {
        existing.setTargetPrice(targetPrice != null ? targetPrice : product.getMinPrice());
      }
      alertMapper.updateById(existing);
      return;
    }
    UserProductAlert row = new UserProductAlert();
    row.setUserId(userId);
    row.setProductId(productId);
    row.setAlertType(alertType);
    row.setBaselinePrice(product.getMinPrice());
    row.setTargetPrice(TYPE_PRICE_DROP.equals(alertType)
        ? (targetPrice != null ? targetPrice : product.getMinPrice())
        : null);
    row.setNotified(0);
    alertMapper.insert(row);
  }

  @Override
  @Transactional
  public void unsubscribe(Long userId, Long productId, String alertType) {
    alertMapper.deleteByUserProductAndType(userId, productId, alertType);
  }

  @Override
  @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
  public void scanPendingAlerts() {
    List<UserProductAlert> pending = alertMapper.selectPending();
    for (UserProductAlert alert : pending) {
      try {
        if (TYPE_PRICE_DROP.equals(alert.getAlertType())) {
          tryPriceDrop(alert);
        } else if (TYPE_ARRIVAL.equals(alert.getAlertType())) {
          tryArrival(alert);
        }
      } catch (Exception ignored) {
        // 单条失败不影响其他订阅
      }
    }
  }

  private void tryPriceDrop(UserProductAlert alert) {
    Product p = productMapper.selectById(alert.getProductId());
    if (p == null) {
      return;
    }
    BigDecimal current = p.getMinPrice() != null ? p.getMinPrice() : BigDecimal.ZERO;
    BigDecimal target = alert.getTargetPrice() != null ? alert.getTargetPrice() : alert.getBaselinePrice();
    if (target == null) {
      return;
    }
    if (current.compareTo(target) < 0) {
      notifyUser(alert.getUserId(), "降价提醒",
          "您关注的「" + p.getName() + "」已降至 ¥" + current + "，快去看看吧");
      alert.setNotified(1);
      alertMapper.updateById(alert);
    }
  }

  private void tryArrival(UserProductAlert alert) {
    List<Sku> skus = skuMapper.selectByProductId(alert.getProductId());
    boolean inStock = false;
    for (Sku sku : skus) {
      ApiResponse<RemoteSkuStock> res = inventoryStockClient.stock(sku.getId());
      if (res != null && res.data() != null && res.data().getAvailable() != null
          && res.data().getAvailable() > 0) {
        inStock = true;
        break;
      }
    }
    if (!inStock) {
      return;
    }
    Product p = productMapper.selectById(alert.getProductId());
    notifyUser(alert.getUserId(), "到货提醒",
        "您预约的「" + (p != null ? p.getName() : "商品") + "」已有库存，可以下单了");
    alert.setNotified(1);
    alertMapper.updateById(alert);
  }

  private void notifyUser(Long userId, String title, String content) {
    Map<String, Object> body = new HashMap<>();
    body.put("userId", userId);
    body.put("title", title);
    body.put("content", content);
    notificationClient.createNotification(body);
  }

  private ProductAlertDto toDto(UserProductAlert a) {
    Product p = productMapper.selectById(a.getProductId());
    return new ProductAlertDto(
        a.getId(), a.getProductId(), p != null ? p.getName() : null,
        a.getAlertType(), a.getBaselinePrice(), a.getTargetPrice(), a.getNotified());
  }
}
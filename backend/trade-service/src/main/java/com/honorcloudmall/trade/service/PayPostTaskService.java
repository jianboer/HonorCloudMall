package com.honorcloudmall.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.PointsClient;
import com.honorcloudmall.trade.client.ProductInternalClient;
import com.honorcloudmall.trade.client.PromotionClient;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.domain.PayPostTask;
import com.honorcloudmall.trade.mapper.OrderMapper;
import com.honorcloudmall.trade.mapper.PayPostTaskMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

public interface PayPostTaskService {
  String TYPE_SALES_BUMP = "SALES_BUMP";
  String TYPE_POINTS_EARN = "POINTS_EARN";
  String TYPE_COUPON_MARK = "COUPON_MARK";
  String TYPE_INVOICE_PENDING = "INVOICE_PENDING";
  String STATUS_PENDING = "PENDING";
  String STATUS_DONE = "DONE";
  String STATUS_DEAD = "DEAD";
  public void enqueueSalesBump(Long orderId, Long skuId, int quantity, String error);
  public void enqueuePointsEarn(Long orderId, Long userId, int delta, String refNo, String error);
  public void enqueueCouponMark(Long orderId, Long userId, String couponCode, String error);
  public void enqueueInvoicePending(Long orderId, String error);
  public void processPendingBatch();
  public List<PayPostTask> listForAdmin();
  public long countByStatus(String status);
  public int retryAllDead();
  public void manualRetry(Long id);
}

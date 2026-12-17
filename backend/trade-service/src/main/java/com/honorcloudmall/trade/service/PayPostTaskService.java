package com.honorcloudmall.trade.service;

import com.honorcloudmall.trade.domain.PayPostTask;
import java.util.List;

public interface PayPostTaskService {
  String TYPE_SALES_BUMP = "SALES_BUMP";
  String TYPE_POINTS_EARN = "POINTS_EARN";
  String TYPE_COUPON_MARK = "COUPON_MARK";
  String TYPE_INVOICE_PENDING = "INVOICE_PENDING";
  String STATUS_PENDING = "PENDING";
  String STATUS_DONE = "DONE";
  String STATUS_DEAD = "DEAD";

  void enqueueSalesBump(Long orderId, Long skuId, int quantity, String error);

  void enqueuePointsEarn(Long orderId, Long userId, int delta, String refNo, String error);

  void enqueueCouponMark(Long orderId, Long userId, String couponCode, String error);

  void enqueueInvoicePending(Long orderId, String error);

  void processPendingBatch();

  List<PayPostTask> listForAdmin();

  long countByStatus(String status);

  int retryAllDead();

  void manualRetry(Long id);
}
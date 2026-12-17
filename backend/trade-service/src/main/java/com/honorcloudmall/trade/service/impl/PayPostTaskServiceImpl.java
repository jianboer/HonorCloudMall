package com.honorcloudmall.trade.service.impl;

import com.honorcloudmall.trade.service.*;

import com.honorcloudmall.trade.service.PayPostTaskService;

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

@Service
public class PayPostTaskServiceImpl implements PayPostTaskService {
  public static final String TYPE_SALES_BUMP = "SALES_BUMP";
  public static final String TYPE_POINTS_EARN = "POINTS_EARN";
  public static final String TYPE_COUPON_MARK = "COUPON_MARK";
  public static final String TYPE_INVOICE_PENDING = "INVOICE_PENDING";
  public static final String STATUS_PENDING = "PENDING";
  public static final String STATUS_DONE = "DONE";
  public static final String STATUS_DEAD = "DEAD";
  private static final int MAX_RETRY = 5;

  private final PayPostTaskMapper payPostTaskMapper;
  private final ProductInternalClient productInternalClient;
  private final PointsClient pointsClient;
  private final PromotionClient promotionClient;
  private final InvoiceService invoiceService;
  private final OrderMapper orderMapper;

  public PayPostTaskServiceImpl(
      PayPostTaskMapper payPostTaskMapper,
      ProductInternalClient productInternalClient,
      PointsClient pointsClient,
      PromotionClient promotionClient,
      InvoiceService invoiceService,
      OrderMapper orderMapper) {
    this.payPostTaskMapper = payPostTaskMapper;
    this.productInternalClient = productInternalClient;
    this.pointsClient = pointsClient;
    this.promotionClient = promotionClient;
    this.invoiceService = invoiceService;
    this.orderMapper = orderMapper;
  }

  public void enqueueSalesBump(Long orderId, Long skuId, int quantity, String error) {
    PayPostTask task = baseTask(orderId, TYPE_SALES_BUMP, error);
    task.setSkuId(skuId);
    task.setQuantity(quantity);
    payPostTaskMapper.insert(task);
  }

  public void enqueuePointsEarn(Long orderId, Long userId, int delta, String refNo, String error) {
    PayPostTask task = baseTask(orderId, TYPE_POINTS_EARN, error);
    task.setUserId(userId);
    task.setPointsDelta(delta);
    task.setRefNo(refNo);
    payPostTaskMapper.insert(task);
  }

  public void enqueueCouponMark(Long orderId, Long userId, String couponCode, String error) {
    PayPostTask task = baseTask(orderId, TYPE_COUPON_MARK, error);
    task.setUserId(userId);
    task.setRefNo(couponCode);
    payPostTaskMapper.insert(task);
  }

  public void enqueueInvoicePending(Long orderId, String error) {
    payPostTaskMapper.insert(baseTask(orderId, TYPE_INVOICE_PENDING, error));
  }

  public void processPendingBatch() {
    List<PayPostTask> pending = payPostTaskMapper.selectList(new LambdaQueryWrapper<PayPostTask>()
        .eq(PayPostTask::getStatus, STATUS_PENDING)
        .lt(PayPostTask::getRetryCount, MAX_RETRY)
        .orderByAsc(PayPostTask::getId)
        .last("LIMIT 30"));
    for (PayPostTask task : pending) {
      processOne(task);
    }
  }

  public List<PayPostTask> listForAdmin() {
    return payPostTaskMapper.selectList(new LambdaQueryWrapper<PayPostTask>()
        .in(PayPostTask::getStatus, STATUS_PENDING, STATUS_DEAD)
        .orderByDesc(PayPostTask::getId)
        .last("LIMIT 100"));
  }

  public long countByStatus(String status) {
    Long c = payPostTaskMapper.selectCount(new LambdaQueryWrapper<PayPostTask>()
        .eq(PayPostTask::getStatus, status));
    return c == null ? 0 : c;
  }

  public int retryAllDead() {
    List<PayPostTask> dead = payPostTaskMapper.selectList(new LambdaQueryWrapper<PayPostTask>()
        .eq(PayPostTask::getStatus, STATUS_DEAD)
        .orderByAsc(PayPostTask::getId)
        .last("LIMIT 200"));
    for (PayPostTask task : dead) {
      task.setStatus(STATUS_PENDING);
      task.setRetryCount(0);
      task.setLastError(null);
      payPostTaskMapper.updateById(task);
    }
    return dead.size();
  }

  public void manualRetry(Long id) {
    PayPostTask task = payPostTaskMapper.selectById(id);
    if (task == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "任务不存在");
    }
    task.setStatus(STATUS_PENDING);
    task.setLastError(null);
    payPostTaskMapper.updateById(task);
    processOne(task);
  }

  private void processOne(PayPostTask task) {
    try {
      if (TYPE_SALES_BUMP.equals(task.getTaskType())) {
        ApiResponse<Void> resp = productInternalClient.bumpSales(task.getSkuId(), task.getQuantity());
        unwrap(resp, "销量更新失败");
      } else if (TYPE_POINTS_EARN.equals(task.getTaskType())) {
        Map<String, Object> body = new HashMap<>();
        body.put("userId", task.getUserId());
        body.put("delta", task.getPointsDelta());
        body.put("reason", "订单支付赠送积分");
        body.put("refNo", task.getRefNo());
        unwrap(pointsClient.earn(body), "积分发放失败");
      } else if (TYPE_COUPON_MARK.equals(task.getTaskType())) {
        Order order = orderMapper.selectById(task.getOrderId());
        if (order == null) {
          throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
        }
        Map<String, Object> used = new HashMap<>();
        used.put("userId", task.getUserId());
        used.put("code", task.getRefNo());
        used.put("orderNo", order.getOrderNo());
        unwrap(promotionClient.markCouponUsed(used), "优惠券核销失败");
      } else if (TYPE_INVOICE_PENDING.equals(task.getTaskType())) {
        Order order = orderMapper.selectById(task.getOrderId());
        if (order == null) {
          throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
        }
        invoiceService.createPendingIfNeeded(order);
      } else {
        throw new BusinessException(ErrorCodes.INTERNAL, "未知任务类型");
      }
      task.setStatus(STATUS_DONE);
      task.setLastError(null);
      payPostTaskMapper.updateById(task);
    } catch (Exception ex) {
      int retry = task.getRetryCount() == null ? 0 : task.getRetryCount();
      retry++;
      task.setRetryCount(retry);
      task.setLastError(ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName());
      if (retry >= MAX_RETRY) {
        task.setStatus(STATUS_DEAD);
      }
      payPostTaskMapper.updateById(task);
    }
  }

  private static PayPostTask baseTask(Long orderId, String type, String error) {
    PayPostTask task = new PayPostTask();
    task.setOrderId(orderId);
    task.setTaskType(type);
    task.setStatus(STATUS_PENDING);
    task.setRetryCount(0);
    task.setLastError(truncate(error));
    return task;
  }

  private static String truncate(String msg) {
    if (msg == null) {
      return null;
    }
    return msg.length() > 500 ? msg.substring(0, 500) : msg;
  }

  private static void unwrap(ApiResponse<?> response, String fallback) {
    if (response == null) {
      throw new BusinessException(ErrorCodes.INTERNAL, fallback);
    }
    if (response.code() != 0) {
      throw new BusinessException(response.code(), response.message());
    }
  }
}
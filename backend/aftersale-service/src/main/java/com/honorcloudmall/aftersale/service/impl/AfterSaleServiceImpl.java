package com.honorcloudmall.aftersale.service.impl;

import com.honorcloudmall.aftersale.service.*;

import com.honorcloudmall.aftersale.service.AfterSaleService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.aftersale.domain.AfterSaleRequest;
import com.honorcloudmall.aftersale.domain.AfterSaleStatusLog;
import com.honorcloudmall.aftersale.dto.AfterSaleTimelineItem;
import com.honorcloudmall.aftersale.dto.CreateAfterSaleRequest;
import com.honorcloudmall.aftersale.client.IdentityNotificationClient;
import com.honorcloudmall.aftersale.client.TradeOrderClient;
import com.honorcloudmall.aftersale.client.TradeRefundClient;
import com.honorcloudmall.aftersale.mapper.AfterSaleRequestMapper;
import com.honorcloudmall.aftersale.mapper.AfterSaleStatusLogMapper;
import com.honorcloudmall.common.redis.IdempotentService;
import java.time.Duration;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AfterSaleServiceImpl implements AfterSaleService {
  private final AfterSaleRequestMapper mapper;
  private final TradeRefundClient tradeRefundClient;
  private final TradeOrderClient tradeOrderClient;
  private final IdentityNotificationClient identityNotificationClient;
  private final AfterSaleStatusLogMapper statusLogMapper;
  private final IdempotentService idempotentService;

  public AfterSaleServiceImpl(
      AfterSaleRequestMapper mapper,
      TradeRefundClient tradeRefundClient,
      TradeOrderClient tradeOrderClient,
      IdentityNotificationClient identityNotificationClient,
      AfterSaleStatusLogMapper statusLogMapper,
      IdempotentService idempotentService) {
    this.mapper = mapper;
    this.tradeRefundClient = tradeRefundClient;
    this.tradeOrderClient = tradeOrderClient;
    this.identityNotificationClient = identityNotificationClient;
    this.statusLogMapper = statusLogMapper;
    this.idempotentService = idempotentService;
  }

  public Long create(Long userId, CreateAfterSaleRequest request, String idempotentKey) {
    requireIdempotentKey(idempotentKey);
    if (!idempotentService.accept("aftersale:create:" + userId, idempotentKey, Duration.ofHours(24))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "售后申请重复");
    }
    Long pending = mapper.selectCount(new LambdaQueryWrapper<AfterSaleRequest>()
        .eq(AfterSaleRequest::getOrderNo, request.orderNo())
        .eq(AfterSaleRequest::getUserId, userId)
        .in(AfterSaleRequest::getStatus, "PENDING", "APPROVED"));
    if (pending != null && pending > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "该订单已有进行中的售后单");
    }
    Map<String, Object> check = new HashMap<>();
    check.put("userId", userId);
    check.put("orderNo", request.orderNo());
    ApiResponse<TradeOrderClient.Eligibility> elig = tradeOrderClient.eligibility(check);
    if (elig == null || elig.code() != 0 || elig.data() == null || !elig.data().eligible()) {
      String msg = elig != null && elig.data() != null ? elig.data().message() : "订单不可售后";
      throw new BusinessException(ErrorCodes.BAD_REQUEST, msg);
    }
    AfterSaleRequest entity = new AfterSaleRequest();
    entity.setOrderNo(request.orderNo());
    entity.setUserId(userId);
    entity.setReason(request.reason());
    String type = request.refundType() != null && !request.refundType().isBlank()
        ? request.refundType().toUpperCase() : "FULL";
    entity.setRefundType(type);
    if ("PARTIAL".equals(type)) {
      if (request.refundAmount() == null || request.refundAmount().signum() <= 0) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "部分退款须填写退款金额");
      }
      entity.setRefundAmount(request.refundAmount());
    }
    entity.setStatus("PENDING");
    mapper.insert(entity);
    appendLog(entity.getId(), "PENDING", "买家提交售后申请");
    return entity.getId();
  }

  public List<AfterSaleTimelineItem> timeline(Long userId, Long requestId) {
    AfterSaleRequest entity = mapper.selectById(requestId);
    if (entity == null || !entity.getUserId().equals(userId)) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "售后单不存在");
    }
    return statusLogMapper.selectList(new LambdaQueryWrapper<AfterSaleStatusLog>()
            .eq(AfterSaleStatusLog::getRequestId, requestId)
            .orderByAsc(AfterSaleStatusLog::getId))
        .stream()
        .map(l -> new AfterSaleTimelineItem(l.getStatus(), l.getNote(), l.getCreatedAt()))
        .toList();
  }

  public List<AfterSaleRequest> listByUser(Long userId) {
    return mapper.selectList(new LambdaQueryWrapper<AfterSaleRequest>()
        .eq(AfterSaleRequest::getUserId, userId)
        .orderByDesc(AfterSaleRequest::getId));
  }

  public void approve(Long id, boolean pass) {
    AfterSaleRequest entity = mapper.selectById(id);
    if (entity == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "售后单不存在");
    }
    entity.setStatus(pass ? "APPROVED" : "REJECTED");
    mapper.updateById(entity);
    appendLog(entity.getId(), entity.getStatus(), pass ? "平台审核通过" : "平台审核拒绝");
    String title = pass ? "售后审核通过" : "售后审核未通过";
    String content = pass
        ? "订单 " + entity.getOrderNo() + " 的售后申请已通过，等待退款处理"
        : "订单 " + entity.getOrderNo() + " 的售后申请未通过，如有疑问请联系客服";
    notifyUser(entity.getUserId(), title, content);
  }

  public PageResult<AfterSaleRequest> adminList(String status, int page, int size) {
    LambdaQueryWrapper<AfterSaleRequest> qw = new LambdaQueryWrapper<AfterSaleRequest>().orderByDesc(AfterSaleRequest::getId);
    if (status != null && !status.isBlank()) {
      qw.eq(AfterSaleRequest::getStatus, status);
    }
    Page<AfterSaleRequest> p = mapper.selectPage(new Page<>(page, size), qw);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  @Transactional
  public void executeRefund(Long id, java.math.BigDecimal amount) {
    AfterSaleRequest entity = mapper.selectById(id);
    if (entity == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "售后单不存在");
    }
    if (!"APPROVED".equals(entity.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "仅已通过审核的售后可退款");
    }
    if (amount != null) {
      entity.setRefundAmount(amount);
    }
    Map<String, Object> body = new HashMap<>();
    body.put("orderNo", entity.getOrderNo());
    body.put("refundAmount", entity.getRefundAmount());
    body.put("refundType", entity.getRefundType());
    ApiResponse<Void> resp = tradeRefundClient.refund(body);
    if (resp == null || resp.code() != 0) {
      throw new BusinessException(ErrorCodes.INTERNAL, resp != null ? resp.message() : "交易退款失败");
    }
    entity.setStatus("REFUNDED");
    mapper.updateById(entity);
    appendLog(entity.getId(), "REFUNDED", "退款已执行");
    notifyUser(entity.getUserId(), "退款完成", "订单 " + entity.getOrderNo() + " 售后退款已处理完成");
  }

  private void appendLog(Long requestId, String status, String note) {
    AfterSaleStatusLog log = new AfterSaleStatusLog();
    log.setRequestId(requestId);
    log.setStatus(status);
    log.setNote(note);
    statusLogMapper.insert(log);
  }

  private static void requireIdempotentKey(String key) {
    if (key == null || key.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "售后申请须携带 X-Idempotent-Key");
    }
  }

  private void notifyUser(Long userId, String title, String content) {
    if (userId == null) {
      return;
    }
    Map<String, Object> body = new HashMap<>();
    body.put("userId", userId);
    body.put("title", title);
    body.put("content", content);
    try {
      identityNotificationClient.createNotification(body);
    } catch (RuntimeException ignored) {
      // 通知失败不阻塞主流程
    }
  }
}
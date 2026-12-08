package com.honorcloudmall.aftersale.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.aftersale.domain.AfterSaleRequest;
import com.honorcloudmall.aftersale.dto.CreateAfterSaleRequest;
import com.honorcloudmall.aftersale.client.TradeRefundClient;
import com.honorcloudmall.aftersale.mapper.AfterSaleRequestMapper;
import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AfterSaleService {
  private final AfterSaleRequestMapper mapper;
  private final TradeRefundClient tradeRefundClient;

  public AfterSaleService(AfterSaleRequestMapper mapper, TradeRefundClient tradeRefundClient) {
    this.mapper = mapper;
    this.tradeRefundClient = tradeRefundClient;
  }

  public Long create(Long userId, CreateAfterSaleRequest request) {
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
    return entity.getId();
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
  }

  public List<AfterSaleRequest> adminList(String status) {
    LambdaQueryWrapper<AfterSaleRequest> qw = new LambdaQueryWrapper<AfterSaleRequest>().orderByDesc(AfterSaleRequest::getId);
    if (status != null && !status.isBlank()) {
      qw.eq(AfterSaleRequest::getStatus, status);
    }
    return mapper.selectList(qw);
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
  }
}
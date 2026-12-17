package com.honorcloudmall.trade.service.impl;

import com.honorcloudmall.trade.service.*;

import com.honorcloudmall.trade.service.InvoiceService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.trade.domain.InvoiceRecord;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.common.core.constants.OrderStatus;
import com.honorcloudmall.trade.dto.InvoiceApplyRequest;
import com.honorcloudmall.trade.mapper.InvoiceRecordMapper;
import com.honorcloudmall.trade.mapper.OrderMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoiceServiceImpl implements InvoiceService {
  private final InvoiceRecordMapper invoiceMapper;
  private final OrderMapper orderMapper;

  public InvoiceServiceImpl(InvoiceRecordMapper invoiceMapper, OrderMapper orderMapper) {
    this.invoiceMapper = invoiceMapper;
    this.orderMapper = orderMapper;
  }

  public void createPendingIfNeeded(Order order) {
    if (order.getInvoiceTitle() == null || order.getInvoiceTitle().isBlank()) {
      return;
    }
    Long exists = invoiceMapper.selectCount(new LambdaQueryWrapper<InvoiceRecord>()
        .eq(InvoiceRecord::getOrderId, order.getId()));
    if (exists != null && exists > 0) {
      return;
    }
    InvoiceRecord row = new InvoiceRecord();
    row.setOrderId(order.getId());
    row.setOrderNo(order.getOrderNo());
    row.setUserId(order.getUserId());
    row.setTitle(order.getInvoiceTitle());
    row.setTaxNo(order.getInvoiceTaxNo());
    row.setAmount(order.getPayAmount());
    row.setInvoiceType("ELECTRONIC");
    row.setStatus("PENDING");
    row.setCreatedAt(LocalDateTime.now());
    invoiceMapper.insert(row);
  }

  public List<InvoiceRecord> listForUser(Long userId) {
    return invoiceMapper.selectList(new LambdaQueryWrapper<InvoiceRecord>()
        .eq(InvoiceRecord::getUserId, userId).orderByDesc(InvoiceRecord::getId));
  }

  public List<InvoiceRecord> listAll(String status) {
    LambdaQueryWrapper<InvoiceRecord> q = new LambdaQueryWrapper<InvoiceRecord>().orderByDesc(InvoiceRecord::getId);
    if (status != null && !status.isBlank()) {
      q.eq(InvoiceRecord::getStatus, status);
    }
    return invoiceMapper.selectList(q);
  }

  @Transactional
  public InvoiceRecord apply(Long userId, InvoiceApplyRequest request) {
    Order order = orderMapper.selectById(request.orderId());
    if (order == null || !userId.equals(order.getUserId())) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    if (!List.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.COMPLETED).contains(order.getStatus())) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "仅已支付订单可申请开票");
    }
    Long exists = invoiceMapper.selectCount(new LambdaQueryWrapper<InvoiceRecord>()
        .eq(InvoiceRecord::getOrderId, order.getId()));
    if (exists != null && exists > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "该订单已存在发票申请");
    }
    InvoiceRecord row = new InvoiceRecord();
    row.setOrderId(order.getId());
    row.setOrderNo(order.getOrderNo());
    row.setUserId(userId);
    row.setTitle(request.title());
    row.setTaxNo(request.taxNo());
    row.setAmount(order.getPayAmount());
    row.setInvoiceType("ELECTRONIC");
    row.setStatus("PENDING");
    row.setCreatedAt(LocalDateTime.now());
    invoiceMapper.insert(row);
    return row;
  }

  @Transactional
  public InvoiceRecord issue(Long invoiceId) {
    InvoiceRecord row = invoiceMapper.selectById(invoiceId);
    if (row == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "发票记录不存在");
    }
    if ("ISSUED".equals(row.getStatus())) {
      return row;
    }
    row.setStatus("ISSUED");
    row.setIssuedAt(LocalDateTime.now());
    invoiceMapper.updateById(row);
    return row;
  }
}
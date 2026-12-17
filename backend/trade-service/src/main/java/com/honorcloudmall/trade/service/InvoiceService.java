package com.honorcloudmall.trade.service;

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

public interface InvoiceService {
  public void createPendingIfNeeded(Order order);
  public List<InvoiceRecord> listForUser(Long userId);
  public List<InvoiceRecord> listAll(String status);
  public InvoiceRecord apply(Long userId, InvoiceApplyRequest request);
  public InvoiceRecord issue(Long invoiceId);
}

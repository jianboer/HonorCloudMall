package com.honorcloudmall.trade.service;

import com.honorcloudmall.trade.domain.InvoiceRecord;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.dto.InvoiceApplyRequest;
import java.util.List;

public interface InvoiceService {

  void createPendingIfNeeded(Order order);

  List<InvoiceRecord> listForUser(Long userId);

  List<InvoiceRecord> listAll(String status);

  InvoiceRecord apply(Long userId, InvoiceApplyRequest request);

  InvoiceRecord issue(Long invoiceId);
}
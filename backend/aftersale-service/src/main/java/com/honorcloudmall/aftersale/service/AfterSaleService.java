package com.honorcloudmall.aftersale.service;

import com.honorcloudmall.aftersale.domain.AfterSaleRequest;
import com.honorcloudmall.aftersale.dto.AfterSaleTimelineItem;
import com.honorcloudmall.aftersale.dto.CreateAfterSaleRequest;
import com.honorcloudmall.common.core.result.PageResult;
import java.math.BigDecimal;
import java.util.List;

public interface AfterSaleService {

  Long create(Long userId, CreateAfterSaleRequest request, String idempotentKey);

  List<AfterSaleTimelineItem> timeline(Long userId, Long requestId);

  List<AfterSaleRequest> listByUser(Long userId);

  void approve(Long id, boolean pass);

  PageResult<AfterSaleRequest> adminList(String status, int page, int size);

  void executeRefund(Long id, BigDecimal amount);
}
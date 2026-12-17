package com.honorcloudmall.aftersale.service;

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

public interface AfterSaleService {
  public Long create(Long userId, CreateAfterSaleRequest request, String idempotentKey);
  public List<AfterSaleTimelineItem> timeline(Long userId, Long requestId);
  public List<AfterSaleRequest> listByUser(Long userId);
  public void approve(Long id, boolean pass);
  public PageResult<AfterSaleRequest> adminList(String status, int page, int size);
  public void executeRefund(Long id, java.math.BigDecimal amount);
}

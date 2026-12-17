package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.redis.IdempotentService;
import java.time.Duration;
import com.honorcloudmall.promotion.client.PointsInternalClient;
import com.honorcloudmall.promotion.domain.PointsRedeemItem;
import com.honorcloudmall.promotion.mapper.PointsRedeemItemMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface PointsMallService {
  public List<PointsRedeemItem> listActive();
  public void redeem(Long userId, Long itemId, String idempotentKey);
}

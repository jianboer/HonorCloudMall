package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.redis.RedisLockService;
import com.honorcloudmall.promotion.domain.SeckillActivity;
import com.honorcloudmall.promotion.dto.SeckillOrderContext;
import com.honorcloudmall.promotion.dto.SeckillSaveRequest;
import com.honorcloudmall.promotion.mapper.SeckillActivityMapper;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

public interface SeckillService {
  public List<SeckillActivity> ongoing();
  public Long save(SeckillSaveRequest request);
  public SeckillActivity claimSlot(Long userId, Long activityId);
  public SeckillOrderContext consumeClaim(Long userId, Long activityId);
}

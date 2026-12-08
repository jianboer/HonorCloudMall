package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.redis.RedisLockService;
import com.honorcloudmall.promotion.domain.SeckillActivity;
import com.honorcloudmall.promotion.dto.SeckillSaveRequest;
import com.honorcloudmall.promotion.mapper.SeckillActivityMapper;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SeckillService {
  private static final String STOCK_KEY = "seckill:stock:";
  private static final String LOCK_KEY = "seckill:lock:";

  private final SeckillActivityMapper seckillMapper;
  private final RedisLockService redisLockService;

  public SeckillService(SeckillActivityMapper seckillMapper, RedisLockService redisLockService) {
    this.seckillMapper = seckillMapper;
    this.redisLockService = redisLockService;
  }

  public List<SeckillActivity> ongoing() {
    LocalDateTime now = LocalDateTime.now();
    return seckillMapper.selectList(new LambdaQueryWrapper<SeckillActivity>()
        .eq(SeckillActivity::getStatus, 1)
        .le(SeckillActivity::getStartTime, now)
        .ge(SeckillActivity::getEndTime, now)
        .orderByAsc(SeckillActivity::getStartTime));
  }

  public Long save(SeckillSaveRequest request) {
    SeckillActivity activity = new SeckillActivity();
    activity.setSkuId(request.skuId());
    activity.setTitle(request.title());
    activity.setSeckillPrice(request.seckillPrice());
    activity.setStockLimit(request.stockLimit());
    activity.setSoldCount(0);
    activity.setStartTime(request.startTime());
    activity.setEndTime(request.endTime());
    activity.setStatus(1);
    seckillMapper.insert(activity);
    redisLockService.initStock(STOCK_KEY + activity.getId(), request.stockLimit());
    return activity.getId();
  }

  public SeckillActivity claimSlot(Long activityId) {
    String lockToken = redisLockService.tryLock(LOCK_KEY + activityId, Duration.ofSeconds(5));
    if (lockToken == null) {
      throw new BusinessException(ErrorCodes.CONFLICT, "秒杀拥挤，请稍后重试");
    }
    try {
      SeckillActivity activity = seckillMapper.selectById(activityId);
      if (activity == null || activity.getStatus() == 0) {
        throw new BusinessException(ErrorCodes.NOT_FOUND, "秒杀活动不存在");
      }
      LocalDateTime now = LocalDateTime.now();
      if (now.isBefore(activity.getStartTime()) || now.isAfter(activity.getEndTime())) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "不在秒杀时间内");
      }
      Long remain = redisLockService.decrementStock(STOCK_KEY + activityId);
      if (remain == null || remain < 0) {
        redisLockService.initStock(STOCK_KEY + activityId, 0);
        throw new BusinessException(ErrorCodes.CONFLICT, "秒杀库存已售罄");
      }
      activity.setSoldCount(activity.getSoldCount() + 1);
      seckillMapper.updateById(activity);
      return activity;
    } finally {
      redisLockService.unlock(LOCK_KEY + activityId, lockToken);
    }
  }
}
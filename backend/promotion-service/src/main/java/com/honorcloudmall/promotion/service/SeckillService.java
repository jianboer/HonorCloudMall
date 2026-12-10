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

@Service
public class SeckillService {
  private static final String STOCK_KEY = "seckill:stock:";
  private static final String LOCK_KEY = "seckill:lock:";
  private static final String CLAIMED_KEY = "seckill:claimed:";

  private final SeckillActivityMapper seckillMapper;
  private final RedisLockService redisLockService;
  private final StringRedisTemplate redis;

  public SeckillService(
      SeckillActivityMapper seckillMapper,
      RedisLockService redisLockService,
      StringRedisTemplate redis) {
    this.seckillMapper = seckillMapper;
    this.redisLockService = redisLockService;
    this.redis = redis;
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

  public SeckillActivity claimSlot(Long userId, Long activityId) {
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "请先登录再抢购");
    }
    String claimKey = claimedKey(activityId, userId);
    if (Boolean.TRUE.equals(redis.hasKey(claimKey))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "您已抢到名额，请立即生成秒杀订单");
    }
    String lockToken = redisLockService.tryLock(LOCK_KEY + activityId, Duration.ofSeconds(5));
    if (lockToken == null) {
      throw new BusinessException(ErrorCodes.CONFLICT, "秒杀拥挤，请稍后重试");
    }
    try {
      SeckillActivity activity = requireOngoing(activityId);
      Long remain = redisLockService.decrementStock(STOCK_KEY + activityId);
      if (remain == null || remain < 0) {
        redisLockService.initStock(STOCK_KEY + activityId, 0);
        throw new BusinessException(ErrorCodes.CONFLICT, "秒杀库存已售罄");
      }
      activity.setSoldCount(activity.getSoldCount() + 1);
      seckillMapper.updateById(activity);
      Duration ttl = Duration.between(LocalDateTime.now(), activity.getEndTime());
      if (ttl.isNegative() || ttl.isZero()) {
        ttl = Duration.ofMinutes(30);
      }
      redis.opsForValue().set(claimKey, "1", ttl);
      return activity;
    } finally {
      redisLockService.unlock(LOCK_KEY + activityId, lockToken);
    }
  }

  public SeckillOrderContext previewClaim(Long userId, Long activityId) {
    if (userId == null || activityId == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "参数无效");
    }
    String claimKey = claimedKey(activityId, userId);
    if (!Boolean.TRUE.equals(redis.hasKey(claimKey))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "无秒杀抢购资格，请先抢购");
    }
    SeckillActivity activity = requireOngoing(activityId);
    return new SeckillOrderContext(
        activity.getId(), activity.getSkuId(), activity.getTitle(), activity.getSeckillPrice());
  }

  public void rollbackConsume(Long userId, Long activityId) {
    if (userId == null || activityId == null) {
      return;
    }
    SeckillActivity activity = seckillMapper.selectById(activityId);
    if (activity == null) {
      return;
    }
    int sold = activity.getSoldCount() != null ? activity.getSoldCount() : 0;
    if (sold > 0) {
      activity.setSoldCount(sold - 1);
      seckillMapper.updateById(activity);
    }
    redis.opsForValue().increment(STOCK_KEY + activityId);
    Duration ttl = Duration.ofMinutes(30);
    if (activity.getEndTime() != null) {
      ttl = Duration.between(LocalDateTime.now(), activity.getEndTime());
      if (ttl.isNegative() || ttl.isZero()) {
        ttl = Duration.ofMinutes(30);
      }
    }
    redis.opsForValue().set(claimedKey(activityId, userId), "1", ttl);
  }

  public SeckillOrderContext consumeClaim(Long userId, Long activityId) {
    if (userId == null || activityId == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "参数无效");
    }
    String claimKey = claimedKey(activityId, userId);
    if (!Boolean.TRUE.equals(redis.hasKey(claimKey))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "无秒杀抢购资格，请先抢购");
    }
    SeckillActivity activity = requireOngoing(activityId);
    redis.delete(claimKey);
    return new SeckillOrderContext(
        activity.getId(), activity.getSkuId(), activity.getTitle(), activity.getSeckillPrice());
  }

  private SeckillActivity requireOngoing(Long activityId) {
    SeckillActivity activity = seckillMapper.selectById(activityId);
    if (activity == null || activity.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "秒杀活动不存在");
    }
    LocalDateTime now = LocalDateTime.now();
    if (now.isBefore(activity.getStartTime()) || now.isAfter(activity.getEndTime())) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "不在秒杀时间内");
    }
    return activity;
  }

  private static String claimedKey(Long activityId, Long userId) {
    return CLAIMED_KEY + activityId + ":" + userId;
  }
}
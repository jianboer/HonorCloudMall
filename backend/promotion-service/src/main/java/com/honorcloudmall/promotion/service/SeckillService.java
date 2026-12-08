package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.promotion.domain.SeckillActivity;
import com.honorcloudmall.promotion.dto.SeckillSaveRequest;
import com.honorcloudmall.promotion.mapper.SeckillActivityMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SeckillService {
  private final SeckillActivityMapper seckillMapper;

  public SeckillService(SeckillActivityMapper seckillMapper) {
    this.seckillMapper = seckillMapper;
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
    return activity.getId();
  }

  public SeckillActivity claimSlot(Long activityId) {
    SeckillActivity activity = seckillMapper.selectById(activityId);
    if (activity == null || activity.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "秒杀活动不存在");
    }
    LocalDateTime now = LocalDateTime.now();
    if (now.isBefore(activity.getStartTime()) || now.isAfter(activity.getEndTime())) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "不在秒杀时间内");
    }
    if (activity.getSoldCount() >= activity.getStockLimit()) {
      throw new BusinessException(ErrorCodes.CONFLICT, "秒杀库存已售罄");
    }
    activity.setSoldCount(activity.getSoldCount() + 1);
    seckillMapper.updateById(activity);
    return activity;
  }
}
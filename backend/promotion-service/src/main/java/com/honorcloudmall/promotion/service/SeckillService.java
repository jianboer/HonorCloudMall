package com.honorcloudmall.promotion.service;

import com.honorcloudmall.promotion.domain.SeckillActivity;
import com.honorcloudmall.promotion.dto.SeckillOrderContext;
import com.honorcloudmall.promotion.dto.SeckillSaveRequest;
import java.util.List;

public interface SeckillService {

  List<SeckillActivity> ongoing();

  Long save(SeckillSaveRequest request);

  SeckillActivity claimSlot(Long userId, Long activityId);

  SeckillOrderContext previewClaim(Long userId, Long activityId);

  void rollbackConsume(Long userId, Long activityId);

  SeckillOrderContext consumeClaim(Long userId, Long activityId);
}
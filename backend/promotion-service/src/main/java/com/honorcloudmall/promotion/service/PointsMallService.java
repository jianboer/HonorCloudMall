package com.honorcloudmall.promotion.service;

import com.honorcloudmall.promotion.domain.PointsRedeemItem;
import java.util.List;

public interface PointsMallService {

  List<PointsRedeemItem> listActive();

  void redeem(Long userId, Long itemId, String idempotentKey);
}
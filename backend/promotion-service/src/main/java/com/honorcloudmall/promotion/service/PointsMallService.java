package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.promotion.client.PointsInternalClient;
import com.honorcloudmall.promotion.domain.PointsRedeemItem;
import com.honorcloudmall.promotion.mapper.PointsRedeemItemMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PointsMallService {
  private final PointsRedeemItemMapper itemMapper;
  private final CouponService couponService;
  private final PointsInternalClient pointsClient;

  public PointsMallService(
      PointsRedeemItemMapper itemMapper,
      CouponService couponService,
      PointsInternalClient pointsClient) {
    this.itemMapper = itemMapper;
    this.couponService = couponService;
    this.pointsClient = pointsClient;
  }

  public List<PointsRedeemItem> listActive() {
    return itemMapper.selectList(new LambdaQueryWrapper<PointsRedeemItem>()
        .eq(PointsRedeemItem::getStatus, 1)
        .gt(PointsRedeemItem::getStock, 0)
        .orderByAsc(PointsRedeemItem::getPointsCost));
  }

  @Transactional
  public void redeem(Long userId, Long itemId) {
    PointsRedeemItem item = itemMapper.selectById(itemId);
    if (item == null || item.getStatus() == null || item.getStatus() != 1 || item.getStock() <= 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "兑换项不存在或已兑完");
    }
    Map<String, Object> spend = new HashMap<>();
    spend.put("userId", userId);
    spend.put("delta", item.getPointsCost());
    spend.put("reason", "积分商城兑换：" + item.getTitle());
    spend.put("refNo", "points-mall-" + itemId);
    ApiResponse<Void> resp = pointsClient.spend(spend);
    if (resp == null || resp.code() != 0) {
      throw new BusinessException(resp != null ? resp.code() : ErrorCodes.INTERNAL,
          resp != null ? resp.message() : "积分扣减失败");
    }
    couponService.claim(userId, item.getCouponCode());
    item.setStock(item.getStock() - 1);
    itemMapper.updateById(item);
  }
}
package com.honorcloudmall.search.service;

import com.honorcloudmall.search.dto.CheckoutRelatedResponse;
import com.honorcloudmall.search.dto.RecommendForYouResponse;
import java.util.List;

/** 用户画像关联推荐：足迹/订单 → 兴趣标签 → 关联标签 + 订单共现 → 本类/关联召回混排。 */
public interface ProfileRecommendService {

  RecommendForYouResponse recommendForYou(Long userId, int limit);

  CheckoutRelatedResponse recommendForCheckout(List<Long> cartSkuIds, int limit);

  void refreshProfile(Long userId);

  void refreshCooccurrenceQuietly();

  int refreshCooccurrence();
}
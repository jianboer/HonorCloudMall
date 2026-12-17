package com.honorcloudmall.search.service;

import com.honorcloudmall.search.dto.GiftRecommendResponse;
import java.math.BigDecimal;

public interface GiftRecommendService {

  GiftRecommendResponse recommend(String relationType, int limit);

  GiftRecommendResponse recommend(String relationType, int limit, BigDecimal maxBudget);
}

package com.honorcloudmall.search.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.dto.CheckoutRelatedResponse;
import com.honorcloudmall.search.dto.GiftRecommendResponse;
import com.honorcloudmall.search.dto.RecommendForYouResponse;
import com.honorcloudmall.search.service.GiftRecommendService;
import com.honorcloudmall.search.service.ProfileRecommendService;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search/recommend")
public class RecommendController {
  private final ProfileRecommendService profileRecommendService;
  private final GiftRecommendService giftRecommendService;

  public RecommendController(
      ProfileRecommendService profileRecommendService, GiftRecommendService giftRecommendService) {
    this.profileRecommendService = profileRecommendService;
    this.giftRecommendService = giftRecommendService;
  }

  @GetMapping("/for-you")
  public ApiResponse<RecommendForYouResponse> forYou(
      @RequestHeader(value = ServiceConstants.HEADER_USER_ID, required = false) Long userId,
      @RequestParam(defaultValue = "8") int limit) {
    return ApiResponse.ok(profileRecommendService.recommendForYou(userId, limit));
  }

  /** 结算页：基于已选购物车 SKU 的强相关配套，含默认可加购 skuId */
  @GetMapping("/checkout-related")
  public ApiResponse<CheckoutRelatedResponse> checkoutRelated(
      @RequestParam("skuIds") String skuIds,
      @RequestParam(defaultValue = "4") int limit) {
    List<Long> ids = Arrays.stream(skuIds.split(","))
        .map(String::trim)
        .filter(s -> !s.isEmpty())
        .map(Long::valueOf)
        .distinct()
        .toList();
    return ApiResponse.ok(profileRecommendService.recommendForCheckout(ids, limit));
  }

  /** 按身份关系推荐生日礼物 / 组合；可选 maxBudget 过滤送礼预算 */
  @GetMapping("/gifts")
  public ApiResponse<GiftRecommendResponse> gifts(
      @RequestParam String relation,
      @RequestParam(defaultValue = "6") int limit,
      @RequestParam(required = false) java.math.BigDecimal maxBudget) {
    return ApiResponse.ok(giftRecommendService.recommend(relation, limit, maxBudget));
  }

  /** 手动刷新订单共现（演示/运维） */
  @PostMapping("/cooccurrence/refresh")
  public ApiResponse<Integer> refreshCooccurrence() {
    return ApiResponse.ok(profileRecommendService.refreshCooccurrence());
  }
}

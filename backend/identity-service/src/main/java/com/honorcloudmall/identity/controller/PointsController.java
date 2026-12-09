package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import static com.honorcloudmall.common.core.constants.ServiceConstants.HEADER_IDEMPOTENT_KEY;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.identity.domain.MemberPoints;
import com.honorcloudmall.identity.domain.PointsLedger;
import com.honorcloudmall.identity.dto.MemberUpgradeRequest;
import com.honorcloudmall.identity.dto.TierPlanDto;
import com.honorcloudmall.identity.service.PointsService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/points")
public class PointsController {
  private final PointsService pointsService;

  public PointsController(PointsService pointsService) {
    this.pointsService = pointsService;
  }

  @GetMapping
  public ApiResponse<MemberPoints> balance(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(pointsService.balance(userId));
  }

  @GetMapping("/ledger")
  public ApiResponse<List<PointsLedger>> ledger(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(pointsService.ledger(userId));
  }

  @GetMapping("/tier-plans")
  public ApiResponse<List<TierPlanDto>> tierPlans() {
    return ApiResponse.ok(pointsService.tierPlans());
  }

  @PostMapping("/upgrade-tier")
  public ApiResponse<MemberPoints> upgradeTier(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @Valid @RequestBody MemberUpgradeRequest request) {
    return ApiResponse.ok(pointsService.upgradeTier(userId, request.tier(), request.payType(), idempotentKey));
  }

  @PostMapping("/internal/spend")
  public ApiResponse<Void> spend(@RequestBody Map<String, Object> body) {
    Long userId = Long.valueOf(body.get("userId").toString());
    int delta = Integer.parseInt(body.get("delta").toString());
    String reason = String.valueOf(body.get("reason"));
    String refNo = body.get("refNo") != null ? String.valueOf(body.get("refNo")) : null;
    pointsService.spend(userId, delta, reason, refNo);
    return ApiResponse.ok();
  }

  @PostMapping("/internal/earn")
  public ApiResponse<Void> earn(@RequestBody Map<String, Object> body) {
    Long userId = Long.valueOf(body.get("userId").toString());
    int delta = Integer.parseInt(body.get("delta").toString());
    String reason = String.valueOf(body.get("reason"));
    String refNo = body.get("refNo") != null ? String.valueOf(body.get("refNo")) : null;
    pointsService.earn(userId, delta, reason, refNo);
    return ApiResponse.ok();
  }
}
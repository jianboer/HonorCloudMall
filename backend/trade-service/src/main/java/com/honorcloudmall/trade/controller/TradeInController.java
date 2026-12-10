package com.honorcloudmall.trade.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.domain.TradeInQuote;
import com.honorcloudmall.trade.dto.TradeInQuoteRequest;
import com.honorcloudmall.trade.service.TradeInService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade/trade-in")
public class TradeInController {
  private final TradeInService tradeInService;

  public TradeInController(TradeInService tradeInService) {
    this.tradeInService = tradeInService;
  }

  @PostMapping("/quote")
  public ApiResponse<TradeInQuote> quote(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody TradeInQuoteRequest request) {
    return ApiResponse.ok(tradeInService.createQuote(userId, request));
  }

  @GetMapping("/quotes/mine")
  public ApiResponse<List<TradeInQuote>> mine(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(tradeInService.listMine(userId));
  }
}
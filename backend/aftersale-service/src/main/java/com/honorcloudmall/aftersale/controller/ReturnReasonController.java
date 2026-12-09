package com.honorcloudmall.aftersale.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aftersale")
public class ReturnReasonController {

  @GetMapping("/return-reasons")
  public ApiResponse<List<String>> reasons() {
    return ApiResponse.ok(List.of(
        "质量问题",
        "收到商品与描述不符",
        "尺码/规格不合适",
        "拍错/多拍",
        "物流损坏",
        "七天无理由退货",
        "其他"));
  }
}
package com.honorcloudmall.aftersale.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.aftersale.dto.DiagnosisNodeDto;
import com.honorcloudmall.aftersale.dto.DiagnosisResultDto;
import com.honorcloudmall.aftersale.service.FaultDiagnosisService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aftersale/diagnosis")
public class FaultDiagnosisController {
  private final FaultDiagnosisService diagnosisService;

  public FaultDiagnosisController(FaultDiagnosisService diagnosisService) {
    this.diagnosisService = diagnosisService;
  }

  @GetMapping("/start")
  public ApiResponse<DiagnosisNodeDto> start() {
    return ApiResponse.ok(diagnosisService.start());
  }

  @GetMapping("/nodes/{id}")
  public ApiResponse<DiagnosisNodeDto> node(@PathVariable String id) {
    return ApiResponse.ok(diagnosisService.node(id));
  }

  @PostMapping("/conclude")
  public ApiResponse<DiagnosisResultDto> conclude(@RequestBody Map<String, String> body) {
    return ApiResponse.ok(diagnosisService.conclude(body.get("orderNo"), body.get("conclusionCode")));
  }
}
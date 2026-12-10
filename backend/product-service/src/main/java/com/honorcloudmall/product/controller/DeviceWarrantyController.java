package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.dto.DeviceProfileDto;
import com.honorcloudmall.product.service.DeviceWarrantyService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/devices")
public class DeviceWarrantyController {
  private final DeviceWarrantyService deviceWarrantyService;

  public DeviceWarrantyController(DeviceWarrantyService deviceWarrantyService) {
    this.deviceWarrantyService = deviceWarrantyService;
  }

  @GetMapping("/mine")
  public ApiResponse<List<DeviceProfileDto>> mine(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(deviceWarrantyService.listMine(userId));
  }

  @PostMapping("/{id}/bind")
  public ApiResponse<Void> bind(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long id,
      @RequestBody Map<String, String> body) {
    deviceWarrantyService.bindSerial(userId, id, body.get("serialNo"), body.get("imei"));
    return ApiResponse.ok();
  }
}
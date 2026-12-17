package com.honorcloudmall.product.service;

import com.honorcloudmall.product.dto.DeviceProfileDto;
import java.util.List;

public interface DeviceWarrantyService {

  void registerFromCompletedOrder(Long orderId, Long userId, String orderNo);

  List<DeviceProfileDto> listMine(Long userId);

  void bindSerial(Long userId, Long deviceId, String serialNo, String imei);
}
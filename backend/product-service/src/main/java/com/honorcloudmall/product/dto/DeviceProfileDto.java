package com.honorcloudmall.product.dto;

import java.time.LocalDate;

public record DeviceProfileDto(
    Long id,
    String deviceName,
    String orderNo,
    String serialNo,
    String imei,
    LocalDate warrantyStart,
    LocalDate warrantyEnd,
    boolean extended,
    String repairNotes) {}
package com.honorcloudmall.identity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AddressSaveRequest(
    @NotBlank String receiverName,
    @NotBlank
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    String receiverPhone,
    String province,
    String city,
    String district,
    @NotBlank String detail,
    Boolean asDefault
) {}
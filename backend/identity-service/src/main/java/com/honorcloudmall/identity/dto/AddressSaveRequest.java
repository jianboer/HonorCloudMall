package com.honorcloudmall.identity.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressSaveRequest(
    @NotBlank String receiverName,
    @NotBlank String receiverPhone,
    String province,
    String city,
    String district,
    @NotBlank String detail,
    Boolean asDefault
) {}
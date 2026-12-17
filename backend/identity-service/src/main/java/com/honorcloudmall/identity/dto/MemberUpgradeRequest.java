package com.honorcloudmall.identity.dto;

import jakarta.validation.constraints.NotBlank;

public record MemberUpgradeRequest(@NotBlank String tier, @NotBlank String payType) {}
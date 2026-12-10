package com.honorcloudmall.aftersale.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostConsultMessageRequest(@NotBlank @Size(max = 2000) String content) {}
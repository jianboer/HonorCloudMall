package com.honorcloudmall.identity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminUserCreateRequest(
    @NotBlank @Size(min = 3, max = 32) String username,
    @NotBlank @Size(min = 6, max = 32) String password,
    @Size(max = 32) String nickname,
    @NotBlank
    @Pattern(regexp = "BUYER|MERCHANT", message = "角色仅支持 BUYER 或 MERCHANT")
    String role
) {}
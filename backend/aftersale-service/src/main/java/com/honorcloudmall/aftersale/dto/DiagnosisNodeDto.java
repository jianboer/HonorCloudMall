package com.honorcloudmall.aftersale.dto;

import java.util.List;

public record DiagnosisNodeDto(
    String id,
    String question,
    List<DiagnosisOptionDto> options) {}
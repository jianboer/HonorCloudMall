package com.honorcloudmall.trade.dto;

import java.util.List;

public record DuplicateCheckResult(
    boolean hasDuplicates,
    int lookbackDays,
    List<DuplicateHitDto> hits,
    String summary) {}

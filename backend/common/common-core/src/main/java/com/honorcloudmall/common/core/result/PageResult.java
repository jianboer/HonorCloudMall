package com.honorcloudmall.common.core.result;

import java.util.List;

public record PageResult<T>(long total, List<T> records) {}
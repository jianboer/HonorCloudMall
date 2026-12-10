package com.honorcloudmall.trade.service;

import com.honorcloudmall.trade.domain.PlatformSetting;
import com.honorcloudmall.trade.mapper.PlatformSettingMapper;
import org.springframework.stereotype.Service;

@Service
public class PlatformSettingService {
  private final PlatformSettingMapper mapper;

  public PlatformSettingService(PlatformSettingMapper mapper) {
    this.mapper = mapper;
  }

  public String get(String key) {
    PlatformSetting row = mapper.selectById(key);
    return row != null ? row.getSettingValue() : null;
  }

  public int getInt(String key, int defaultValue) {
    String raw = get(key);
    if (raw == null || raw.isBlank()) {
      return defaultValue;
    }
    try {
      int v = Integer.parseInt(raw.trim());
      return v > 0 ? v : defaultValue;
    } catch (NumberFormatException ex) {
      return defaultValue;
    }
  }

  public void set(String key, String value) {
    PlatformSetting row = mapper.selectById(key);
    if (row == null) {
      row = new PlatformSetting();
      row.setSettingKey(key);
      row.setSettingValue(value);
      mapper.insert(row);
    } else {
      row.setSettingValue(value);
      mapper.updateById(row);
    }
  }
}
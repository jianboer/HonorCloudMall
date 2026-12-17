package com.honorcloudmall.trade.service;

public interface PlatformSettingService {

  String get(String key);

  int getInt(String key, int defaultValue);

  void set(String key, String value);
}
package com.honorcloudmall.identity.service;

public interface SmsMockService {

  String MOCK_CODE = "888888";

  String send(String phone);

  void verify(String phone, String code);
}
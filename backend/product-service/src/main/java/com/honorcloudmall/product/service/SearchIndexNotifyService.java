package com.honorcloudmall.product.service;

public interface SearchIndexNotifyService {

  void syncProduct(Long productId);

  void removeProduct(Long productId);
}
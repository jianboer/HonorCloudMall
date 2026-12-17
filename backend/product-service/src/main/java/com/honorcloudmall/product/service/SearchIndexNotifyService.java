package com.honorcloudmall.product.service;

import com.honorcloudmall.product.client.SearchIndexClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

public interface SearchIndexNotifyService {
  public void syncProduct(Long productId);
  public void removeProduct(Long productId);
}

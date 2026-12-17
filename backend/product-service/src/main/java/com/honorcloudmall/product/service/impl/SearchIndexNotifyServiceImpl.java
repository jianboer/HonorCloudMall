package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.product.service.*;

import com.honorcloudmall.product.service.SearchIndexNotifyService;

import com.honorcloudmall.product.client.SearchIndexClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SearchIndexNotifyServiceImpl implements SearchIndexNotifyService {
  private static final Logger log = LoggerFactory.getLogger(SearchIndexNotifyService.class);

  private final SearchIndexClient searchIndexClient;

  public SearchIndexNotifyServiceImpl(SearchIndexClient searchIndexClient) {
    this.searchIndexClient = searchIndexClient;
  }

  @Async
  public void syncProduct(Long productId) {
    if (productId == null) {
      return;
    }
    try {
      searchIndexClient.sync(productId);
    } catch (Exception ex) {
      log.warn("Search index sync failed for product {}: {}", productId, ex.getMessage());
    }
  }

  @Async
  public void removeProduct(Long productId) {
    if (productId == null) {
      return;
    }
    try {
      searchIndexClient.remove(productId);
    } catch (Exception ex) {
      log.warn("Search index remove failed for product {}: {}", productId, ex.getMessage());
    }
  }
}
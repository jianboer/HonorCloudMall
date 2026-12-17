package com.honorcloudmall.inventory.service;

import com.honorcloudmall.inventory.domain.SkuStock;
import java.util.List;

public interface InventoryService {

  SkuStock get(Long skuId);

  void adjust(Long skuId, Integer available);

  List<SkuStock> listLowStock(int threshold, int limit);

  long countLowStock(int threshold);

  List<SkuStock> listLowStockForSkus(List<Long> skuIds, int threshold, int limit);

  void restock(Long skuId, int quantity);

  void deduct(Long skuId, int quantity);
}

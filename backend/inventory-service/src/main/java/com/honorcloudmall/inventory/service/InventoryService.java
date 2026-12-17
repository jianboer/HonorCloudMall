package com.honorcloudmall.inventory.service;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.inventory.domain.SkuStock;
import com.honorcloudmall.inventory.mapper.SkuStockMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface InventoryService {
  public SkuStock get(Long skuId);
  public void adjust(Long skuId, Integer available);
  public List<SkuStock> listLowStock(int threshold, int limit);
  public long countLowStock(int threshold);
  public List<SkuStock> listLowStockForSkus(List<Long> skuIds, int threshold, int limit);
  public void restock(Long skuId, int quantity);
  public void deduct(Long skuId, int quantity);
}

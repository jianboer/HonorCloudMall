package com.honorcloudmall.inventory.service.impl;

import com.honorcloudmall.inventory.service.*;

import com.honorcloudmall.inventory.service.InventoryService;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.inventory.domain.SkuStock;
import com.honorcloudmall.inventory.mapper.SkuStockMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryServiceImpl implements InventoryService {
  private final SkuStockMapper skuStockMapper;

  public InventoryServiceImpl(SkuStockMapper skuStockMapper) {
    this.skuStockMapper = skuStockMapper;
  }

  public SkuStock get(Long skuId) {
    SkuStock stock = skuStockMapper.selectById(skuId);
    if (stock == null) {
      stock = new SkuStock();
      stock.setSkuId(skuId);
      stock.setAvailable(100);
      stock.setLocked(0);
      stock.setVersion(0);
      skuStockMapper.insert(stock);
    }
    if (stock.getVersion() == null) {
      stock.setVersion(0);
      skuStockMapper.updateById(stock);
    }
    return stock;
  }

  public void adjust(Long skuId, Integer available) {
    SkuStock stock = get(skuId);
    stock.setAvailable(available);
    skuStockMapper.updateById(stock);
  }

  public List<SkuStock> listLowStock(int threshold, int limit) {
    int th = Math.max(1, threshold);
    int capped = Math.min(Math.max(limit, 1), 200);
    return skuStockMapper.selectList(new LambdaQueryWrapper<SkuStock>()
        .lt(SkuStock::getAvailable, th)
        .orderByAsc(SkuStock::getAvailable)
        .last("LIMIT " + capped));
  }

  public long countLowStock(int threshold) {
    int th = Math.max(1, threshold);
    Long count = skuStockMapper.selectCount(new LambdaQueryWrapper<SkuStock>().lt(SkuStock::getAvailable, th));
    return count != null ? count : 0L;
  }

  public List<SkuStock> listLowStockForSkus(List<Long> skuIds, int threshold, int limit) {
    if (skuIds == null || skuIds.isEmpty()) {
      return List.of();
    }
    int th = Math.max(1, threshold);
    int capped = Math.min(Math.max(limit, 1), 200);
    return skuStockMapper.selectList(new LambdaQueryWrapper<SkuStock>()
        .in(SkuStock::getSkuId, skuIds)
        .lt(SkuStock::getAvailable, th)
        .orderByAsc(SkuStock::getAvailable)
        .last("LIMIT " + capped));
  }

  @Transactional
  public void restock(Long skuId, int quantity) {
    SkuStock stock = get(skuId);
    stock.setAvailable(stock.getAvailable() + quantity);
    skuStockMapper.updateById(stock);
  }

  @Transactional
  public void deduct(Long skuId, int quantity) {
    for (int attempt = 0; attempt < 3; attempt++) {
      SkuStock stock = get(skuId);
      if (stock.getAvailable() < quantity) {
        throw new BusinessException(ErrorCodes.CONFLICT, "库存不足");
      }
      stock.setAvailable(stock.getAvailable() - quantity);
      int updated = skuStockMapper.updateById(stock);
      if (updated > 0) {
        return;
      }
    }
    throw new BusinessException(ErrorCodes.CONFLICT, "库存扣减冲突，请重试");
  }
}
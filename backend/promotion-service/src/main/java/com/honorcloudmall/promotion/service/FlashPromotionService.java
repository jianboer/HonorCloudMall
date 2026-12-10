package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.promotion.domain.FlashPromotion;
import com.honorcloudmall.promotion.domain.FlashPromotionItem;
import com.honorcloudmall.promotion.dto.FlashItemViewDto;
import com.honorcloudmall.promotion.dto.FlashPromotionSaveRequest;
import com.honorcloudmall.promotion.mapper.FlashPromotionItemMapper;
import com.honorcloudmall.promotion.mapper.FlashPromotionMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FlashPromotionService {
  private final FlashPromotionMapper promotionMapper;
  private final FlashPromotionItemMapper itemMapper;

  public FlashPromotionService(FlashPromotionMapper promotionMapper, FlashPromotionItemMapper itemMapper) {
    this.promotionMapper = promotionMapper;
    this.itemMapper = itemMapper;
  }

  public List<FlashItemViewDto> ongoingItems() {
    LocalDateTime now = LocalDateTime.now();
    List<FlashPromotion> promos = promotionMapper.selectList(new LambdaQueryWrapper<FlashPromotion>()
        .eq(FlashPromotion::getStatus, 1)
        .le(FlashPromotion::getStartTime, now)
        .ge(FlashPromotion::getEndTime, now));
    List<FlashItemViewDto> out = new ArrayList<>();
    for (FlashPromotion promo : promos) {
      List<FlashPromotionItem> items = itemMapper.selectList(new LambdaQueryWrapper<FlashPromotionItem>()
          .eq(FlashPromotionItem::getPromotionId, promo.getId()));
      for (FlashPromotionItem item : items) {
        int sold = item.getSoldCount() != null ? item.getSoldCount() : 0;
        int limit = item.getStockLimit() != null ? item.getStockLimit() : 0;
        int left = Math.max(0, limit - sold);
        if (left <= 0) {
          continue;
        }
        out.add(new FlashItemViewDto(
            item.getId(),
            promo.getId(),
            promo.getTitle(),
            item.getSkuId(),
            item.getProductId(),
            item.getFlashPrice(),
            left,
            promo.getEndTime()));
      }
    }
    return out;
  }

  @Transactional
  public Long save(FlashPromotionSaveRequest request) {
    FlashPromotion promo = new FlashPromotion();
    promo.setTitle(request.title());
    promo.setStartTime(request.startTime());
    promo.setEndTime(request.endTime());
    promo.setStatus(1);
    promotionMapper.insert(promo);
    for (FlashPromotionSaveRequest.Item it : request.items()) {
      FlashPromotionItem row = new FlashPromotionItem();
      row.setPromotionId(promo.getId());
      row.setSkuId(it.skuId());
      row.setProductId(it.productId());
      row.setFlashPrice(it.flashPrice());
      row.setStockLimit(it.stockLimit());
      row.setSoldCount(0);
      itemMapper.insert(row);
    }
    return promo.getId();
  }
}
package com.honorcloudmall.promotion.service;

import com.honorcloudmall.promotion.dto.FlashItemViewDto;
import com.honorcloudmall.promotion.dto.FlashOrderContext;
import com.honorcloudmall.promotion.dto.FlashPromotionSaveRequest;
import java.util.List;

public interface FlashPromotionService {

  List<FlashItemViewDto> ongoingItems();

  Long save(FlashPromotionSaveRequest request);

  void claimSlot(Long userId, Long flashItemId);

  FlashOrderContext previewClaim(Long userId, Long flashItemId);

  void rollbackConsume(Long userId, Long flashItemId);

  FlashOrderContext consumeClaim(Long userId, Long flashItemId);
}
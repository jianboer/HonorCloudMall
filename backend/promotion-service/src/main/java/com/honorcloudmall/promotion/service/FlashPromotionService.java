package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.promotion.domain.FlashPromotion;
import com.honorcloudmall.promotion.domain.FlashPromotionItem;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.redis.RedisLockService;
import com.honorcloudmall.promotion.dto.FlashItemViewDto;
import com.honorcloudmall.promotion.dto.FlashOrderContext;
import com.honorcloudmall.promotion.dto.FlashPromotionSaveRequest;
import com.honorcloudmall.promotion.mapper.FlashPromotionItemMapper;
import com.honorcloudmall.promotion.mapper.FlashPromotionMapper;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FlashPromotionService {
  private static final String LOCK_KEY = "flash:lock:item:";
  private static final String CLAIMED_KEY = "flash:claimed:";

  private final FlashPromotionMapper promotionMapper;
  private final FlashPromotionItemMapper itemMapper;
  private final RedisLockService redisLockService;
  private final StringRedisTemplate redis;

  public FlashPromotionService(
      FlashPromotionMapper promotionMapper,
      FlashPromotionItemMapper itemMapper,
      RedisLockService redisLockService,
      StringRedisTemplate redis) {
    this.promotionMapper = promotionMapper;
    this.itemMapper = itemMapper;
    this.redisLockService = redisLockService;
    this.redis = redis;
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

  public void claimSlot(Long userId, Long flashItemId) {
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "请先登录再抢购");
    }
    String claimKey = claimedKey(flashItemId, userId);
    if (Boolean.TRUE.equals(redis.hasKey(claimKey))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "您已抢到名额，请立即生成限时购订单");
    }
    String lockToken = redisLockService.tryLock(LOCK_KEY + flashItemId, Duration.ofSeconds(5));
    if (lockToken == null) {
      throw new BusinessException(ErrorCodes.CONFLICT, "活动拥挤，请稍后重试");
    }
    try {
      ItemBundle bundle = requireOngoingItem(flashItemId);
      int left = stockLeft(bundle.item());
      if (left <= 0) {
        throw new BusinessException(ErrorCodes.CONFLICT, "限时购库存已售罄");
      }
      Duration ttl = Duration.between(LocalDateTime.now(), bundle.promo().getEndTime());
      if (ttl.isNegative() || ttl.isZero()) {
        ttl = Duration.ofMinutes(30);
      }
      redis.opsForValue().set(claimKey, "1", ttl);
    } finally {
      redisLockService.unlock(LOCK_KEY + flashItemId, lockToken);
    }
  }

  /** 下单前预览：校验资格与活动，不扣减限时购库存 */
  public FlashOrderContext previewClaim(Long userId, Long flashItemId) {
    if (userId == null || flashItemId == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "参数无效");
    }
    String claimKey = claimedKey(flashItemId, userId);
    if (!Boolean.TRUE.equals(redis.hasKey(claimKey))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "无限时购资格，请先抢购");
    }
    ItemBundle bundle = requireOngoingItem(flashItemId);
    return toContext(bundle.promo(), bundle.item());
  }

  /** 下单失败时回滚核销：恢复资格并递减 sold_count */
  @Transactional
  public void rollbackConsume(Long userId, Long flashItemId) {
    if (userId == null || flashItemId == null) {
      return;
    }
    FlashPromotionItem item = itemMapper.selectById(flashItemId);
    if (item == null) {
      return;
    }
    int sold = item.getSoldCount() != null ? item.getSoldCount() : 0;
    if (sold > 0) {
      item.setSoldCount(sold - 1);
      itemMapper.updateById(item);
    }
    FlashPromotion promo = promotionMapper.selectById(item.getPromotionId());
    Duration ttl = Duration.ofMinutes(30);
    if (promo != null && promo.getEndTime() != null) {
      ttl = Duration.between(LocalDateTime.now(), promo.getEndTime());
      if (ttl.isNegative() || ttl.isZero()) {
        ttl = Duration.ofMinutes(30);
      }
    }
    redis.opsForValue().set(claimedKey(flashItemId, userId), "1", ttl);
  }

  @Transactional
  public FlashOrderContext consumeClaim(Long userId, Long flashItemId) {
    if (userId == null || flashItemId == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "参数无效");
    }
    String claimKey = claimedKey(flashItemId, userId);
    if (!Boolean.TRUE.equals(redis.hasKey(claimKey))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "无限时购资格，请先抢购");
    }
    requireOngoingItem(flashItemId);
    String lockToken = redisLockService.tryLock(LOCK_KEY + flashItemId, Duration.ofSeconds(5));
    if (lockToken == null) {
      throw new BusinessException(ErrorCodes.CONFLICT, "活动拥挤，请稍后重试");
    }
    try {
      FlashPromotionItem item = itemMapper.selectById(flashItemId);
      if (item == null) {
        throw new BusinessException(ErrorCodes.NOT_FOUND, "限时购条目不存在");
      }
      int sold = item.getSoldCount() != null ? item.getSoldCount() : 0;
      int limit = item.getStockLimit() != null ? item.getStockLimit() : 0;
      if (sold >= limit) {
        throw new BusinessException(ErrorCodes.CONFLICT, "限时购库存已售罄");
      }
      item.setSoldCount(sold + 1);
      itemMapper.updateById(item);
      redis.delete(claimKey);
      FlashPromotion promo = promotionMapper.selectById(item.getPromotionId());
      return toContext(promo, item);
    } finally {
      redisLockService.unlock(LOCK_KEY + flashItemId, lockToken);
    }
  }

  private static FlashOrderContext toContext(FlashPromotion promo, FlashPromotionItem item) {
    String title = promo != null ? promo.getTitle() : "限时购";
    Long productId = item.getProductId();
    if (productId == null && item.getSkuId() != null && item.getSkuId() >= 100) {
      productId = item.getSkuId() / 100;
    }
    return new FlashOrderContext(
        item.getId(),
        item.getPromotionId(),
        item.getSkuId(),
        productId,
        title,
        item.getFlashPrice());
  }

  private ItemBundle requireOngoingItem(Long flashItemId) {
    FlashPromotionItem item = itemMapper.selectById(flashItemId);
    if (item == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "限时购条目不存在");
    }
    FlashPromotion promo = promotionMapper.selectById(item.getPromotionId());
    if (promo == null || promo.getStatus() == null || promo.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "限时购活动不存在");
    }
    LocalDateTime now = LocalDateTime.now();
    if (now.isBefore(promo.getStartTime()) || now.isAfter(promo.getEndTime())) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "不在限时购活动时间内");
    }
    return new ItemBundle(promo, item);
  }

  private static int stockLeft(FlashPromotionItem item) {
    int sold = item.getSoldCount() != null ? item.getSoldCount() : 0;
    int limit = item.getStockLimit() != null ? item.getStockLimit() : 0;
    return Math.max(0, limit - sold);
  }

  private static String claimedKey(Long flashItemId, Long userId) {
    return CLAIMED_KEY + flashItemId + ":" + userId;
  }

  private record ItemBundle(FlashPromotion promo, FlashPromotionItem item) {}
}
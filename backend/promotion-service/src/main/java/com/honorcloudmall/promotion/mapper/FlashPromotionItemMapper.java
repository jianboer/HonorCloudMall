package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.FlashPromotionItem;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FlashPromotionItemMapper extends BaseMapper<FlashPromotionItem> {

  List<FlashPromotionItem> selectByPromotionId(@Param("promotionId") Long promotionId);

  List<FlashPromotionItem> selectBySkuId(@Param("skuId") Long skuId);
}
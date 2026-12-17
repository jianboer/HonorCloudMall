package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.FlashPromotion;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FlashPromotionMapper extends BaseMapper<FlashPromotion> {

  List<FlashPromotion> selectOngoing(@Param("now") LocalDateTime now);

  long countByTitle(@Param("title") String title);
}
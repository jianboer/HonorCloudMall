package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.SeckillActivity;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SeckillActivityMapper extends BaseMapper<SeckillActivity> {

  List<SeckillActivity> selectOngoing(@Param("now") LocalDateTime now);

  List<SeckillActivity> selectBySkuId(@Param("skuId") Long skuId);
}
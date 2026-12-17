package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.GroupBuyActivity;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface GroupBuyActivityMapper extends BaseMapper<GroupBuyActivity> {

  List<GroupBuyActivity> selectOngoing(@Param("now") LocalDateTime now);

  long countByTitle(@Param("title") String title);

  List<GroupBuyActivity> selectBySkuId(@Param("skuId") Long skuId);
}
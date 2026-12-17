package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.PointsRedeemItem;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PointsRedeemItemMapper extends BaseMapper<PointsRedeemItem> {

  List<PointsRedeemItem> selectActiveInStock();
}
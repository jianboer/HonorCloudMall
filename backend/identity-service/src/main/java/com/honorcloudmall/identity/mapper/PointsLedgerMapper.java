package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.PointsLedger;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface PointsLedgerMapper extends BaseMapper<PointsLedger> {

  List<PointsLedger> selectByUserId(@Param("userId") Long userId);
}

package com.honorcloudmall.aftersale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.aftersale.domain.AfterSaleStatusLog;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface AfterSaleStatusLogMapper extends BaseMapper<AfterSaleStatusLog> {

  List<AfterSaleStatusLog> selectByRequestIdOrderByIdAsc(@Param("requestId") Long requestId);
}
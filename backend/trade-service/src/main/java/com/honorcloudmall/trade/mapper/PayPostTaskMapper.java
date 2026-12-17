package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.PayPostTask;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface PayPostTaskMapper extends BaseMapper<PayPostTask> {

  List<PayPostTask> selectPendingBatch(@Param("maxRetry") int maxRetry, @Param("limit") int limit);

  List<PayPostTask> selectForAdmin(@Param("limit") int limit);

  long countByStatus(@Param("status") String status);

  List<PayPostTask> selectDeadForRetry(@Param("limit") int limit);
}
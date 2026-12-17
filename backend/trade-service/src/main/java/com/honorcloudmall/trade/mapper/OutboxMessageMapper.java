package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.OutboxMessage;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OutboxMessageMapper extends BaseMapper<OutboxMessage> {

  List<OutboxMessage> selectPendingBatch(@Param("limit") int limit);

  List<OutboxMessage> selectDeadForRetry(@Param("limit") int limit);

  long countByStatus(@Param("status") String status);

  List<OutboxMessage> selectPendingAndDeadForAdmin(@Param("limit") int limit);
}
package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.InvoiceRecord;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface InvoiceRecordMapper extends BaseMapper<InvoiceRecord> {

  long countByOrderId(@Param("orderId") Long orderId);

  List<InvoiceRecord> selectByUserId(@Param("userId") Long userId);

  List<InvoiceRecord> selectAllWithOptionalStatus(@Param("status") String status);
}
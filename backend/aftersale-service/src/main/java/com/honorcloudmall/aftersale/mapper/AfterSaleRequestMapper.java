package com.honorcloudmall.aftersale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.honorcloudmall.aftersale.domain.AfterSaleRequest;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface AfterSaleRequestMapper extends BaseMapper<AfterSaleRequest> {

  long countActiveByOrderNoAndUserId(@Param("orderNo") String orderNo, @Param("userId") Long userId);

  List<AfterSaleRequest> selectByUserId(@Param("userId") Long userId);

  IPage<AfterSaleRequest> selectAdminPage(IPage<AfterSaleRequest> page, @Param("status") String status);
}
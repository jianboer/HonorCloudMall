package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.WarrantyRecord;
import org.apache.ibatis.annotations.Param;
public interface WarrantyRecordMapper extends BaseMapper<WarrantyRecord> {
  WarrantyRecord selectFirstByDeviceProfileId(@Param("deviceProfileId") Long deviceProfileId);
}

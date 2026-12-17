package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.PreferenceAreaProduct;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface PreferenceAreaProductMapper extends BaseMapper<PreferenceAreaProduct> {
  int deleteByAreaId(@Param("areaId") Long areaId);
  List<PreferenceAreaProduct> selectByAreaIdOrdered(@Param("areaId") Long areaId);
}

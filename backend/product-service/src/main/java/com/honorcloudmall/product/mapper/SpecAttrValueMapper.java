package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.SpecAttrValue;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface SpecAttrValueMapper extends BaseMapper<SpecAttrValue> {
  List<SpecAttrValue> selectByAttrId(@Param("attrId") Long attrId);
}

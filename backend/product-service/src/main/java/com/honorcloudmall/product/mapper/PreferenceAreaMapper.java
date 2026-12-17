package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.PreferenceArea;
import java.util.List;
public interface PreferenceAreaMapper extends BaseMapper<PreferenceArea> {
  List<PreferenceArea> selectActiveOrdered();
  List<PreferenceArea> selectAllOrdered();
}

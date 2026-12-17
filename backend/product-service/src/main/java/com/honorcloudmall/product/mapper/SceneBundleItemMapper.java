package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.SceneBundleItem;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface SceneBundleItemMapper extends BaseMapper<SceneBundleItem> {
  List<SceneBundleItem> selectByBundleId(@Param("bundleId") Long bundleId);
}

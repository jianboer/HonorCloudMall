package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.SceneBundle;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface SceneBundleMapper extends BaseMapper<SceneBundle> {
  List<SceneBundle> selectActive();
  SceneBundle selectByCode(@Param("code") String code);
}

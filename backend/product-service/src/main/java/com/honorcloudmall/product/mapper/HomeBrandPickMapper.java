package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.HomeBrandPick;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface HomeBrandPickMapper extends BaseMapper<HomeBrandPick> {
  List<HomeBrandPick> selectOrderedWithLimit(@Param("limit") int limit);
}

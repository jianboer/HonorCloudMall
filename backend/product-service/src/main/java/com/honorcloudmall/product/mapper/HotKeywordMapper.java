package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.HotKeyword;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface HotKeywordMapper extends BaseMapper<HotKeyword> {
  long countByKeyword(@Param("keyword") String keyword);
  List<HotKeyword> selectActiveByShopId(@Param("shopId") Long shopId);
}

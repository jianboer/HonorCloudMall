package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.NavEntry;
import java.util.List;
public interface NavEntryMapper extends BaseMapper<NavEntry> {
  List<NavEntry> selectActiveOrdered();
}

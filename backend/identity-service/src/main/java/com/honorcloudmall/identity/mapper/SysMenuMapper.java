package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.SysMenu;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SysMenuMapper extends BaseMapper<SysMenu> {

  List<SysMenu> selectByScopeOrderBySortOrder(@Param("scope") String scope);
}

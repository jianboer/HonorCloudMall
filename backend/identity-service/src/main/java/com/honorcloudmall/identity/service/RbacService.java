package com.honorcloudmall.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.SysMenu;
import com.honorcloudmall.identity.domain.SysRole;
import com.honorcloudmall.identity.domain.SysRoleMenu;
import com.honorcloudmall.identity.domain.User;
import com.honorcloudmall.identity.mapper.SysMenuMapper;
import com.honorcloudmall.identity.mapper.SysRoleMapper;
import com.honorcloudmall.identity.mapper.SysRoleMenuMapper;
import com.honorcloudmall.identity.mapper.UserMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface RbacService {
  public List<SysRole> roles();
  public List<SysMenu> menus(String scope);
  public Long saveRole(String code, String name);
  public Long saveMenu(SysMenu menu);
  public List<Long> roleMenuIds(Long roleId);
  public List<SysMenu> menusForUser(Long userId, String scope);
  public void assignMenus(Long roleId, List<Long> menuIds);
}

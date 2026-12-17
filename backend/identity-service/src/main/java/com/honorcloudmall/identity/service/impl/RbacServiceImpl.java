package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.identity.service.*;

import com.honorcloudmall.identity.service.RbacService;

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

@Service
public class RbacServiceImpl implements RbacService {
  private final SysRoleMapper roleMapper;
  private final SysMenuMapper menuMapper;
  private final SysRoleMenuMapper roleMenuMapper;
  private final UserMapper userMapper;

  public RbacServiceImpl(
      SysRoleMapper roleMapper,
      SysMenuMapper menuMapper,
      SysRoleMenuMapper roleMenuMapper,
      UserMapper userMapper) {
    this.roleMapper = roleMapper;
    this.menuMapper = menuMapper;
    this.roleMenuMapper = roleMenuMapper;
    this.userMapper = userMapper;
  }

  public List<SysRole> roles() {
    return roleMapper.selectList(null);
  }

  public List<SysMenu> menus(String scope) {
    LambdaQueryWrapper<SysMenu> qw = new LambdaQueryWrapper<SysMenu>().orderByAsc(SysMenu::getSortOrder);
    if (scope != null && !scope.isBlank()) {
      qw.eq(SysMenu::getScope, scope);
    }
    return menuMapper.selectList(qw);
  }

  public Long saveRole(String code, String name) {
    SysRole role = new SysRole();
    role.setCode(code);
    role.setName(name);
    roleMapper.insert(role);
    return role.getId();
  }

  public Long saveMenu(SysMenu menu) {
    menuMapper.insert(menu);
    return menu.getId();
  }

  public List<Long> roleMenuIds(Long roleId) {
    return roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId))
        .stream().map(SysRoleMenu::getMenuId).toList();
  }

  public List<SysMenu> menusForUser(Long userId, String scope) {
    if (userId == null) {
      return List.of();
    }
    User user = userMapper.selectById(userId);
    if (user == null || user.getRole() == null) {
      return List.of();
    }
    SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, user.getRole()));
    if (role == null) {
      return menus(scope);
    }
    List<Long> menuIds = roleMenuIds(role.getId());
    if (menuIds.isEmpty()) {
      return menus(scope);
    }
    List<SysMenu> all = menus(scope);
    return all.stream().filter(m -> menuIds.contains(m.getId())).toList();
  }

  @Transactional
  public void assignMenus(Long roleId, List<Long> menuIds) {
    if (roleMapper.selectById(roleId) == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "角色不存在");
    }
    roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
    if (menuIds == null) {
      return;
    }
    for (Long menuId : menuIds) {
      SysRoleMenu rm = new SysRoleMenu();
      rm.setRoleId(roleId);
      rm.setMenuId(menuId);
      roleMenuMapper.insert(rm);
    }
  }
}
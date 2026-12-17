package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.domain.SysMenu;
import com.honorcloudmall.identity.domain.SysRole;
import java.util.List;

public interface RbacService {

  List<SysRole> roles();

  List<SysMenu> menus(String scope);

  Long saveRole(String code, String name);

  Long saveMenu(SysMenu menu);

  List<Long> roleMenuIds(Long roleId);

  List<SysMenu> menusForUser(Long userId, String scope);

  void assignMenus(Long roleId, List<Long> menuIds);
}
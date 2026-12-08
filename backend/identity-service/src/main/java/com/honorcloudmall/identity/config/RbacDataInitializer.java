package com.honorcloudmall.identity.config;

import com.honorcloudmall.identity.domain.SysMenu;
import com.honorcloudmall.identity.domain.SysRole;
import com.honorcloudmall.identity.mapper.SysMenuMapper;
import com.honorcloudmall.identity.mapper.SysRoleMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RbacDataInitializer implements CommandLineRunner {
  private final SysRoleMapper roleMapper;
  private final SysMenuMapper menuMapper;

  public RbacDataInitializer(SysRoleMapper roleMapper, SysMenuMapper menuMapper) {
    this.roleMapper = roleMapper;
    this.menuMapper = menuMapper;
  }

  @Override
  public void run(String... args) {
    if (roleMapper.selectCount(null) > 0) {
      return;
    }
    role("ADMIN", "平台管理员");
    role("MERCHANT", "商家");
    role("BUYER", "买家");
    menu(0L, "概览", "/", "PLATFORM", 1);
    menu(0L, "商品管理", "/products", "PLATFORM", 2);
    menu(0L, "平台目录", "/catalog", "PLATFORM", 3);
    menu(0L, "商品审核", "/audit", "PLATFORM", 4);
    menu(0L, "权限管理", "/rbac", "PLATFORM", 5);
    menu(0L, "订单发货", "/orders", "PLATFORM", 6);
    menu(0L, "本店商品", "/products", "MERCHANT", 1);
    menu(0L, "本店订单", "/orders", "MERCHANT", 2);
    menu(0L, "店铺轮播", "/banners", "MERCHANT", 3);
  }

  private void role(String code, String name) {
    SysRole r = new SysRole();
    r.setCode(code);
    r.setName(name);
    roleMapper.insert(r);
  }

  private void menu(Long parentId, String title, String path, String scope, int sort) {
    SysMenu m = new SysMenu();
    m.setParentId(parentId);
    m.setTitle(title);
    m.setPath(path);
    m.setScope(scope);
    m.setSortOrder(sort);
    menuMapper.insert(m);
  }
}
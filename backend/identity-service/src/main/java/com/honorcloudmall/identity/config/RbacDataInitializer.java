package com.honorcloudmall.identity.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.domain.SysMenu;
import com.honorcloudmall.identity.domain.SysRole;
import com.honorcloudmall.identity.domain.SysRoleMenu;
import com.honorcloudmall.identity.mapper.SysMenuMapper;
import com.honorcloudmall.identity.mapper.SysRoleMapper;
import com.honorcloudmall.identity.mapper.SysRoleMenuMapper;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RbacDataInitializer implements CommandLineRunner {
  private final SysRoleMapper roleMapper;
  private final SysMenuMapper menuMapper;
  private final SysRoleMenuMapper roleMenuMapper;

  public RbacDataInitializer(
      SysRoleMapper roleMapper,
      SysMenuMapper menuMapper,
      SysRoleMenuMapper roleMenuMapper) {
    this.roleMapper = roleMapper;
    this.menuMapper = menuMapper;
    this.roleMenuMapper = roleMenuMapper;
  }

  @Override
  public void run(String... args) {
    if (roleMapper.selectCount(null) == 0) {
      role("ADMIN", "平台管理员");
      role("MERCHANT", "商家");
      role("BUYER", "买家");
    }
    if (menuMapper.selectCount(null) > 0) {
      return;
    }
    List<Long> platformIds = new ArrayList<>();
    platformIds.add(menu(0L, "概览", "/", "PLATFORM", 1));
    platformIds.add(menu(0L, "商品管理", "/products", "PLATFORM", 2));
    platformIds.add(menu(0L, "平台目录", "/catalog", "PLATFORM", 3));
    platformIds.add(menu(0L, "商品审核", "/audit", "PLATFORM", 4));
    platformIds.add(menu(0L, "权限管理", "/rbac", "PLATFORM", 5));
    platformIds.add(menu(0L, "库存管理", "/inventory", "PLATFORM", 6));
    platformIds.add(menu(0L, "订单发货", "/orders", "PLATFORM", 7));
    platformIds.add(menu(0L, "发票", "/invoices", "PLATFORM", 8));
    platformIds.add(menu(0L, "用户管理", "/users", "PLATFORM", 9));
    platformIds.add(menu(0L, "营销", "/promotions", "PLATFORM", 10));
    platformIds.add(menu(0L, "售后", "/aftersale", "PLATFORM", 11));
    platformIds.add(menu(0L, "订单客服", "/consult", "PLATFORM", 12));
    platformIds.add(menu(0L, "Outbox", "/outbox", "PLATFORM", 13));
    platformIds.add(menu(0L, "全员通知", "/broadcast", "PLATFORM", 14));
    platformIds.add(menu(0L, "操作审计", "/audit-logs", "PLATFORM", 15));

    List<Long> merchantIds = new ArrayList<>();
    merchantIds.add(menu(0L, "我的店铺", "/", "MERCHANT", 1));
    merchantIds.add(menu(0L, "本店商品", "/products", "MERCHANT", 2));
    merchantIds.add(menu(0L, "本店订单", "/orders", "MERCHANT", 3));
    merchantIds.add(menu(0L, "店铺轮播", "/banners", "MERCHANT", 4));
    merchantIds.add(menu(0L, "店铺热搜", "/hot", "MERCHANT", 5));
    merchantIds.add(menu(0L, "评价回复", "/reviews", "MERCHANT", 6));

    Long adminRoleId = roleId("ADMIN");
    Long merchantRoleId = roleId("MERCHANT");
    if (adminRoleId != null) {
      assignAll(adminRoleId, platformIds);
    }
    if (merchantRoleId != null) {
      assignAll(merchantRoleId, merchantIds);
    }
  }

  private void role(String code, String name) {
    SysRole r = new SysRole();
    r.setCode(code);
    r.setName(name);
    roleMapper.insert(r);
  }

  private Long roleId(String code) {
    SysRole r = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, code));
    return r != null ? r.getId() : null;
  }

  private Long menu(Long parentId, String title, String path, String scope, int sort) {
    SysMenu m = new SysMenu();
    m.setParentId(parentId);
    m.setTitle(title);
    m.setPath(path);
    m.setScope(scope);
    m.setSortOrder(sort);
    menuMapper.insert(m);
    return m.getId();
  }

  private void assignAll(Long roleId, List<Long> menuIds) {
    for (Long menuId : menuIds) {
      SysRoleMenu rm = new SysRoleMenu();
      rm.setRoleId(roleId);
      rm.setMenuId(menuId);
      roleMenuMapper.insert(rm);
    }
  }
}
package com.honorcloudmall.search.service.agent.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.search.domain.MerchantAgentToolPermission;
import com.honorcloudmall.search.dto.AgentToolPermissionDto;
import com.honorcloudmall.search.dto.AgentToolPermissionSaveRequest;
import com.honorcloudmall.search.mapper.MerchantAgentToolPermissionMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MerchantAgentToolPermissionService {
  private final MerchantAgentToolPermissionMapper permissionMapper;

  public MerchantAgentToolPermissionService(MerchantAgentToolPermissionMapper permissionMapper) {
    this.permissionMapper = permissionMapper;
  }

  public List<AgentToolPermissionDto> listForUser(Long userId) {
    requireUser(userId);
    Map<String, Boolean> stored = loadStored(userId);
    List<AgentToolPermissionDto> out = new ArrayList<>();
    for (MerchantAgentToolCatalog.ToolDef def : MerchantAgentToolCatalog.all()) {
      boolean enabled = stored.containsKey(def.name()) ? stored.get(def.name()) : def.defaultEnabled();
      out.add(new AgentToolPermissionDto(def.name(), def.label(), def.category(), def.description(), enabled));
    }
    return out;
  }

  public Set<String> enabledToolNames(Long userId) {
    if (userId == null) {
      return Set.of();
    }
    Map<String, Boolean> stored = loadStored(userId);
    Set<String> names = new HashSet<>();
    for (MerchantAgentToolCatalog.ToolDef def : MerchantAgentToolCatalog.all()) {
      boolean enabled = stored.containsKey(def.name()) ? stored.get(def.name()) : def.defaultEnabled();
      if (enabled) {
        names.add(def.name());
      }
    }
    return names;
  }

  public void assertAllowed(Long userId, String toolName) {
    if (!MerchantAgentToolCatalog.isKnown(toolName)) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "未知工具: " + toolName);
    }
    if (!enabledToolNames(userId).contains(toolName)) {
      MerchantAgentToolCatalog.find(toolName)
          .ifPresentOrElse(
              d -> {
                throw new BusinessException(
                    ErrorCodes.FORBIDDEN, "店铺 Agent 未授权「" + d.label() + "」，请在权限设置中开启");
              },
              () -> {
                throw new BusinessException(ErrorCodes.FORBIDDEN, "无权使用该工具");
              });
    }
  }

  @Transactional
  public List<AgentToolPermissionDto> save(Long userId, AgentToolPermissionSaveRequest request) {
    requireUser(userId);
    if (request == null || request.permissions() == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "权限列表不能为空");
    }
    for (AgentToolPermissionSaveRequest.Item item : request.permissions()) {
      if (!MerchantAgentToolCatalog.isKnown(item.toolName())) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "未知工具: " + item.toolName());
      }
      MerchantAgentToolPermission row = permissionMapper.selectOne(new LambdaQueryWrapper<MerchantAgentToolPermission>()
          .eq(MerchantAgentToolPermission::getUserId, userId)
          .eq(MerchantAgentToolPermission::getToolName, item.toolName()));
      if (row == null) {
        row = new MerchantAgentToolPermission();
        row.setUserId(userId);
        row.setToolName(item.toolName());
        row.setEnabled(item.enabled() ? 1 : 0);
        permissionMapper.insert(row);
      } else {
        row.setEnabled(item.enabled() ? 1 : 0);
        permissionMapper.update(row, new LambdaQueryWrapper<MerchantAgentToolPermission>()
            .eq(MerchantAgentToolPermission::getUserId, userId)
            .eq(MerchantAgentToolPermission::getToolName, item.toolName()));
      }
    }
    return listForUser(userId);
  }

  private Map<String, Boolean> loadStored(Long userId) {
    List<MerchantAgentToolPermission> rows = permissionMapper.selectList(
        new LambdaQueryWrapper<MerchantAgentToolPermission>().eq(MerchantAgentToolPermission::getUserId, userId));
    Map<String, Boolean> map = new HashMap<>();
    for (MerchantAgentToolPermission row : rows) {
      map.put(row.getToolName(), row.getEnabled() != null && row.getEnabled() == 1);
    }
    return map;
  }

  private static void requireUser(Long userId) {
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "请先登录");
    }
  }
}
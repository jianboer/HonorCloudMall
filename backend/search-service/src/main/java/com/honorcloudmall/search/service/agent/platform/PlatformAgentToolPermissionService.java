package com.honorcloudmall.search.service.agent.platform;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.search.domain.PlatformAgentToolPermission;
import com.honorcloudmall.search.dto.AgentToolPermissionDto;
import com.honorcloudmall.search.dto.AgentToolPermissionSaveRequest;
import com.honorcloudmall.search.mapper.PlatformAgentToolPermissionMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformAgentToolPermissionService {
  private final PlatformAgentToolPermissionMapper permissionMapper;

  public PlatformAgentToolPermissionService(PlatformAgentToolPermissionMapper permissionMapper) {
    this.permissionMapper = permissionMapper;
  }

  public List<AgentToolPermissionDto> listForUser(Long userId) {
    requireUser(userId);
    Map<String, Boolean> stored = loadStored(userId);
    List<AgentToolPermissionDto> out = new ArrayList<>();
    for (PlatformAgentToolCatalog.ToolDef def : PlatformAgentToolCatalog.all()) {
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
    for (PlatformAgentToolCatalog.ToolDef def : PlatformAgentToolCatalog.all()) {
      boolean enabled = stored.containsKey(def.name()) ? stored.get(def.name()) : def.defaultEnabled();
      if (enabled) {
        names.add(def.name());
      }
    }
    return names;
  }

  public void assertAllowed(Long userId, String toolName) {
    if (!PlatformAgentToolCatalog.isKnown(toolName)) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "未知工具: " + toolName);
    }
    if (!enabledToolNames(userId).contains(toolName)) {
      PlatformAgentToolCatalog.find(toolName)
          .ifPresentOrElse(
              d -> {
                throw new BusinessException(
                    ErrorCodes.FORBIDDEN, "平台 Agent 未授权「" + d.label() + "」，请在权限设置中开启");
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
      if (!PlatformAgentToolCatalog.isKnown(item.toolName())) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "未知工具: " + item.toolName());
      }
      PlatformAgentToolPermission row = permissionMapper.selectOne(new LambdaQueryWrapper<PlatformAgentToolPermission>()
          .eq(PlatformAgentToolPermission::getUserId, userId)
          .eq(PlatformAgentToolPermission::getToolName, item.toolName()));
      if (row == null) {
        row = new PlatformAgentToolPermission();
        row.setUserId(userId);
        row.setToolName(item.toolName());
        row.setEnabled(item.enabled() ? 1 : 0);
        permissionMapper.insert(row);
      } else {
        row.setEnabled(item.enabled() ? 1 : 0);
        permissionMapper.update(row, new LambdaQueryWrapper<PlatformAgentToolPermission>()
            .eq(PlatformAgentToolPermission::getUserId, userId)
            .eq(PlatformAgentToolPermission::getToolName, item.toolName()));
      }
    }
    return listForUser(userId);
  }

  private Map<String, Boolean> loadStored(Long userId) {
    List<PlatformAgentToolPermission> rows = permissionMapper.selectList(
        new LambdaQueryWrapper<PlatformAgentToolPermission>().eq(PlatformAgentToolPermission::getUserId, userId));
    Map<String, Boolean> map = new HashMap<>();
    for (PlatformAgentToolPermission row : rows) {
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
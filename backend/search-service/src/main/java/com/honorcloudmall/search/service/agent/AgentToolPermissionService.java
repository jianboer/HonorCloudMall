package com.honorcloudmall.search.service.agent;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.search.domain.ShoppingAgentToolPermission;
import com.honorcloudmall.search.dto.AgentToolPermissionDto;
import com.honorcloudmall.search.dto.AgentToolPermissionSaveRequest;
import com.honorcloudmall.search.mapper.ShoppingAgentToolPermissionMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgentToolPermissionService {
  private final ShoppingAgentToolPermissionMapper permissionMapper;

  public AgentToolPermissionService(ShoppingAgentToolPermissionMapper permissionMapper) {
    this.permissionMapper = permissionMapper;
  }

  public List<AgentToolPermissionDto> listForUser(Long userId) {
    requireUser(userId);
    Map<String, Boolean> stored;
    try {
      stored = loadStored(userId);
    } catch (Exception ex) {
      stored = Map.of();
    }
    List<AgentToolPermissionDto> out = new ArrayList<>();
    for (AgentToolCatalog.ToolDef def : AgentToolCatalog.all()) {
      boolean enabled = stored.containsKey(def.name()) ? stored.get(def.name()) : def.defaultEnabled();
      out.add(new AgentToolPermissionDto(def.name(), def.label(), def.category(), def.description(), enabled));
    }
    return out;
  }

  public Set<String> enabledToolNames(Long userId) {
    if (userId == null) {
      return Set.of();
    }
    Map<String, Boolean> stored;
    try {
      stored = loadStored(userId);
    } catch (Exception ex) {
      // 未跑 migrate-v2.3 时退回目录默认，避免整次 /run 500
      stored = Map.of();
    }
    Set<String> names = new HashSet<>();
    for (AgentToolCatalog.ToolDef def : AgentToolCatalog.all()) {
      boolean enabled = stored.containsKey(def.name()) ? stored.get(def.name()) : def.defaultEnabled();
      if (enabled) {
        names.add(def.name());
      }
    }
    return names;
  }

  public void assertAllowed(Long userId, String toolName) {
    if (!AgentToolCatalog.isKnown(toolName)) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "未知工具: " + toolName);
    }
    if (!enabledToolNames(userId).contains(toolName)) {
      AgentToolCatalog.find(toolName)
          .ifPresentOrElse(
              d -> {
                throw new BusinessException(
                    ErrorCodes.FORBIDDEN, "Agent 未授权使用「" + d.label() + "」，请在权限设置中开启");
              },
              () -> {
                throw new BusinessException(ErrorCodes.FORBIDDEN, "Agent 无权使用该工具");
              });
    }
  }

  @Transactional
  public List<AgentToolPermissionDto> save(Long userId, AgentToolPermissionSaveRequest request) {
    requireUser(userId);
    if (request == null || request.permissions() == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "权限列表不能为空");
    }
    try {
      for (AgentToolPermissionSaveRequest.Item item : request.permissions()) {
        if (!AgentToolCatalog.isKnown(item.toolName())) {
          throw new BusinessException(ErrorCodes.BAD_REQUEST, "未知工具: " + item.toolName());
        }
        ShoppingAgentToolPermission row = permissionMapper.selectOne(new LambdaQueryWrapper<ShoppingAgentToolPermission>()
            .eq(ShoppingAgentToolPermission::getUserId, userId)
            .eq(ShoppingAgentToolPermission::getToolName, item.toolName()));
        if (row == null) {
          row = new ShoppingAgentToolPermission();
          row.setUserId(userId);
          row.setToolName(item.toolName());
          row.setEnabled(item.enabled() ? 1 : 0);
          permissionMapper.insert(row);
        } else {
          row.setEnabled(item.enabled() ? 1 : 0);
          permissionMapper.update(row, new LambdaQueryWrapper<ShoppingAgentToolPermission>()
              .eq(ShoppingAgentToolPermission::getUserId, userId)
              .eq(ShoppingAgentToolPermission::getToolName, item.toolName()));
        }
      }
    } catch (BusinessException ex) {
      throw ex;
    } catch (Exception ex) {
      throw new BusinessException(
          ErrorCodes.BAD_REQUEST,
          "无法保存权限，请先在 honor_search 执行 deploy/mysql/migrate-v2.3.sql 并重启 search-service");
    }
    return listForUser(userId);
  }

  private Map<String, Boolean> loadStored(Long userId) {
    List<ShoppingAgentToolPermission> rows = permissionMapper.selectList(
        new LambdaQueryWrapper<ShoppingAgentToolPermission>().eq(ShoppingAgentToolPermission::getUserId, userId));
    Map<String, Boolean> map = new HashMap<>();
    for (ShoppingAgentToolPermission row : rows) {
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
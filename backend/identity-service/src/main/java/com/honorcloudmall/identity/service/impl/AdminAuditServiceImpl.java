package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.identity.service.*;

import com.honorcloudmall.identity.service.AdminAuditService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.domain.AdminAuditLog;
import com.honorcloudmall.identity.mapper.AdminAuditLogMapper;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AdminAuditServiceImpl implements AdminAuditService {
  private final AdminAuditLogMapper mapper;

  public AdminAuditServiceImpl(AdminAuditLogMapper mapper) {
    this.mapper = mapper;
  }

  public void record(Map<String, Object> body) {
    AdminAuditLog log = new AdminAuditLog();
    log.setOperatorId(body.get("operatorId") != null ? Long.valueOf(body.get("operatorId").toString()) : null);
    log.setOperatorName(body.get("operatorName") != null ? String.valueOf(body.get("operatorName")) : null);
    log.setAction(String.valueOf(body.getOrDefault("action", "ADMIN_MUTATE")));
    log.setResource(body.get("resource") != null ? String.valueOf(body.get("resource")) : null);
    log.setMethod(String.valueOf(body.getOrDefault("method", "POST")));
    log.setPath(String.valueOf(body.getOrDefault("path", "")));
    log.setDetail(body.get("detail") != null ? String.valueOf(body.get("detail")) : null);
    mapper.insert(log);
  }

  public List<AdminAuditLog> listRecent(int limit) {
    int capped = Math.min(Math.max(limit, 1), 200);
    return mapper.selectList(new LambdaQueryWrapper<AdminAuditLog>()
        .orderByDesc(AdminAuditLog::getId)
        .last("LIMIT " + capped));
  }
}
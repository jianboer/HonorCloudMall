package com.honorcloudmall.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.domain.AdminAuditLog;
import com.honorcloudmall.identity.mapper.AdminAuditLogMapper;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

public interface AdminAuditService {
  public void record(Map<String, Object> body);
  public List<AdminAuditLog> listRecent(int limit);
}

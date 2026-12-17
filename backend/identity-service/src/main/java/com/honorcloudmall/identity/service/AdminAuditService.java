package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.domain.AdminAuditLog;
import java.util.List;
import java.util.Map;

public interface AdminAuditService {

  void record(Map<String, Object> body);

  List<AdminAuditLog> listRecent(int limit);
}
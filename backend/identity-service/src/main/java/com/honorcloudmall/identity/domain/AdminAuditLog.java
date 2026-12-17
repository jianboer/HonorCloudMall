package com.honorcloudmall.identity.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("admin_audit_logs")
public class AdminAuditLog {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long operatorId;
  private String operatorName;
  private String action;
  private String resource;
  private String method;
  private String path;
  private String detail;
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getOperatorId() { return operatorId; }
  public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
  public String getOperatorName() { return operatorName; }
  public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
  public String getAction() { return action; }
  public void setAction(String action) { this.action = action; }
  public String getResource() { return resource; }
  public void setResource(String resource) { this.resource = resource; }
  public String getMethod() { return method; }
  public void setMethod(String method) { this.method = method; }
  public String getPath() { return path; }
  public void setPath(String path) { this.path = path; }
  public String getDetail() { return detail; }
  public void setDetail(String detail) { this.detail = detail; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
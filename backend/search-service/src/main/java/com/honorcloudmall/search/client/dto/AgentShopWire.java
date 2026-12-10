package com.honorcloudmall.search.client.dto;

public class AgentShopWire {
  private Long id;
  private String name;
  private String intro;
  private Integer status;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getIntro() { return intro; }
  public void setIntro(String intro) { this.intro = intro; }
  public Integer getStatus() { return status; }
  public void setStatus(Integer status) { this.status = status; }
}
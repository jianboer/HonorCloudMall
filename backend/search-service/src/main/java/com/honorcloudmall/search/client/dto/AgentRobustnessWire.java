package com.honorcloudmall.search.client.dto;

public class AgentRobustnessWire {
  private Long outboxDead;
  private Long payPostDead;

  public Long getOutboxDead() { return outboxDead; }
  public void setOutboxDead(Long outboxDead) { this.outboxDead = outboxDead; }
  public Long getPayPostDead() { return payPostDead; }
  public void setPayPostDead(Long payPostDead) { this.payPostDead = payPostDead; }
}
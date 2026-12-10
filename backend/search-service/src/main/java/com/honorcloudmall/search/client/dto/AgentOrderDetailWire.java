package com.honorcloudmall.search.client.dto;

import java.util.List;

public class AgentOrderDetailWire {
  private AgentOrderWire order;
  private List<AgentOrderItemWire> items;

  public AgentOrderWire getOrder() { return order; }
  public void setOrder(AgentOrderWire order) { this.order = order; }
  public List<AgentOrderItemWire> getItems() { return items; }
  public void setItems(List<AgentOrderItemWire> items) { this.items = items; }
}
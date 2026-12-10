package com.honorcloudmall.search.client.dto;

import java.util.List;

public class AgentLogisticsWire {
  private String shippingCompany;
  private String trackingNo;
  private List<AgentLogisticsNodeWire> nodes;

  public String getShippingCompany() { return shippingCompany; }
  public void setShippingCompany(String shippingCompany) { this.shippingCompany = shippingCompany; }
  public String getTrackingNo() { return trackingNo; }
  public void setTrackingNo(String trackingNo) { this.trackingNo = trackingNo; }
  public List<AgentLogisticsNodeWire> getNodes() { return nodes; }
  public void setNodes(List<AgentLogisticsNodeWire> nodes) { this.nodes = nodes; }
}
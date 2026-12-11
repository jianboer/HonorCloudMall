package com.honorcloudmall.trade.client.dto;

import java.util.List;

public class RemoteProductDetail {
  private Long id;
  private Long shopId;
  private String name;
  private List<RemoteSku> skus;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getShopId() { return shopId; }
  public void setShopId(Long shopId) { this.shopId = shopId; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public List<RemoteSku> getSkus() { return skus; }
  public void setSkus(List<RemoteSku> skus) { this.skus = skus; }
}

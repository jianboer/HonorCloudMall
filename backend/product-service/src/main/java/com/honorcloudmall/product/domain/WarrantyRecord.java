package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

@TableName("warranty_records")
public class WarrantyRecord {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long deviceProfileId;
  private String warrantyType;
  private LocalDate startDate;
  private LocalDate endDate;
  private Integer extended;
  private String repairNotes;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getDeviceProfileId() { return deviceProfileId; }
  public void setDeviceProfileId(Long deviceProfileId) { this.deviceProfileId = deviceProfileId; }
  public String getWarrantyType() { return warrantyType; }
  public void setWarrantyType(String warrantyType) { this.warrantyType = warrantyType; }
  public LocalDate getStartDate() { return startDate; }
  public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
  public LocalDate getEndDate() { return endDate; }
  public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
  public Integer getExtended() { return extended; }
  public void setExtended(Integer extended) { this.extended = extended; }
  public String getRepairNotes() { return repairNotes; }
  public void setRepairNotes(String repairNotes) { this.repairNotes = repairNotes; }
}
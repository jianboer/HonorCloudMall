package com.honorcloudmall.identity.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("birthday_contacts")
public class BirthdayContact {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long userId;
  private String personName;
  private String relationType;
  private Integer birthdayMonth;
  private Integer birthdayDay;
  private Integer birthYear;
  private Integer remindDays;
  private String note;
  private Integer lastRemindYear;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getPersonName() { return personName; }
  public void setPersonName(String personName) { this.personName = personName; }
  public String getRelationType() { return relationType; }
  public void setRelationType(String relationType) { this.relationType = relationType; }
  public Integer getBirthdayMonth() { return birthdayMonth; }
  public void setBirthdayMonth(Integer birthdayMonth) { this.birthdayMonth = birthdayMonth; }
  public Integer getBirthdayDay() { return birthdayDay; }
  public void setBirthdayDay(Integer birthdayDay) { this.birthdayDay = birthdayDay; }
  public Integer getBirthYear() { return birthYear; }
  public void setBirthYear(Integer birthYear) { this.birthYear = birthYear; }
  public Integer getRemindDays() { return remindDays; }
  public void setRemindDays(Integer remindDays) { this.remindDays = remindDays; }
  public String getNote() { return note; }
  public void setNote(String note) { this.note = note; }
  public Integer getLastRemindYear() { return lastRemindYear; }
  public void setLastRemindYear(Integer lastRemindYear) { this.lastRemindYear = lastRemindYear; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

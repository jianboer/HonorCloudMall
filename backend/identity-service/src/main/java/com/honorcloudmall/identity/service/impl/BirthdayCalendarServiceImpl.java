package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.BirthdayContact;
import com.honorcloudmall.identity.dto.BirthdayContactSaveRequest;
import com.honorcloudmall.identity.dto.BirthdayUpcomingDto;
import com.honorcloudmall.identity.mapper.BirthdayContactMapper;
import com.honorcloudmall.identity.service.BirthdayCalendarService;
import com.honorcloudmall.identity.service.BirthdayRelationCatalog;
import com.honorcloudmall.identity.service.BirthdayRelationCatalog.RelationProfile;
import com.honorcloudmall.identity.service.NotificationService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BirthdayCalendarServiceImpl implements BirthdayCalendarService {
  private final BirthdayContactMapper birthdayContactMapper;
  private final NotificationService notificationService;

  public BirthdayCalendarServiceImpl(
      BirthdayContactMapper birthdayContactMapper, NotificationService notificationService) {
    this.birthdayContactMapper = birthdayContactMapper;
    this.notificationService = notificationService;
  }

  @Override
  public List<BirthdayContact> list(Long userId) {
    return birthdayContactMapper.selectByUserId(userId);
  }

  @Override
  public List<RelationProfile> relations() {
    return BirthdayRelationCatalog.all();
  }

  @Override
  @Transactional
  public BirthdayContact save(Long userId, BirthdayContactSaveRequest request) {
    validate(request);
    RelationProfile profile = BirthdayRelationCatalog.resolve(request.relationType());
    LocalDateTime now = LocalDateTime.now();
    BirthdayContact row;
    if (request.id() != null) {
      row = requireOwned(userId, request.id());
    } else {
      row = new BirthdayContact();
      row.setUserId(userId);
      row.setCreatedAt(now);
    }
    row.setPersonName(request.personName().trim());
    row.setRelationType(profile.code());
    row.setBirthdayMonth(request.birthdayMonth());
    row.setBirthdayDay(request.birthdayDay());
    row.setBirthYear(request.birthYear());
    row.setRemindDays(request.remindDays() != null ? Math.max(1, Math.min(30, request.remindDays())) : 7);
    row.setNote(request.note() != null ? request.note().trim() : "");
    row.setUpdatedAt(now);
    if (row.getId() == null) {
      birthdayContactMapper.insert(row);
    } else {
      birthdayContactMapper.updateById(row);
    }
    return row;
  }

  @Override
  @Transactional
  public void remove(Long userId, Long id) {
    BirthdayContact row = requireOwned(userId, id);
    birthdayContactMapper.deleteById(row.getId());
  }

  @Override
  @Transactional
  public List<BirthdayUpcomingDto> upcoming(Long userId, int withinDays) {
    int window = Math.max(1, Math.min(withinDays, 60));
    LocalDate today = LocalDate.now();
    List<BirthdayContact> all = list(userId);
    List<BirthdayUpcomingDto> out = new ArrayList<>();
    for (BirthdayContact c : all) {
      int daysUntil = daysUntilNextBirthday(today, c.getBirthdayMonth(), c.getBirthdayDay());
      if (daysUntil > window) {
        continue;
      }
      RelationProfile profile = BirthdayRelationCatalog.resolve(c.getRelationType());
      int remind = c.getRemindDays() != null ? c.getRemindDays() : 7;
      maybeNotify(userId, c, daysUntil, remind, profile);
      out.add(new BirthdayUpcomingDto(
          c.getId(),
          c.getPersonName(),
          profile.code(),
          profile.label(),
          c.getBirthdayMonth(),
          c.getBirthdayDay(),
          c.getBirthYear(),
          daysUntil,
          daysUntil == 0,
          remind,
          c.getNote(),
          profile.giftHint(),
          profile.keywords()));
    }
    out.sort(Comparator.comparingInt(BirthdayUpcomingDto::daysUntil));
    return out;
  }

  private void maybeNotify(
      Long userId, BirthdayContact c, int daysUntil, int remindDays, RelationProfile profile) {
    if (daysUntil > remindDays) {
      return;
    }
    int year = LocalDate.now().getYear();
    if (c.getLastRemindYear() != null && c.getLastRemindYear() == year) {
      return;
    }
    String when = daysUntil == 0 ? "就是今天" : ("还有 " + daysUntil + " 天");
    notificationService.create(
        userId,
        "生日提醒 · " + c.getPersonName(),
        when + "是你的" + profile.label() + "「" + c.getPersonName() + "」生日，已按身份准备礼物推荐：" + profile.giftHint());
    c.setLastRemindYear(year);
    c.setUpdatedAt(LocalDateTime.now());
    birthdayContactMapper.updateById(c);
  }

  private static int daysUntilNextBirthday(LocalDate today, int month, int day) {
    LocalDate next = safeDate(today.getYear(), month, day);
    if (next.isBefore(today)) {
      next = safeDate(today.getYear() + 1, month, day);
    }
    return (int) (next.toEpochDay() - today.toEpochDay());
  }

  private static LocalDate safeDate(int year, int month, int day) {
    int m = Math.max(1, Math.min(12, month));
    int maxDay = LocalDate.of(year, m, 1).lengthOfMonth();
    int d = Math.max(1, Math.min(day, maxDay));
    return LocalDate.of(year, m, d);
  }

  private BirthdayContact requireOwned(Long userId, Long id) {
    BirthdayContact row = birthdayContactMapper.selectById(id);
    if (row == null || !userId.equals(row.getUserId())) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "生日联系人不存在");
    }
    return row;
  }

  private static void validate(BirthdayContactSaveRequest request) {
    if (request == null || request.personName() == null || request.personName().isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请填写姓名");
    }
    if (request.birthdayMonth() == null || request.birthdayMonth() < 1 || request.birthdayMonth() > 12) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "生日月份无效");
    }
    if (request.birthdayDay() == null || request.birthdayDay() < 1 || request.birthdayDay() > 31) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "生日日期无效");
    }
  }
}
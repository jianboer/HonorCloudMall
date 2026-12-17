package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.domain.BirthdayContact;
import com.honorcloudmall.identity.dto.BirthdayContactSaveRequest;
import com.honorcloudmall.identity.dto.BirthdayUpcomingDto;
import com.honorcloudmall.identity.service.BirthdayRelationCatalog.RelationProfile;
import java.util.List;

public interface BirthdayCalendarService {

  List<BirthdayContact> list(Long userId);

  List<RelationProfile> relations();

  BirthdayContact save(Long userId, BirthdayContactSaveRequest request);

  void remove(Long userId, Long id);

  List<BirthdayUpcomingDto> upcoming(Long userId, int withinDays);
}
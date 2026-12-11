package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.identity.domain.BirthdayContact;
import com.honorcloudmall.identity.dto.BirthdayContactSaveRequest;
import com.honorcloudmall.identity.dto.BirthdayUpcomingDto;
import com.honorcloudmall.identity.service.BirthdayCalendarService;
import com.honorcloudmall.identity.service.BirthdayRelationCatalog.RelationProfile;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/birthday-calendar")
public class BirthdayCalendarController {
  private final BirthdayCalendarService birthdayCalendarService;

  public BirthdayCalendarController(BirthdayCalendarService birthdayCalendarService) {
    this.birthdayCalendarService = birthdayCalendarService;
  }

  @GetMapping("/relations")
  public ApiResponse<List<RelationProfile>> relations() {
    return ApiResponse.ok(birthdayCalendarService.relations());
  }

  @GetMapping
  public ApiResponse<List<BirthdayContact>> list(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(birthdayCalendarService.list(userId));
  }

  @GetMapping("/upcoming")
  public ApiResponse<List<BirthdayUpcomingDto>> upcoming(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(defaultValue = "30") int withinDays) {
    return ApiResponse.ok(birthdayCalendarService.upcoming(userId, withinDays));
  }

  @PostMapping
  public ApiResponse<BirthdayContact> save(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody BirthdayContactSaveRequest request) {
    return ApiResponse.ok(birthdayCalendarService.save(userId, request));
  }

  @DeleteMapping("/{id}")
  public ApiResponse<Void> delete(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId, @PathVariable Long id) {
    birthdayCalendarService.remove(userId, id);
    return ApiResponse.ok();
  }
}

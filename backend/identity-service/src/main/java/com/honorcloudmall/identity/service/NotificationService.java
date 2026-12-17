package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.domain.UserNotification;
import java.util.List;

public interface NotificationService {

  void create(Long userId, String title, String content);

  List<UserNotification> list(Long userId);

  int broadcastAll(String title, String content);

  void markRead(Long userId, Long id);
}
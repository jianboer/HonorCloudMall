package com.honorcloudmall.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.domain.UserNotification;
import com.honorcloudmall.identity.mapper.UserNotificationMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
  private final UserNotificationMapper notificationMapper;

  public NotificationService(UserNotificationMapper notificationMapper) {
    this.notificationMapper = notificationMapper;
  }

  public void create(Long userId, String title, String content) {
    UserNotification row = new UserNotification();
    row.setUserId(userId);
    row.setTitle(title);
    row.setContent(content);
    row.setReadFlag(0);
    row.setCreatedAt(LocalDateTime.now());
    notificationMapper.insert(row);
  }

  public List<UserNotification> list(Long userId) {
    return notificationMapper.selectList(new LambdaQueryWrapper<UserNotification>()
        .eq(UserNotification::getUserId, userId).orderByDesc(UserNotification::getId).last("LIMIT 100"));
  }

  public void markRead(Long userId, Long id) {
    UserNotification row = notificationMapper.selectById(id);
    if (row != null && row.getUserId().equals(userId)) {
      row.setReadFlag(1);
      notificationMapper.updateById(row);
    }
  }
}
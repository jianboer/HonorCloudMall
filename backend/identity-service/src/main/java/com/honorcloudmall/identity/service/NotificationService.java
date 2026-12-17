package com.honorcloudmall.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.domain.UserNotification;
import com.honorcloudmall.identity.domain.User;
import com.honorcloudmall.identity.mapper.UserMapper;
import com.honorcloudmall.identity.mapper.UserNotificationMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

public interface NotificationService {
  public void create(Long userId, String title, String content);
  public List<UserNotification> list(Long userId);
  public int broadcastAll(String title, String content);
  public void markRead(Long userId, Long id);
}

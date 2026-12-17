package com.honorcloudmall.identity.config;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.identity.domain.User;
import com.honorcloudmall.identity.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;

  public DataInitializer(UserMapper userMapper, PasswordEncoder passwordEncoder) {
    this.userMapper = userMapper;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(String... args) {
    seed("admin", "管理员", ServiceConstants.ROLE_ADMIN);
    seed("buyer1", "买家小明", ServiceConstants.ROLE_BUYER);
    seed("merchant1", "商家小荣", ServiceConstants.ROLE_MERCHANT);
  }

  private void seed(String username, String nickname, String role) {
    long count = userMapper.countByUsername(username);
    if (count > 0) {
      return;
    }
    User user = new User();
    user.setUsername(username);
    user.setPasswordHash(passwordEncoder.encode("123456"));
    user.setNickname(nickname);
    user.setRole(role);
    user.setStatus(1);
    userMapper.insert(user);
  }
}
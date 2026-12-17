package com.honorcloudmall.identity.service;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.User;
import com.honorcloudmall.identity.dto.UserProfileResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.dto.PasswordChangeRequest;
import com.honorcloudmall.identity.dto.ProfileUpdateRequest;
import com.honorcloudmall.identity.mapper.UserMapper;
import com.honorcloudmall.identity.support.PhoneValidator;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

public interface UserService {
  public UserProfileResponse profile(Long userId);
  public void updateProfile(Long userId, ProfileUpdateRequest request);
  public void changePassword(Long userId, PasswordChangeRequest request);
  public List<User> listAll();
  public void setStatus(Long userId, int status);
}

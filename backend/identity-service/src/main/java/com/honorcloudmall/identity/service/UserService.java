package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.domain.User;
import com.honorcloudmall.identity.dto.AdminUserCreateRequest;
import com.honorcloudmall.identity.dto.PasswordChangeRequest;
import com.honorcloudmall.identity.dto.ProfileUpdateRequest;
import com.honorcloudmall.identity.dto.UserProfileResponse;
import java.util.List;

public interface UserService {

  UserProfileResponse profile(Long userId);

  void updateProfile(Long userId, ProfileUpdateRequest request);

  void changePassword(Long userId, PasswordChangeRequest request);

  List<User> listAll();

  void setStatus(Long userId, int status);

  Long createByAdmin(AdminUserCreateRequest request);
}
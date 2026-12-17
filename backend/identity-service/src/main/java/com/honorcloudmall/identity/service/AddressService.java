package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.domain.UserAddress;
import com.honorcloudmall.identity.dto.AddressSaveRequest;
import java.util.List;

public interface AddressService {

  List<UserAddress> list(Long userId);

  UserAddress get(Long userId, Long addressId);

  Long save(Long userId, AddressSaveRequest request);

  void remove(Long userId, Long addressId);

  void setDefault(Long userId, Long addressId);
}
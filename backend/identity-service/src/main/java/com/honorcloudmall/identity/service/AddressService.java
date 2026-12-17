package com.honorcloudmall.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.UserAddress;
import com.honorcloudmall.identity.dto.AddressSaveRequest;
import com.honorcloudmall.identity.mapper.UserAddressMapper;
import com.honorcloudmall.identity.support.PhoneValidator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface AddressService {
  public List<UserAddress> list(Long userId);
  public UserAddress get(Long userId, Long addressId);
  public Long save(Long userId, AddressSaveRequest request);
  public void remove(Long userId, Long addressId);
  public void setDefault(Long userId, Long addressId);
}

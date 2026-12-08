package com.honorcloudmall.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.UserAddress;
import com.honorcloudmall.identity.dto.AddressSaveRequest;
import com.honorcloudmall.identity.mapper.UserAddressMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressService {
  private final UserAddressMapper addressMapper;

  public AddressService(UserAddressMapper addressMapper) {
    this.addressMapper = addressMapper;
  }

  public List<UserAddress> list(Long userId) {
    return addressMapper.selectList(new LambdaQueryWrapper<UserAddress>()
        .eq(UserAddress::getUserId, userId).orderByDesc(UserAddress::getIsDefault).orderByDesc(UserAddress::getId));
  }

  public UserAddress get(Long userId, Long addressId) {
    UserAddress addr = addressMapper.selectById(addressId);
    if (addr == null || !addr.getUserId().equals(userId)) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "地址不存在");
    }
    return addr;
  }

  @Transactional
  public Long save(Long userId, AddressSaveRequest request) {
    if (Boolean.TRUE.equals(request.asDefault())) {
      addressMapper.update(null, new LambdaUpdateWrapper<UserAddress>()
          .eq(UserAddress::getUserId, userId).set(UserAddress::getIsDefault, 0));
    }
    UserAddress addr = new UserAddress();
    addr.setUserId(userId);
    addr.setReceiverName(request.receiverName());
    addr.setReceiverPhone(request.receiverPhone());
    addr.setProvince(request.province() != null ? request.province() : "");
    addr.setCity(request.city() != null ? request.city() : "");
    addr.setDistrict(request.district() != null ? request.district() : "");
    addr.setDetail(request.detail());
    addr.setIsDefault(Boolean.TRUE.equals(request.asDefault()) ? 1 : 0);
    addressMapper.insert(addr);
    return addr.getId();
  }

  public void remove(Long userId, Long addressId) {
    UserAddress addr = get(userId, addressId);
    addressMapper.deleteById(addr.getId());
  }
}
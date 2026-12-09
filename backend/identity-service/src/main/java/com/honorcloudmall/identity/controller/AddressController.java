package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.identity.domain.UserAddress;
import com.honorcloudmall.identity.dto.AddressSaveRequest;
import com.honorcloudmall.identity.service.AddressService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/addresses")
public class AddressController {
  private final AddressService addressService;

  public AddressController(AddressService addressService) {
    this.addressService = addressService;
  }

  @GetMapping
  public ApiResponse<List<UserAddress>> list(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(addressService.list(userId));
  }

  @GetMapping("/{id}")
  public ApiResponse<UserAddress> get(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long id) {
    return ApiResponse.ok(addressService.get(userId, id));
  }

  @PostMapping
  public ApiResponse<Long> save(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody AddressSaveRequest request) {
    return ApiResponse.ok(addressService.save(userId, request));
  }

  @DeleteMapping("/{id}")
  public ApiResponse<Void> delete(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long id) {
    addressService.remove(userId, id);
    return ApiResponse.ok();
  }

  @PutMapping("/{id}/default")
  public ApiResponse<Void> setDefault(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long id) {
    addressService.setDefault(userId, id);
    return ApiResponse.ok();
  }
}
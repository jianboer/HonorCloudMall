package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.client.TradeOrderItemClient;
import com.honorcloudmall.product.client.dto.RemoteOrderItem;
import com.honorcloudmall.product.domain.DeviceProfile;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.domain.WarrantyRecord;
import com.honorcloudmall.product.dto.DeviceProfileDto;
import com.honorcloudmall.product.mapper.DeviceProfileMapper;
import com.honorcloudmall.product.mapper.SkuMapper;
import com.honorcloudmall.product.mapper.WarrantyRecordMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeviceWarrantyService {
  private final DeviceProfileMapper deviceProfileMapper;
  private final WarrantyRecordMapper warrantyRecordMapper;
  private final SkuMapper skuMapper;
  private final TradeOrderItemClient tradeOrderItemClient;

  public DeviceWarrantyService(
      DeviceProfileMapper deviceProfileMapper,
      WarrantyRecordMapper warrantyRecordMapper,
      SkuMapper skuMapper,
      TradeOrderItemClient tradeOrderItemClient) {
    this.deviceProfileMapper = deviceProfileMapper;
    this.warrantyRecordMapper = warrantyRecordMapper;
    this.skuMapper = skuMapper;
    this.tradeOrderItemClient = tradeOrderItemClient;
  }

  @Transactional
  public void registerFromCompletedOrder(Long orderId, Long userId, String orderNo) {
    Long exists = deviceProfileMapper.selectCount(new LambdaQueryWrapper<DeviceProfile>()
        .eq(DeviceProfile::getOrderId, orderId));
    if (exists != null && exists > 0) {
      return;
    }
    ApiResponse<List<RemoteOrderItem>> res = tradeOrderItemClient.orderItems(orderId);
    if (res == null || res.data() == null) {
      return;
    }
    for (RemoteOrderItem item : res.data()) {
      Sku sku = skuMapper.selectById(item.getSkuId());
      Long productId = sku != null ? sku.getProductId() : null;
      DeviceProfile dp = new DeviceProfile();
      dp.setUserId(userId);
      dp.setOrderId(orderId);
      dp.setOrderNo(orderNo);
      dp.setProductId(productId != null ? productId : 0L);
      dp.setSkuId(item.getSkuId());
      dp.setDeviceName(item.getProductName() + " " + (item.getSkuName() != null ? item.getSkuName() : ""));
      dp.setBoundAt(LocalDateTime.now());
      deviceProfileMapper.insert(dp);
      WarrantyRecord wr = new WarrantyRecord();
      wr.setDeviceProfileId(dp.getId());
      wr.setWarrantyType("STANDARD");
      wr.setStartDate(LocalDate.now());
      wr.setEndDate(LocalDate.now().plusYears(1));
      wr.setExtended(0);
      warrantyRecordMapper.insert(wr);
    }
  }

  public List<DeviceProfileDto> listMine(Long userId) {
    List<DeviceProfile> list = deviceProfileMapper.selectList(new LambdaQueryWrapper<DeviceProfile>()
        .eq(DeviceProfile::getUserId, userId)
        .orderByDesc(DeviceProfile::getId));
    List<DeviceProfileDto> out = new ArrayList<>();
    for (DeviceProfile dp : list) {
      WarrantyRecord wr = warrantyRecordMapper.selectOne(new LambdaQueryWrapper<WarrantyRecord>()
          .eq(WarrantyRecord::getDeviceProfileId, dp.getId())
          .last("LIMIT 1"));
      out.add(new DeviceProfileDto(
          dp.getId(), dp.getDeviceName(), dp.getOrderNo(), dp.getSerialNo(), dp.getImei(),
          wr != null ? wr.getStartDate() : null,
          wr != null ? wr.getEndDate() : null,
          wr != null && wr.getExtended() != null && wr.getExtended() == 1,
          wr != null ? wr.getRepairNotes() : null));
    }
    return out;
  }

  public void bindSerial(Long userId, Long deviceId, String serialNo, String imei) {
    DeviceProfile dp = deviceProfileMapper.selectById(deviceId);
    if (dp == null || !userId.equals(dp.getUserId())) {
      return;
    }
    dp.setSerialNo(serialNo);
    dp.setImei(imei);
    deviceProfileMapper.updateById(dp);
  }
}
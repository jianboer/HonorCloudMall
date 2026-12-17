package com.honorcloudmall.aftersale.service;

import com.honorcloudmall.aftersale.domain.OrderConsultThread;
import com.honorcloudmall.aftersale.dto.OpenOrderConsultRequest;
import com.honorcloudmall.aftersale.dto.OrderConsultDetailDto;
import com.honorcloudmall.aftersale.dto.OrderConsultThreadDto;
import com.honorcloudmall.common.core.result.PageResult;
import java.util.List;

public interface OrderConsultService {

  String STATUS_WAITING = "WAITING";
  String STATUS_IN_PROGRESS = "IN_PROGRESS";
  String STATUS_RESOLVED = "RESOLVED";
  String STATUS_CLOSED = "CLOSED";

  OrderConsultDetailDto open(Long userId, OpenOrderConsultRequest request);

  List<OrderConsultThreadDto> listMine(Long userId);

  OrderConsultDetailDto detailForUser(Long userId, Long threadId);

  OrderConsultDetailDto buyerMessage(Long userId, Long threadId, String content);

  PageResult<OrderConsultThreadDto> adminList(String status, int page, int size);

  OrderConsultDetailDto adminDetail(Long threadId);

  OrderConsultDetailDto adminReply(Long adminId, Long threadId, String content);

  void adminStatus(Long threadId, String status);

  OrderConsultThread findByOrder(Long userId, Long orderId);
}
package com.honorcloudmall.aftersale.dto;

import com.honorcloudmall.aftersale.client.TradeOrderClient;
import java.util.List;

public record OrderConsultDetailDto(
    OrderConsultThreadDto thread,
    List<OrderConsultMessageDto> messages,
    TradeOrderClient.ConsultSnapshot orderContext) {}
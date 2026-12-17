package com.honorcloudmall.aftersale.service.impl;

import com.honorcloudmall.aftersale.dto.CreateAfterSaleRequest;
import com.honorcloudmall.aftersale.dto.DiagnosisNodeDto;
import com.honorcloudmall.aftersale.dto.DiagnosisOptionDto;
import com.honorcloudmall.aftersale.dto.DiagnosisResultDto;
import com.honorcloudmall.aftersale.service.FaultDiagnosisService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class FaultDiagnosisServiceImpl implements FaultDiagnosisService {
  private static final Map<String, DiagnosisNodeDto> TREE = buildTree();

  @Override
  public DiagnosisNodeDto start() {
    return TREE.get("root");
  }

  @Override
  public DiagnosisNodeDto node(String id) {
    return TREE.getOrDefault(id, TREE.get("root"));
  }

  @Override
  public DiagnosisResultDto conclude(String orderNo, String conclusionCode) {
    String fault = switch (conclusionCode != null ? conclusionCode : "") {
      case "screen_hardware" -> "屏幕故障";
      case "screen_drop" -> "摔损导致屏幕异常";
      case "water_damage" -> "进水受潮";
      case "battery" -> "电池/续航问题";
      case "software" -> "系统软件问题";
      default -> "其他硬件故障";
    };
    String reason = "智能自检：" + fault + "，申请售后检修/换货";
    CreateAfterSaleRequest draft = new CreateAfterSaleRequest(orderNo, reason, "REPAIR_OR_EXCHANGE", null);
    return new DiagnosisResultDto(fault, reason, "REPAIR_OR_EXCHANGE", draft);
  }

  private static Map<String, DiagnosisNodeDto> buildTree() {
    Map<String, DiagnosisNodeDto> m = new LinkedHashMap<>();
    m.put("root", new DiagnosisNodeDto("root", "设备主要问题是？",
        List.of(
            new DiagnosisOptionDto("屏幕不亮/花屏", "screen", null),
            new DiagnosisOptionDto("续航/充电异常", "battery_q", null),
            new DiagnosisOptionDto("卡顿/发热", "perf", null))));
    m.put("screen", new DiagnosisNodeDto("screen", "屏幕是否摔落或磕碰过？",
        List.of(
            new DiagnosisOptionDto("是", null, "screen_drop"),
            new DiagnosisOptionDto("否", "water", null))));
    m.put("water", new DiagnosisNodeDto("water", "是否进水或受潮？",
        List.of(
            new DiagnosisOptionDto("是", null, "water_damage"),
            new DiagnosisOptionDto("否", null, "screen_hardware"))));
    m.put("battery_q", new DiagnosisNodeDto("battery_q", "充满后能用多久？",
        List.of(
            new DiagnosisOptionDto("不足半天", null, "battery"),
            new DiagnosisOptionDto("尚可但明显变短", null, "battery"))));
    m.put("perf", new DiagnosisNodeDto("perf", "是否近期更新系统后出现？",
        List.of(
            new DiagnosisOptionDto("是", null, "software"),
            new DiagnosisOptionDto("否", null, "battery"))));
    return m;
  }
}
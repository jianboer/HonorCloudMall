package com.honorcloudmall.aftersale.service;

import com.honorcloudmall.aftersale.dto.DiagnosisNodeDto;
import com.honorcloudmall.aftersale.dto.DiagnosisResultDto;

public interface FaultDiagnosisService {

  DiagnosisNodeDto start();

  DiagnosisNodeDto node(String id);

  DiagnosisResultDto conclude(String orderNo, String conclusionCode);
}
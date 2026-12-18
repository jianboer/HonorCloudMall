package com.honorcloudmall.trade.dto;

/** 对外展示字段脱敏工具，避免数据库实体直接透出敏感信息。 */
final class MaskUtils {
  private MaskUtils() {}

  /** 手机号保留前 3 后 4，中间打码。 */
  static String maskPhone(String phone) {
    if (phone == null || phone.length() < 7) {
      return phone;
    }
    return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
  }

  /** 税号保留前 4 后 4，中间打码。 */
  static String maskTaxNo(String taxNo) {
    if (taxNo == null || taxNo.length() < 8) {
      return taxNo;
    }
    return taxNo.substring(0, 4) + "****" + taxNo.substring(taxNo.length() - 4);
  }
}

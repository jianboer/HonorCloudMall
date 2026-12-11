package com.honorcloudmall.identity.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 身份 → 礼物关键词 / 文案 */
public final class BirthdayRelationCatalog {
  public record RelationProfile(String code, String label, String giftHint, List<String> keywords) {}

  private static final Map<String, RelationProfile> BY_CODE = Map.of(
      "MOTHER", new RelationProfile("MOTHER", "妈妈", "偏实用养生与心意礼盒", List.of("保温杯", "水果", "礼盒", "榨汁机")),
      "FATHER", new RelationProfile("FATHER", "爸爸", "偏舒适与实用数码", List.of("保温杯", "耳机", "办公椅", "键盘")),
      "PARTNER", new RelationProfile("PARTNER", "爱人", "偏仪式感与品质好物", List.of("礼盒", "耳机", "手机", "水果")),
      "FRIEND", new RelationProfile("FRIEND", "朋友", "偏轻松好送的小礼物", List.of("耳机", "保温杯", "礼盒")),
      "COLLEAGUE", new RelationProfile("COLLEAGUE", "同事", "偏办公场景体面之选", List.of("键盘", "办公椅", "保温杯", "耳机")),
      "CHILD", new RelationProfile("CHILD", "孩子", "偏学习娱乐与成长好物", List.of("平板", "耳机", "键盘")),
      "TEACHER", new RelationProfile("TEACHER", "老师", "偏得体心意与实用礼", List.of("保温杯", "礼盒", "水果")),
      "OTHER", new RelationProfile("OTHER", "重要的人", "通用心意好物", List.of("礼盒", "保温杯", "水果")));

  private BirthdayRelationCatalog() {}

  public static List<RelationProfile> all() {
    return List.of(
        BY_CODE.get("MOTHER"),
        BY_CODE.get("FATHER"),
        BY_CODE.get("PARTNER"),
        BY_CODE.get("FRIEND"),
        BY_CODE.get("COLLEAGUE"),
        BY_CODE.get("CHILD"),
        BY_CODE.get("TEACHER"),
        BY_CODE.get("OTHER"));
  }

  public static RelationProfile resolve(String relationType) {
    if (relationType == null || relationType.isBlank()) {
      return BY_CODE.get("OTHER");
    }
    String raw = relationType.trim();
    String upper = raw.toUpperCase(Locale.ROOT);
    if (BY_CODE.containsKey(upper)) {
      return BY_CODE.get(upper);
    }
    if (raw.contains("妈") || raw.contains("母亲")) {
      return BY_CODE.get("MOTHER");
    }
    if (raw.contains("爸") || raw.contains("父亲")) {
      return BY_CODE.get("FATHER");
    }
    if (raw.contains("老婆") || raw.contains("老公") || raw.contains("爱人") || raw.contains("女友") || raw.contains("男友") || raw.contains("伴侣")) {
      return BY_CODE.get("PARTNER");
    }
    if (raw.contains("同事") || raw.contains("领导") || raw.contains("上司")) {
      return BY_CODE.get("COLLEAGUE");
    }
    if (raw.contains("儿子") || raw.contains("女儿") || raw.contains("孩子") || raw.contains("宝宝")) {
      return BY_CODE.get("CHILD");
    }
    if (raw.contains("老师") || raw.contains("导师")) {
      return BY_CODE.get("TEACHER");
    }
    if (raw.contains("朋友") || raw.contains("闺蜜") || raw.contains("兄弟")) {
      return BY_CODE.get("FRIEND");
    }
    return BY_CODE.get("OTHER");
  }
}

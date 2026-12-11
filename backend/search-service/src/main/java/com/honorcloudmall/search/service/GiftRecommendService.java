package com.honorcloudmall.search.service;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.ProductAgentClient;
import com.honorcloudmall.search.client.dto.AgentSceneBundleWire;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.dto.GiftRecommendResponse;
import com.honorcloudmall.search.dto.GiftRecommendResponse.GiftBundleDto;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class GiftRecommendService {
  private static final Map<String, RelationGift> RELATIONS = Map.of(
      "MOTHER", new RelationGift("MOTHER", "妈妈", "实用养生与心意礼盒", List.of("保温杯", "水果", "礼盒", "榨汁机"), List.of("office")),
      "FATHER", new RelationGift("FATHER", "爸爸", "舒适与实用数码", List.of("保温杯", "耳机", "办公椅", "键盘"), List.of("office")),
      "PARTNER", new RelationGift("PARTNER", "爱人", "仪式感与品质好物", List.of("礼盒", "耳机", "手机", "水果"), List.of()),
      "FRIEND", new RelationGift("FRIEND", "朋友", "轻松好送的小礼物", List.of("耳机", "保温杯", "礼盒"), List.of()),
      "COLLEAGUE", new RelationGift("COLLEAGUE", "同事", "办公场景体面之选", List.of("键盘", "办公椅", "保温杯", "耳机"), List.of("office")),
      "CHILD", new RelationGift("CHILD", "孩子", "学习娱乐成长好物", List.of("平板", "耳机", "键盘"), List.of("office")),
      "TEACHER", new RelationGift("TEACHER", "老师", "得体心意与实用礼", List.of("保温杯", "礼盒", "水果"), List.of()),
      "OTHER", new RelationGift("OTHER", "重要的人", "通用心意好物", List.of("礼盒", "保温杯", "水果"), List.of()));

  private final ProductSearchService productSearchService;
  private final ProductAgentClient productAgentClient;

  public GiftRecommendService(ProductSearchService productSearchService, ProductAgentClient productAgentClient) {
    this.productSearchService = productSearchService;
    this.productAgentClient = productAgentClient;
  }

  public GiftRecommendResponse recommend(String relationType, int limit) {
    RelationGift rel = resolve(relationType);
    int size = Math.max(1, Math.min(limit, 12));
    Map<Long, SearchProductIndex> pool = new LinkedHashMap<>();
    for (String kw : rel.keywords()) {
      PageResult<SearchProductIndex> page = productSearchService.search(
          kw, null, null, null, null, null, 2, 1, 6);
      if (page.records() == null) {
        continue;
      }
      for (SearchProductIndex p : page.records()) {
        if (p.getProductId() != null) {
          pool.putIfAbsent(p.getProductId(), p);
        }
        if (pool.size() >= size) {
          break;
        }
      }
      if (pool.size() >= size) {
        break;
      }
    }
    List<SearchProductIndex> products = new ArrayList<>(pool.values()).stream().limit(size).toList();
    List<GiftBundleDto> bundles = loadBundles(rel);
    String explanation = "根据身份「" + rel.label() + "」推荐：" + rel.hint()
        + "。关键词：" + String.join("、", rel.keywords());
    return new GiftRecommendResponse(
        rel.code(), rel.label(), explanation, rel.keywords(), products, bundles);
  }

  private List<GiftBundleDto> loadBundles(RelationGift rel) {
    ApiResponse<List<AgentSceneBundleWire>> res = productAgentClient.sceneBundles();
    if (res == null || res.code() != 0 || res.data() == null) {
      return List.of();
    }
    Set<String> prefer = new LinkedHashSet<>(rel.bundleCodes());
    List<GiftBundleDto> out = new ArrayList<>();
    for (AgentSceneBundleWire b : res.data()) {
      boolean matchCode = b.getCode() != null && prefer.contains(b.getCode());
      boolean matchText = false;
      String text = ((b.getTitle() != null ? b.getTitle() : "") + " " + (b.getSubtitle() != null ? b.getSubtitle() : ""));
      for (String kw : rel.keywords()) {
        if (text.contains(kw)) {
          matchText = true;
          break;
        }
      }
      if (!matchCode && !matchText && out.isEmpty()) {
        if ("office".equalsIgnoreCase(b.getCode())
            && ("COLLEAGUE".equals(rel.code()) || "FATHER".equals(rel.code()) || "CHILD".equals(rel.code()))) {
          matchCode = true;
        }
      }
      if (matchCode || matchText) {
        out.add(new GiftBundleDto(
            b.getId(),
            b.getCode(),
            b.getTitle(),
            b.getSubtitle(),
            b.getBundlePrice(),
            "适合送给" + rel.label() + "的组合礼"));
      }
      if (out.size() >= 3) {
        break;
      }
    }
    if (out.isEmpty()) {
      for (AgentSceneBundleWire b : res.data()) {
        out.add(new GiftBundleDto(
            b.getId(), b.getCode(), b.getTitle(), b.getSubtitle(), b.getBundlePrice(),
            "可作组合心意礼"));
        if (out.size() >= 2) {
          break;
        }
      }
    }
    return out;
  }

  private static RelationGift resolve(String relationType) {
    if (relationType == null || relationType.isBlank()) {
      return RELATIONS.get("OTHER");
    }
    String upper = relationType.trim().toUpperCase(Locale.ROOT);
    if (RELATIONS.containsKey(upper)) {
      return RELATIONS.get(upper);
    }
    String raw = relationType.trim();
    if (raw.contains("妈")) return RELATIONS.get("MOTHER");
    if (raw.contains("爸")) return RELATIONS.get("FATHER");
    if (raw.contains("爱人") || raw.contains("老婆") || raw.contains("老公")) return RELATIONS.get("PARTNER");
    if (raw.contains("同事") || raw.contains("领导")) return RELATIONS.get("COLLEAGUE");
    if (raw.contains("孩子") || raw.contains("儿子") || raw.contains("女儿")) return RELATIONS.get("CHILD");
    if (raw.contains("老师")) return RELATIONS.get("TEACHER");
    if (raw.contains("朋友")) return RELATIONS.get("FRIEND");
    return RELATIONS.get("OTHER");
  }

  private record RelationGift(
      String code, String label, String hint, List<String> keywords, List<String> bundleCodes) {}
}

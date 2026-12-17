package com.honorcloudmall.search.service.impl;

import com.honorcloudmall.search.service.ProductSearchService;
import com.honorcloudmall.search.service.GiftRecommendService;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.ProductAgentClient;
import com.honorcloudmall.search.client.dto.AgentSceneBundleWire;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.dto.GiftRecommendResponse;
import com.honorcloudmall.search.dto.GiftRecommendResponse.GiftBundleDto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class GiftRecommendServiceImpl implements GiftRecommendService {
  private static final Map<String, String> BUNDLE_TITLE_FALLBACK = Map.of(
      "office", "办公效率套装",
      "care", "康养心意礼盒",
      "fruit", "鲜果礼遇组合",
      "digital", "数码陪伴礼盒");

  private static final Map<String, RelationGift> RELATIONS = Map.of(
      "MOTHER", new RelationGift("MOTHER", "妈妈", "实用养生与心意礼盒",
          List.of("保温杯", "水果", "礼盒", "榨汁机"), List.of("care", "fruit")),
      "FATHER", new RelationGift("FATHER", "爸爸", "舒适与实用数码",
          List.of("保温杯", "耳机", "办公椅", "键盘"), List.of("digital", "office")),
      "PARTNER", new RelationGift("PARTNER", "爱人", "仪式感与品质好物",
          List.of("礼盒", "耳机", "手机", "水果"), List.of("fruit", "digital")),
      "FRIEND", new RelationGift("FRIEND", "朋友", "轻松好送的小礼物",
          List.of("耳机", "保温杯", "礼盒"), List.of("digital", "care")),
      "COLLEAGUE", new RelationGift("COLLEAGUE", "同事", "办公场景体面之选",
          List.of("键盘", "办公椅", "保温杯", "耳机"), List.of("office", "digital")),
      "CHILD", new RelationGift("CHILD", "孩子", "学习娱乐成长好物",
          List.of("平板", "耳机", "键盘"), List.of("digital", "office")),
      "TEACHER", new RelationGift("TEACHER", "老师", "得体心意与实用礼",
          List.of("保温杯", "礼盒", "水果"), List.of("care", "fruit")),
      "OTHER", new RelationGift("OTHER", "重要的人", "通用心意好物",
          List.of("礼盒", "保温杯", "水果"), List.of("fruit", "care")));

  private final ProductSearchService productSearchService;
  private final ProductAgentClient productAgentClient;

  public GiftRecommendServiceImpl(ProductSearchService productSearchService, ProductAgentClient productAgentClient) {
    this.productSearchService = productSearchService;
    this.productAgentClient = productAgentClient;
  }

  @Override
  public GiftRecommendResponse recommend(String relationType, int limit) {
    return recommend(relationType, limit, null);
  }

  @Override
  public GiftRecommendResponse recommend(String relationType, int limit, BigDecimal maxBudget) {
    RelationGift rel = resolve(relationType);
    int size = Math.max(1, Math.min(limit, 12));
    Map<Long, SearchProductIndex> pool = new LinkedHashMap<>();
    for (String kw : rel.keywords()) {
      PageResult<SearchProductIndex> page = productSearchService.search(
          kw, null, null, null, null, null, 2, 1, 8);
      if (page.records() == null) {
        continue;
      }
      for (SearchProductIndex p : page.records()) {
        if (p.getProductId() == null) {
          continue;
        }
        if (maxBudget != null && p.getMinPrice() != null && p.getMinPrice().compareTo(maxBudget) > 0) {
          continue;
        }
        pool.putIfAbsent(p.getProductId(), p);
        if (pool.size() >= size) {
          break;
        }
      }
      if (pool.size() >= size) {
        break;
      }
    }
    List<SearchProductIndex> products = new ArrayList<>(pool.values()).stream().limit(size).toList();
    List<GiftBundleDto> bundles = loadBundles(rel, products, maxBudget);
    String explanation = "根据身份「" + rel.label() + "」推荐：" + rel.hint()
        + "。关键词：" + String.join("、", rel.keywords());
    if (maxBudget != null) {
      explanation += "。预算上限 ¥" + maxBudget.stripTrailingZeros().toPlainString();
    }
    return new GiftRecommendResponse(
        rel.code(), rel.label(), explanation, rel.keywords(), products, bundles);
  }

  private List<GiftBundleDto> loadBundles(
      RelationGift rel, List<SearchProductIndex> products, BigDecimal maxBudget) {
    ApiResponse<List<AgentSceneBundleWire>> res = productAgentClient.sceneBundles();
    List<AgentSceneBundleWire> all = (res != null && res.code() == 0 && res.data() != null)
        ? res.data()
        : List.of();
    Set<String> prefer = new LinkedHashSet<>(rel.bundleCodes());
    Map<String, AgentSceneBundleWire> byCode = new LinkedHashMap<>();
    for (AgentSceneBundleWire b : all) {
      if (b.getCode() != null) {
        byCode.put(b.getCode().toLowerCase(Locale.ROOT), b);
      }
    }

    List<GiftBundleDto> out = new ArrayList<>();
    for (String code : prefer) {
      AgentSceneBundleWire b = byCode.get(code.toLowerCase(Locale.ROOT));
      if (b == null || overBudget(b.getBundlePrice(), maxBudget)) {
        continue;
      }
      out.add(toGiftBundle(b, rel));
      if (out.size() >= 3) {
        break;
      }
    }

    if (out.isEmpty()) {
      for (AgentSceneBundleWire b : all) {
        if (overBudget(b.getBundlePrice(), maxBudget)) {
          continue;
        }
        String text = safe(b.getTitle()) + " " + safe(b.getSubtitle()) + " " + safe(b.getCode());
        boolean hit = false;
        for (String kw : rel.keywords()) {
          if (text.contains(kw)) {
            hit = true;
            break;
          }
        }
        if (hit) {
          out.add(toGiftBundle(b, rel));
        }
        if (out.size() >= 2) {
          break;
        }
      }
    }

    if (out.isEmpty()) {
      GiftBundleDto syn = syntheticBundle(rel, products, maxBudget);
      if (syn != null) {
        out.add(syn);
      }
    }
    return out;
  }

  private static boolean overBudget(BigDecimal price, BigDecimal maxBudget) {
    return maxBudget != null && price != null && price.compareTo(maxBudget) > 0;
  }

  private GiftBundleDto toGiftBundle(AgentSceneBundleWire b, RelationGift rel) {
    return new GiftBundleDto(
        b.getId(),
        b.getCode(),
        displayTitle(b.getCode(), b.getTitle(), rel),
        displaySubtitle(b.getSubtitle(), rel),
        b.getBundlePrice(),
        "适合送给" + rel.label() + "的组合礼");
  }

  private static GiftBundleDto syntheticBundle(
      RelationGift rel, List<SearchProductIndex> products, BigDecimal maxBudget) {
    BigDecimal price = BigDecimal.ZERO;
    List<String> names = new ArrayList<>();
    for (SearchProductIndex p : products) {
      if (names.size() >= 3) {
        break;
      }
      if (p.getName() != null && !p.getName().isBlank()) {
        names.add(p.getName());
      }
      if (p.getMinPrice() != null) {
        price = price.add(p.getMinPrice());
      }
    }
    String subtitle = names.isEmpty()
        ? String.join("+", rel.keywords().stream().limit(3).toList())
        : String.join(" + ", names);
    if (price.compareTo(BigDecimal.ZERO) <= 0) {
      price = new BigDecimal("199.00");
    }
    if (maxBudget != null && price.compareTo(maxBudget) > 0) {
      price = maxBudget;
    }
    if (maxBudget != null && price.compareTo(BigDecimal.ZERO) <= 0) {
      return null;
    }
    return new GiftBundleDto(
        null,
        "gift-" + rel.code().toLowerCase(Locale.ROOT),
        rel.label() + "心意礼物组合",
        subtitle,
        price,
        "适合送给" + rel.label() + "的组合礼");
  }

  private static String displayTitle(String code, String title, RelationGift rel) {
    if (!isGarbled(title)) {
      return title.trim();
    }
    if (code != null) {
      String fallback = BUNDLE_TITLE_FALLBACK.get(code.toLowerCase(Locale.ROOT));
      if (fallback != null) {
        return fallback;
      }
    }
    return rel.label() + "心意礼物组合";
  }

  private static String displaySubtitle(String subtitle, RelationGift rel) {
    if (!isGarbled(subtitle)) {
      return subtitle == null ? rel.hint() : subtitle.trim();
    }
    return rel.hint();
  }

  /** 识别 ????? / 替换字符等乱码标题 */
  static boolean isGarbled(String s) {
    if (s == null || s.isBlank()) {
      return true;
    }
    String t = s.trim();
    long bad = t.chars().filter(c -> c == '?' || c == '\uFFFD' || c == '\u00A0').count();
    if (bad >= 3 && bad * 2 >= t.length()) {
      return true;
    }
    // 几乎没有中日韩字符，却有不少问号
    boolean hasCjk = t.codePoints().anyMatch(cp ->
        (cp >= 0x4E00 && cp <= 0x9FFF) || (cp >= 0x3400 && cp <= 0x4DBF));
    return !hasCjk && bad > 0;
  }

  private static String safe(String s) {
    return s == null ? "" : s;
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

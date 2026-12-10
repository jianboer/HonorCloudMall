package com.honorcloudmall.search.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class RuleBasedShoppingParser {
  private static final Pattern PRICE_LE = Pattern.compile("(\\d+)\\s*(以内|以下|之内|块|元)");

  public Map<String, Object> parse(String query) {
    String q = query == null ? "" : query.trim();
    Map<String, Object> out = new HashMap<>();
    Matcher m = PRICE_LE.matcher(q);
    if (m.find()) {
      out.put("maxPrice", new BigDecimal(m.group(1)));
    }
    if (q.contains("拍照") || q.contains("影像") || q.contains("相机")) {
      out.put("keyword", "Magic 手机");
      out.put("sort", 2);
    } else if (q.contains("游戏") || q.contains("电竞") || q.contains("性能")) {
      out.put("keyword", "Magic");
      out.put("sort", 2);
    } else if (q.contains("平板") || q.contains("学习")) {
      out.put("keyword", "平板");
    } else if (q.contains("耳机")) {
      out.put("keyword", "耳机");
    } else if (!q.isBlank()) {
      out.put("keyword", q.length() > 12 ? q.substring(0, 12) : q);
    }
    if (!out.containsKey("sort")) {
      out.put("sort", 0);
    }
    return out;
  }
}
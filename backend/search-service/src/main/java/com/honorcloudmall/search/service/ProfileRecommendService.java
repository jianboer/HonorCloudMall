package com.honorcloudmall.search.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.ProductRecommendClient;
import com.honorcloudmall.search.client.TradeRecommendClient;
import com.honorcloudmall.search.client.dto.RemoteOrderItemWire;
import com.honorcloudmall.search.client.dto.RemoteProductWire;
import com.honorcloudmall.search.domain.InterestTagRelation;
import com.honorcloudmall.search.domain.ProductCooccurrence;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.domain.UserInterestTag;
import com.honorcloudmall.search.dto.CheckoutRelatedItemDto;
import com.honorcloudmall.search.dto.CheckoutRelatedResponse;
import com.honorcloudmall.search.dto.RecommendForYouResponse;
import com.honorcloudmall.search.dto.RecommendItemDto;
import com.honorcloudmall.search.mapper.InterestTagRelationMapper;
import com.honorcloudmall.search.mapper.ProductCooccurrenceMapper;
import com.honorcloudmall.search.mapper.SearchProductIndexMapper;
import com.honorcloudmall.search.mapper.UserInterestTagMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户画像关联推荐：足迹/订单 → 兴趣标签 → 关联标签 + 订单共现 → 本类/关联召回混排。
 */
@Service
public class ProfileRecommendService {
  private static final List<String> VOCAB = List.of(
      "苹果", "水果", "榨汁机", "水果刀", "手机", "耳机", "平板", "键盘",
      "保温杯", "电饭煲", "四件套", "办公椅", "礼盒", "原汁机", "厨房");

  private final UserInterestTagMapper userInterestTagMapper;
  private final InterestTagRelationMapper interestTagRelationMapper;
  private final ProductCooccurrenceMapper productCooccurrenceMapper;
  private final SearchProductIndexMapper indexMapper;
  private final ProductSearchService productSearchService;
  private final ProductRecommendClient productRecommendClient;
  private final TradeRecommendClient tradeRecommendClient;

  public ProfileRecommendService(
      UserInterestTagMapper userInterestTagMapper,
      InterestTagRelationMapper interestTagRelationMapper,
      ProductCooccurrenceMapper productCooccurrenceMapper,
      SearchProductIndexMapper indexMapper,
      ProductSearchService productSearchService,
      ProductRecommendClient productRecommendClient,
      TradeRecommendClient tradeRecommendClient) {
    this.userInterestTagMapper = userInterestTagMapper;
    this.interestTagRelationMapper = interestTagRelationMapper;
    this.productCooccurrenceMapper = productCooccurrenceMapper;
    this.indexMapper = indexMapper;
    this.productSearchService = productSearchService;
    this.productRecommendClient = productRecommendClient;
    this.tradeRecommendClient = tradeRecommendClient;
  }

  public RecommendForYouResponse recommendForYou(Long userId, int limit) {
    int size = Math.max(1, Math.min(limit, 24));
    if (userId == null) {
      return hotFallback("登录后可基于浏览与购买生成个性化关联推荐。", size);
    }
    refreshProfile(userId);
    refreshCooccurrenceQuietly();

    List<UserInterestTag> tags = userInterestTagMapper.selectList(new LambdaQueryWrapper<UserInterestTag>()
        .eq(UserInterestTag::getUserId, userId)
        .orderByDesc(UserInterestTag::getScore)
        .last("LIMIT 12"));
    if (tags.isEmpty()) {
      return hotFallback("暂无足够行为数据，先为你推荐热销好物。浏览或购买后会生成关联推荐。", size);
    }

    List<String> profileTags = tags.stream().map(UserInterestTag::getTag).toList();
    Map<String, Double> interestScore = new HashMap<>();
    for (UserInterestTag t : tags) {
      interestScore.put(t.getTag(), t.getScore() != null ? t.getScore() : 0);
    }

    Map<String, Double> relatedStrength = new LinkedHashMap<>();
    for (String tag : profileTags) {
      List<InterestTagRelation> rels = interestTagRelationMapper.selectList(
          new LambdaQueryWrapper<InterestTagRelation>().eq(InterestTagRelation::getSourceTag, tag));
      for (InterestTagRelation rel : rels) {
        double base = interestScore.getOrDefault(tag, 1.0);
        double strength = rel.getStrength() != null ? rel.getStrength() : 1.0;
        relatedStrength.merge(rel.getRelatedTag(), base * strength, Math::max);
      }
    }
    List<String> relatedTags = relatedStrength.entrySet().stream()
        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
        .map(Map.Entry::getKey)
        .filter(t -> !interestScore.containsKey(t))
        .limit(8)
        .toList();

    Set<Long> exclude = seedProductIds(userId);
    Map<Long, ScoredItem> pool = new LinkedHashMap<>();

    int sameQuota = Math.max(1, (int) Math.ceil(size * 0.5));
    int relatedQuota = Math.max(1, size - sameQuota);

    for (String tag : profileTags) {
      recallByKeyword(tag, "SAME", "因为你对「" + tag + "」感兴趣", interestScore.getOrDefault(tag, 1.0), pool, exclude, sameQuota + 4);
    }
    for (String tag : relatedTags) {
      double boost = relatedStrength.getOrDefault(tag, 1.0);
      String reason = "根据你的兴趣扩展，推荐与「" + tag + "」相关的配套好物";
      recallByKeyword(tag, "RELATED", reason, boost, pool, exclude, relatedQuota + 4);
    }

    recallByCooccurrence(exclude, pool, relatedQuota + 2);

    List<RecommendItemDto> ranked = pool.values().stream()
        .sorted(Comparator.comparingDouble(ScoredItem::score).reversed())
        .limit(size)
        .map(ScoredItem::toDto)
        .toList();

    if (ranked.isEmpty()) {
      return hotFallback("画像召回为空，暂时展示热销商品。", size);
    }

    String top = profileTags.get(0);
    String relatedHint = relatedTags.isEmpty() ? "同类好物" : String.join("、", relatedTags.stream().limit(3).toList());
    String explanation = "根据你最近对「" + top + "」等兴趣，混排了本类与关联商品（如 " + relatedHint + "）。";
    return new RecommendForYouResponse(profileTags, relatedTags, explanation, ranked);
  }

  /**
   * 结算页强相关推荐：基于购物车已选 SKU，只召回关联标签/共现配套，并附带默认可加购 skuId。
   */
  public CheckoutRelatedResponse recommendForCheckout(List<Long> cartSkuIds, int limit) {
    int size = Math.max(1, Math.min(limit, 12));
    if (cartSkuIds == null || cartSkuIds.isEmpty()) {
      return new CheckoutRelatedResponse(List.of(), List.of(), "请先勾选结算商品", List.of());
    }
    refreshCooccurrenceQuietly();

    Map<Long, Map<String, Object>> skuMeta = resolveSkuMeta(cartSkuIds);
    Set<Long> seedProducts = new LinkedHashSet<>();
    Map<String, Double> seedTagScore = new LinkedHashMap<>();
    for (Long skuId : cartSkuIds) {
      Map<String, Object> meta = skuMeta.get(skuId);
      if (meta == null) {
        continue;
      }
      Object pid = meta.get("productId");
      if (pid != null) {
        seedProducts.add(Long.valueOf(pid.toString()));
      }
      String text = joinText(
          meta.get("name") != null ? meta.get("name").toString() : null,
          meta.get("subtitle") != null ? meta.get("subtitle").toString() : null);
      Map<String, Double> tmp = new HashMap<>();
      Map<String, String> types = new HashMap<>();
      accumulateFromText(tmp, types, text, 1.0);
      tmp.forEach((tag, score) -> seedTagScore.merge(tag, score, Double::sum));
    }

    List<String> seedTags = seedTagScore.entrySet().stream()
        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
        .map(Map.Entry::getKey)
        .limit(8)
        .toList();

    Map<String, Double> relatedStrength = new LinkedHashMap<>();
    for (String tag : seedTags) {
      List<InterestTagRelation> rels = interestTagRelationMapper.selectList(
          new LambdaQueryWrapper<InterestTagRelation>().eq(InterestTagRelation::getSourceTag, tag));
      for (InterestTagRelation rel : rels) {
        if (seedTagScore.containsKey(rel.getRelatedTag())) {
          continue;
        }
        double strength = rel.getStrength() != null ? rel.getStrength() : 1.0;
        relatedStrength.merge(
            rel.getRelatedTag(),
            seedTagScore.getOrDefault(tag, 1.0) * strength,
            Math::max);
      }
    }
    List<String> relatedTags = relatedStrength.entrySet().stream()
        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
        .map(Map.Entry::getKey)
        .limit(8)
        .toList();

    Map<Long, ScoredItem> pool = new LinkedHashMap<>();
    Set<Long> exclude = new LinkedHashSet<>(seedProducts);
    for (String tag : relatedTags) {
      double boost = relatedStrength.getOrDefault(tag, 1.0);
      recallByKeyword(
          tag,
          "RELATED",
          "与结算商品强相关：「" + tag + "」配套",
          boost * 1.2,
          pool,
          exclude,
          size + 4);
    }
    recallByCooccurrence(seedProducts, pool, size + 2);

    List<ScoredItem> ranked = pool.values().stream()
        .sorted(Comparator.comparingDouble(ScoredItem::score).reversed())
        .limit(size)
        .toList();
    if (ranked.isEmpty()) {
      return new CheckoutRelatedResponse(
          seedTags,
          relatedTags,
          seedTags.isEmpty()
              ? "暂未识别出可关联的兴趣标签，逛逛热销商品吧。"
              : "暂无匹配到强相关配套商品。",
          List.of());
    }

    List<Long> productIds = ranked.stream().map(s -> s.product().getProductId()).toList();
    Map<Long, Map<String, Object>> defaultSkus = resolveDefaultSkus(productIds);
    List<CheckoutRelatedItemDto> items = new ArrayList<>();
    for (ScoredItem scored : ranked) {
      Long productId = scored.product().getProductId();
      Map<String, Object> sku = defaultSkus.get(productId);
      if (sku == null || sku.get("skuId") == null) {
        continue;
      }
      items.add(new CheckoutRelatedItemDto(
          productId,
          Long.valueOf(sku.get("skuId").toString()),
          sku.get("skuName") != null ? sku.get("skuName").toString() : "",
          scored.product().getName(),
          scored.product().getCoverUrl(),
          toBigDecimal(sku.get("price"), scored.product().getMinPrice()),
          scored.reason(),
          scored.channel(),
          round2(scored.score())));
    }

    String tip = relatedTags.isEmpty()
        ? "根据结算商品共现为你推荐配套好物，可一键加购。"
        : "根据「" + String.join("、", seedTags.stream().limit(2).toList())
            + "」关联推荐「" + String.join("、", relatedTags.stream().limit(3).toList())
            + "」，可一键加购到购物车。";
    return new CheckoutRelatedResponse(seedTags, relatedTags, tip, items);
  }

  private Map<Long, Map<String, Object>> resolveDefaultSkus(List<Long> productIds) {
    if (productIds == null || productIds.isEmpty()) {
      return Map.of();
    }
    ApiResponse<List<Map<String, Object>>> res =
        productRecommendClient.defaultSkus(Map.of("productIds", productIds));
    Map<Long, Map<String, Object>> out = new HashMap<>();
    for (Map<String, Object> row : safeList(res)) {
      Object pid = row.get("productId");
      if (pid != null) {
        out.put(Long.valueOf(pid.toString()), row);
      }
    }
    return out;
  }

  @Transactional
  public void refreshProfile(Long userId) {
    if (userId == null) {
      return;
    }
    Map<String, Double> scores = new HashMap<>();
    Map<String, String> types = new HashMap<>();

    List<RemoteProductWire> footprints = safeList(productRecommendClient.footprints(userId, 30));
    int idx = 0;
    for (RemoteProductWire p : footprints) {
      double weight = Math.max(0.4, 1.0 - idx * 0.03);
      accumulateFromText(scores, types, joinText(p.getName(), p.getSubtitle()), weight);
      idx++;
    }

    List<RemoteOrderItemWire> purchased = safeList(tradeRecommendClient.purchasedItems(userId, 30));
    List<Long> skuIds = purchased.stream().map(RemoteOrderItemWire::getSkuId).filter(Objects::nonNull).distinct().toList();
    Map<Long, Map<String, Object>> skuMeta = resolveSkuMeta(skuIds);
    for (RemoteOrderItemWire item : purchased) {
      Map<String, Object> meta = skuMeta.get(item.getSkuId());
      String text = meta != null && meta.get("name") != null
          ? String.valueOf(meta.get("name"))
          : (item.getProductName() != null ? item.getProductName() : "");
      if (meta != null && meta.get("subtitle") != null) {
        text = text + " " + meta.get("subtitle");
      }
      accumulateFromText(scores, types, text, 5.0);
    }

    userInterestTagMapper.delete(new LambdaQueryWrapper<UserInterestTag>().eq(UserInterestTag::getUserId, userId));
    LocalDateTime now = LocalDateTime.now();
    scores.entrySet().stream()
        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
        .limit(20)
        .forEach(e -> {
          UserInterestTag row = new UserInterestTag();
          row.setUserId(userId);
          row.setTag(e.getKey());
          row.setTagType(types.getOrDefault(e.getKey(), "keyword"));
          row.setScore(round2(e.getValue()));
          row.setUpdatedAt(now);
          userInterestTagMapper.insert(row);
        });
  }

  public void refreshCooccurrenceQuietly() {
    try {
      refreshCooccurrence();
    } catch (Exception ignored) {
      // 共现挖掘失败不影响主推荐
    }
  }

  @Transactional
  public int refreshCooccurrence() {
    List<List<Long>> baskets = safeList(tradeRecommendClient.orderBaskets(80));
    if (baskets.isEmpty()) {
      return 0;
    }
    Set<Long> allSku = new HashSet<>();
    for (List<Long> b : baskets) {
      allSku.addAll(b);
    }
    Map<Long, Long> skuToProduct = new HashMap<>();
    Map<Long, Map<String, Object>> meta = resolveSkuMeta(new ArrayList<>(allSku));
    for (Map.Entry<Long, Map<String, Object>> e : meta.entrySet()) {
      Object pid = e.getValue().get("productId");
      if (pid != null) {
        skuToProduct.put(e.getKey(), Long.valueOf(pid.toString()));
      }
    }

    Map<String, Integer> pairHits = new HashMap<>();
    for (List<Long> basket : baskets) {
      Set<Long> products = basket.stream()
          .map(skuToProduct::get)
          .filter(Objects::nonNull)
          .collect(Collectors.toCollection(LinkedHashSet::new));
      List<Long> ids = new ArrayList<>(products);
      for (int i = 0; i < ids.size(); i++) {
        for (int j = i + 1; j < ids.size(); j++) {
          long a = Math.min(ids.get(i), ids.get(j));
          long b = Math.max(ids.get(i), ids.get(j));
          pairHits.merge(a + ":" + b, 1, Integer::sum);
        }
      }
    }

    int upserted = 0;
    LocalDateTime now = LocalDateTime.now();
    for (Map.Entry<String, Integer> e : pairHits.entrySet()) {
      String[] parts = e.getKey().split(":");
      Long a = Long.valueOf(parts[0]);
      Long b = Long.valueOf(parts[1]);
      ProductCooccurrence existing = productCooccurrenceMapper.selectOne(
          new LambdaQueryWrapper<ProductCooccurrence>()
              .eq(ProductCooccurrence::getProductIdA, a)
              .eq(ProductCooccurrence::getProductIdB, b));
      if (existing == null) {
        ProductCooccurrence row = new ProductCooccurrence();
        row.setProductIdA(a);
        row.setProductIdB(b);
        row.setHitCount(e.getValue());
        row.setUpdatedAt(now);
        productCooccurrenceMapper.insert(row);
      } else {
        existing.setHitCount(Math.max(existing.getHitCount() != null ? existing.getHitCount() : 0, e.getValue()));
        existing.setUpdatedAt(now);
        productCooccurrenceMapper.update(
            existing,
            new LambdaQueryWrapper<ProductCooccurrence>()
                .eq(ProductCooccurrence::getProductIdA, a)
                .eq(ProductCooccurrence::getProductIdB, b));
      }
      upserted++;
    }
    return upserted;
  }

  private void recallByKeyword(
      String keyword,
      String channel,
      String reason,
      double interestBoost,
      Map<Long, ScoredItem> pool,
      Set<Long> exclude,
      int maxAdd) {
    if (keyword == null || keyword.isBlank() || maxAdd <= 0) {
      return;
    }
    PageResult<SearchProductIndex> page = productSearchService.search(
        keyword, null, null, null, null, null, 2, 1, Math.max(6, maxAdd));
    if (page.records() == null) {
      return;
    }
    int added = 0;
    Map<Long, Integer> categoryCount = new HashMap<>();
    for (SearchProductIndex p : page.records()) {
      if (p.getProductId() == null || exclude.contains(p.getProductId())) {
        continue;
      }
      long cat = p.getCategoryId() != null ? p.getCategoryId() : 0L;
      if (categoryCount.getOrDefault(cat, 0) >= 2) {
        continue;
      }
      double sales = p.getSalesCount() != null ? Math.log1p(p.getSalesCount()) : 0;
      double score = interestBoost * (1.0 + sales * 0.15);
      if ("RELATED".equals(channel)) {
        score *= 1.05;
      }
      mergePool(pool, p, score, reason, channel);
      categoryCount.merge(cat, 1, Integer::sum);
      added++;
      if (added >= maxAdd) {
        break;
      }
    }
  }

  private void recallByCooccurrence(Set<Long> seeds, Map<Long, ScoredItem> pool, int maxAdd) {
    if (seeds.isEmpty() || maxAdd <= 0) {
      return;
    }
    int added = 0;
    for (Long seed : seeds) {
      List<ProductCooccurrence> rows = productCooccurrenceMapper.selectList(
          new LambdaQueryWrapper<ProductCooccurrence>()
              .and(w -> w.eq(ProductCooccurrence::getProductIdA, seed)
                  .or()
                  .eq(ProductCooccurrence::getProductIdB, seed))
              .orderByDesc(ProductCooccurrence::getHitCount)
              .last("LIMIT 6"));
      for (ProductCooccurrence row : rows) {
        Long other = Objects.equals(row.getProductIdA(), seed) ? row.getProductIdB() : row.getProductIdA();
        if (other == null || seeds.contains(other) || pool.containsKey(other)) {
          continue;
        }
        SearchProductIndex p = indexMapper.selectById(other);
        if (p == null) {
          continue;
        }
        int hits = row.getHitCount() != null ? row.getHitCount() : 1;
        double score = 2.0 + Math.log1p(hits);
        mergePool(pool, p, score, "买过类似商品的人也常一起买", "COOCCUR");
        added++;
        if (added >= maxAdd) {
          return;
        }
      }
    }
  }

  private void mergePool(
      Map<Long, ScoredItem> pool, SearchProductIndex p, double score, String reason, String channel) {
    ScoredItem existing = pool.get(p.getProductId());
    if (existing == null || score > existing.score()) {
      pool.put(p.getProductId(), new ScoredItem(p, score, reason, channel));
    }
  }

  private Set<Long> seedProductIds(Long userId) {
    Set<Long> ids = new LinkedHashSet<>();
    for (RemoteProductWire p : safeList(productRecommendClient.footprints(userId, 20))) {
      if (p.getId() != null) {
        ids.add(p.getId());
      }
    }
    List<RemoteOrderItemWire> purchased = safeList(tradeRecommendClient.purchasedItems(userId, 20));
    List<Long> skuIds = purchased.stream().map(RemoteOrderItemWire::getSkuId).filter(Objects::nonNull).toList();
    for (Map<String, Object> meta : resolveSkuMeta(skuIds).values()) {
      Object pid = meta.get("productId");
      if (pid != null) {
        ids.add(Long.valueOf(pid.toString()));
      }
    }
    return ids;
  }

  private Map<Long, Map<String, Object>> resolveSkuMeta(List<Long> skuIds) {
    if (skuIds == null || skuIds.isEmpty()) {
      return Map.of();
    }
    ApiResponse<List<Map<String, Object>>> res =
        productRecommendClient.resolveSkus(Map.of("skuIds", skuIds));
    List<Map<String, Object>> list = safeList(res);
    Map<Long, Map<String, Object>> out = new HashMap<>();
    for (Map<String, Object> row : list) {
      Object skuId = row.get("skuId");
      if (skuId != null) {
        out.put(Long.valueOf(skuId.toString()), row);
      }
    }
    return out;
  }

  private RecommendForYouResponse hotFallback(String explanation, int size) {
    PageResult<SearchProductIndex> page = productSearchService.search(
        null, null, null, null, null, null, 2, 1, size);
    List<RecommendItemDto> items = new ArrayList<>();
    if (page.records() != null) {
      for (SearchProductIndex p : page.records()) {
        items.add(new RecommendItemDto(
            p.getProductId(),
            p.getName(),
            p.getSubtitle(),
            p.getMinPrice(),
            p.getSalesCount(),
            p.getCoverUrl(),
            "热销推荐",
            "HOT",
            p.getSalesCount() != null ? p.getSalesCount() : 0));
      }
    }
    return new RecommendForYouResponse(List.of(), List.of(), explanation, items);
  }

  private static void accumulateFromText(
      Map<String, Double> scores, Map<String, String> types, String text, double weight) {
    if (text == null || text.isBlank()) {
      return;
    }
    for (String vocab : VOCAB) {
      if (text.contains(vocab)) {
        scores.merge(vocab, weight, Double::sum);
        types.putIfAbsent(vocab, "keyword");
      }
    }
  }

  private static String joinText(String a, String b) {
    StringBuilder sb = new StringBuilder();
    if (a != null) {
      sb.append(a);
    }
    if (b != null) {
      if (!sb.isEmpty()) {
        sb.append(' ');
      }
      sb.append(b);
    }
    return sb.toString();
  }

  private static double round2(double v) {
    return Math.round(v * 100.0) / 100.0;
  }

  private static BigDecimal toBigDecimal(Object v, BigDecimal fallback) {
    if (v == null) {
      return fallback;
    }
    if (v instanceof BigDecimal bd) {
      return bd;
    }
    if (v instanceof Number n) {
      return BigDecimal.valueOf(n.doubleValue());
    }
    try {
      return new BigDecimal(v.toString());
    } catch (NumberFormatException ex) {
      return fallback;
    }
  }

  private static <T> List<T> safeList(ApiResponse<List<T>> res) {
    if (res == null || res.code() != 0 || res.data() == null) {
      return List.of();
    }
    return res.data();
  }

  private record ScoredItem(SearchProductIndex product, double score, String reason, String channel) {
    RecommendItemDto toDto() {
      return new RecommendItemDto(
          product.getProductId(),
          product.getName(),
          product.getSubtitle(),
          product.getMinPrice(),
          product.getSalesCount(),
          product.getCoverUrl(),
          reason,
          channel,
          round2(score));
    }
  }
}

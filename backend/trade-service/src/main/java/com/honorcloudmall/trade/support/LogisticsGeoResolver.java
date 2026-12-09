package com.honorcloudmall.trade.support;

import java.util.Map;

/** 根据收货地址文本解析目的地经纬度（内置城市表，非第三方物流 API） */
public final class LogisticsGeoResolver {
  private static final Map<String, double[]> CITY_COORDS = Map.ofEntries(
      Map.entry("北京", new double[] {39.9042, 116.4074}),
      Map.entry("上海", new double[] {31.2304, 121.4737}),
      Map.entry("广州", new double[] {23.1291, 113.2644}),
      Map.entry("深圳", new double[] {22.5431, 114.0579}),
      Map.entry("杭州", new double[] {30.2741, 120.1551}),
      Map.entry("成都", new double[] {30.5728, 104.0668}),
      Map.entry("武汉", new double[] {30.5928, 114.3055}),
      Map.entry("西安", new double[] {34.3416, 108.9398}),
      Map.entry("南京", new double[] {32.0603, 118.7969}),
      Map.entry("郑州", new double[] {34.7466, 113.6253}),
      Map.entry("重庆", new double[] {29.563, 106.5516}),
      Map.entry("天津", new double[] {39.3434, 117.3616}),
      Map.entry("苏州", new double[] {31.2989, 120.5853}),
      Map.entry("长沙", new double[] {28.2282, 112.9388}),
      Map.entry("沈阳", new double[] {41.8057, 123.4315}));

  private LogisticsGeoResolver() {}

  public static double[] destination(String receiverAddress) {
    if (receiverAddress != null) {
      for (Map.Entry<String, double[]> e : CITY_COORDS.entrySet()) {
        if (receiverAddress.contains(e.getKey())) {
          return e.getValue();
        }
      }
    }
    return new double[] {31.2304, 121.4737};
  }

  public static double[] origin() {
    return new double[] {39.9042, 116.4074};
  }

  public static double[] hub(double[] origin, double[] dest) {
    return new double[] {
      (origin[0] + dest[0]) / 2.0,
      (origin[1] + dest[1]) / 2.0
    };
  }
}
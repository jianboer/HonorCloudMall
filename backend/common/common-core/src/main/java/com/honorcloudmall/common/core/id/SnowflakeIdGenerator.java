package com.honorcloudmall.common.core.id;

import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Snowflake ID。worker/datacenter 从环境变量或主机标识派生，避免多实例撞号。
 */
public final class SnowflakeIdGenerator {
  private static final long EPOCH = 1_704_067_200_000L;
  private static final long WORKER_ID = resolveWorkerId();
  private static final long DATACENTER_ID = resolveDatacenterId();
  private static long sequence = 0L;
  private static long lastTimestamp = -1L;

  private SnowflakeIdGenerator() {}

  public static synchronized long nextId() {
    long timestamp = System.currentTimeMillis();
    if (timestamp < lastTimestamp) {
      throw new IllegalStateException(
          "Clock moved backwards. Refusing to generate id for "
              + (lastTimestamp - timestamp)
              + "ms (last="
              + lastTimestamp
              + ", now="
              + timestamp
              + ")");
    }
    if (timestamp == lastTimestamp) {
      sequence = (sequence + 1) & 4095L;
      if (sequence == 0) {
        timestamp = waitNextMillis(lastTimestamp);
      }
    } else {
      sequence = 0L;
    }
    lastTimestamp = timestamp;
    return ((timestamp - EPOCH) << 22)
        | (DATACENTER_ID << 17)
        | (WORKER_ID << 12)
        | sequence;
  }

  public static String nextOrderNo() {
    return "O" + nextId();
  }

  static long workerId() {
    return WORKER_ID;
  }

  static long datacenterId() {
    return DATACENTER_ID;
  }

  private static long waitNextMillis(long last) {
    long ts = System.currentTimeMillis();
    while (ts <= last) {
      ts = System.currentTimeMillis();
    }
    return ts;
  }

  private static long resolveWorkerId() {
    Long fromEnv = parseEnvLong("SNOWFLAKE_WORKER_ID");
    if (fromEnv != null) {
      return fromEnv & 31L;
    }
    return hashTo5Bits(hostIdentity() + ":worker");
  }

  private static long resolveDatacenterId() {
    Long fromEnv = parseEnvLong("SNOWFLAKE_DATACENTER_ID");
    if (fromEnv != null) {
      return fromEnv & 31L;
    }
    return hashTo5Bits(hostIdentity() + ":dc");
  }

  private static Long parseEnvLong(String name) {
    String raw = System.getenv(name);
    if (raw == null || raw.isBlank()) {
      return null;
    }
    try {
      return Long.parseLong(raw.trim());
    } catch (NumberFormatException ex) {
      throw new IllegalStateException(name + " must be an integer, got: " + raw);
    }
  }

  private static String hostIdentity() {
    try {
      InetAddress local = InetAddress.getLocalHost();
      String host = local.getHostName();
      String ip = local.getHostAddress();
      if (host != null && !host.isBlank()) {
        return host + "/" + ip;
      }
      return ip != null ? ip : "unknown";
    } catch (Exception ex) {
      return "fallback-" + ThreadLocalRandom.current().nextInt(1_000_000);
    }
  }

  private static long hashTo5Bits(String seed) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-256");
      byte[] digest = md.digest(seed.getBytes(StandardCharsets.UTF_8));
      int value = ((digest[0] & 0xff) << 8) | (digest[1] & 0xff);
      return value & 31L;
    } catch (Exception ex) {
      return Math.floorMod(seed.hashCode(), 32);
    }
  }
}

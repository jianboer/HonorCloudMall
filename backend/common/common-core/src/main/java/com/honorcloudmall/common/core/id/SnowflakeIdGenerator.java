package com.honorcloudmall.common.core.id;

import java.net.InetAddress;
import java.net.UnknownHostException;

public final class SnowflakeIdGenerator {
  private static final long EPOCH = 1_704_067_200_000L;
  private static final long WORKER_ID_BITS = 5L;
  private static final long DATACENTER_ID_BITS = 5L;
  private static final long SEQUENCE_BITS = 12L;
  private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
  private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);
  private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

  private static final long WORKER_ID = resolveId("SNOWFLAKE_WORKER_ID", MAX_WORKER_ID, true);
  private static final long DATACENTER_ID = resolveId("SNOWFLAKE_DATACENTER_ID", MAX_DATACENTER_ID, false);

  private static long sequence = 0L;
  private static long lastTimestamp = -1L;

  private SnowflakeIdGenerator() {}

  private static long resolveId(String envName, long max, boolean fallbackToHostHash) {
    String raw = System.getenv(envName);
    if (raw != null && !raw.isBlank()) {
      long id;
      try {
        id = Long.parseLong(raw.trim());
      } catch (NumberFormatException ex) {
        throw new IllegalArgumentException(envName + " 必须是整数，当前值: " + raw);
      }
      if (id < 0 || id > max) {
        throw new IllegalArgumentException(envName + " 必须在 0~" + max + " 之间，当前值: " + id);
      }
      return id;
    }
    if (fallbackToHostHash) {
      return hostHash() & max;
    }
    return 0L;
  }

  private static long hostHash() {
    try {
      String host = InetAddress.getLocalHost().getHostAddress();
      if (host != null && !host.isBlank()) {
        return Math.abs((long) host.hashCode());
      }
    } catch (UnknownHostException ignored) {
      // fall through
    }
    return 1L;
  }

  public static synchronized long nextId() {
    long timestamp = System.currentTimeMillis();
    if (timestamp < lastTimestamp) {
      throw new IllegalStateException(
          "检测到时钟回拨 " + (lastTimestamp - timestamp) + "ms，拒绝生成 ID 以防冲突");
    }
    if (timestamp == lastTimestamp) {
      sequence = (sequence + 1) & SEQUENCE_MASK;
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

  private static long waitNextMillis(long last) {
    long ts = System.currentTimeMillis();
    while (ts <= last) {
      ts = System.currentTimeMillis();
    }
    return ts;
  }
}

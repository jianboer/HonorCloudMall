package com.honorcloudmall.common.core.id;

public final class SnowflakeIdGenerator {
  private static final long EPOCH = 1_704_067_200_000L;
  private static final long WORKER_ID = 1L;
  private static final long DATACENTER_ID = 1L;
  private static long sequence = 0L;
  private static long lastTimestamp = -1L;

  private SnowflakeIdGenerator() {}

  public static synchronized long nextId() {
    long timestamp = System.currentTimeMillis();
    if (timestamp < lastTimestamp) {
      timestamp = lastTimestamp;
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

  private static long waitNextMillis(long last) {
    long ts = System.currentTimeMillis();
    while (ts <= last) {
      ts = System.currentTimeMillis();
    }
    return ts;
  }
}
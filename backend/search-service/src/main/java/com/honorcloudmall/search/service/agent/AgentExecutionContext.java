package com.honorcloudmall.search.service.agent;

public final class AgentExecutionContext {
  public record State(Long userId, String role, Long shopId) {}

  private static final ThreadLocal<State> CTX = new ThreadLocal<>();

  private AgentExecutionContext() {}

  public static void set(State state) {
    CTX.set(state);
  }

  public static State get() {
    return CTX.get();
  }

  public static void clear() {
    CTX.remove();
  }
}
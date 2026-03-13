package com.smartlocker.config;

import com.smartlocker.domain.entity.User;

public final class RequestUserContext {
  private static final ThreadLocal<User> CURRENT = new ThreadLocal<>();

  private RequestUserContext() {}

  public static void set(User user) {
    CURRENT.set(user);
  }

  public static User getRequired() {
    User u = CURRENT.get();
    if (u == null) {
      throw new IllegalStateException("No authenticated user in context");
    }
    return u;
  }

  public static User getNullable() {
    return CURRENT.get();
  }

  public static void clear() {
    CURRENT.remove();
  }
}


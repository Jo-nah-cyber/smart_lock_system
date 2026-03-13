package com.smartlocker.web.dto;

import java.util.Map;

public final class AdminDtos {
  private AdminDtos() {}

  public record AnalyticsResponse(
      long totalReservations,
      long reservationsLast24h,
      Map<String, Long> reservationStatusCounts,
      Map<String, Long> lockerStatusCounts) {}
}


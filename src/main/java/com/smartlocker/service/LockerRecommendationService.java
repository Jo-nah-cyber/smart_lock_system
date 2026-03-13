package com.smartlocker.service;

import com.smartlocker.domain.enums.LockerSize;
import org.springframework.stereotype.Service;

@Service
public class LockerRecommendationService {

  /**
   * Simple rule-based recommendation:
   * - "phone" / "wallet" -> SMALL
   * - "laptop bag" -> MEDIUM
   * - "backpack" -> MEDIUM
   * - "suitcase" -> LARGE
   * Any unknown / null types default to SMALL.
   */
  public LockerSize getRecommendedLockerSize(String itemType) {
    if (itemType == null || itemType.isBlank()) {
      return LockerSize.SMALL;
    }

    String normalized = itemType.trim().toLowerCase();

    switch (normalized) {
      case "phone":
      case "wallet":
        return LockerSize.SMALL;
      case "laptop bag":
      case "backpack":
        return LockerSize.MEDIUM;
      case "suitcase":
        return LockerSize.LARGE;
      default:
        return LockerSize.SMALL;
    }
  }
}


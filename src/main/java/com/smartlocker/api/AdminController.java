package com.smartlocker.api;

import com.smartlocker.service.AdminAnalyticsService;
import com.smartlocker.web.dto.AdminDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
  private final AdminAnalyticsService adminAnalyticsService;

  @GetMapping("/analytics")
  public AdminDtos.AnalyticsResponse analytics() {
    return adminAnalyticsService.getAnalytics();
  }
}


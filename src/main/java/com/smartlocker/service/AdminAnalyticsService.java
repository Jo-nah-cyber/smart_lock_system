package com.smartlocker.service;

import com.smartlocker.config.RequestUserContext;
import com.smartlocker.domain.enums.LockerStatus;
import com.smartlocker.domain.enums.ReservationStatus;
import com.smartlocker.domain.enums.UserRole;
import com.smartlocker.domain.repo.LockerRepository;
import com.smartlocker.domain.repo.ReservationRepository;
import com.smartlocker.web.dto.AdminDtos;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AdminAnalyticsService {
  private final ReservationRepository reservationRepository;
  private final LockerRepository lockerRepository;

  @Transactional(readOnly = true)
  public AdminDtos.AnalyticsResponse getAnalytics() {
    var user = RequestUserContext.getRequired();
    if (user.getRole() != UserRole.ADMIN) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin only");
    }

    long totalReservations = reservationRepository.count();
    long last24h = reservationRepository.countCreatedSince(LocalDateTime.now().minusHours(24));

    Map<String, Long> reservationCounts = new LinkedHashMap<>();
    for (ReservationStatus s : ReservationStatus.values()) {
      reservationCounts.put(s.name(), reservationRepository.countByStatus(s));
    }

    Map<String, Long> lockerCounts = new LinkedHashMap<>();
    for (LockerStatus s : LockerStatus.values()) {
      lockerCounts.put(s.name(), lockerRepository.countByStatus(s));
    }

    return new AdminDtos.AnalyticsResponse(totalReservations, last24h, reservationCounts, lockerCounts);
  }
}


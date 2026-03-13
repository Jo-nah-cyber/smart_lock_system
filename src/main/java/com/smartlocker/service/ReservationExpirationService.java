package com.smartlocker.service;

import com.smartlocker.domain.entity.Locker;
import com.smartlocker.domain.entity.Reservation;
import com.smartlocker.domain.enums.LockerStatus;
import com.smartlocker.domain.enums.ReservationStatus;
import com.smartlocker.domain.repo.LockerRepository;
import com.smartlocker.domain.repo.ReservationRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservationExpirationService {
  private static final Logger log = LoggerFactory.getLogger(ReservationExpirationService.class);

  private final ReservationRepository reservationRepository;
  private final LockerRepository lockerRepository;

  /**
   * Periodically expire reservations.
   *
   * Business rule:
   * - A reservation expires 2 hours after creation at the latest.
   * - It also expires if its reservationEnd has passed.
   *
   * Effect of expiration:
   * - reservation.status = EXPIRED
   * - locker.status = AVAILABLE (if it was RESERVED or OCCUPIED)
   */
  @Scheduled(fixedDelay = 60_000)
  @Transactional
  public void expireReservations() {
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime cutoff = now.minusHours(2);

    List<Reservation> candidates =
        reservationRepository.findExpiredCandidates(
            List.of(ReservationStatus.RESERVED, ReservationStatus.UNLOCKED), now, cutoff);

    if (candidates.isEmpty()) {
      return;
    }

    for (Reservation r : candidates) {
      if (r.getStatus() == ReservationStatus.EXPIRED) {
        continue;
      }
      Locker locker = r.getLocker();
      r.setStatus(ReservationStatus.EXPIRED);

      if (locker.getStatus() == LockerStatus.RESERVED || locker.getStatus() == LockerStatus.OCCUPIED) {
        locker.setStatus(LockerStatus.AVAILABLE);
        lockerRepository.save(locker);
      }

      reservationRepository.save(r);
    }

    log.info("Expired {} reservations at {}", candidates.size(), now);
  }
}


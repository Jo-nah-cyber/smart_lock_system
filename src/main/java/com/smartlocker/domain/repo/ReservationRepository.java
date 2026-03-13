package com.smartlocker.domain.repo;

import com.smartlocker.domain.entity.Reservation;
import com.smartlocker.domain.enums.ReservationStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      """
      select r from Reservation r
      where r.qrCodeData = :qr
        and r.status in :statuses
      """)
  Optional<Reservation> findByQrForUpdate(
      @Param("qr") String qr, @Param("statuses") Iterable<ReservationStatus> statuses);

  @Query(
      """
      select count(r) from Reservation r
      where r.status = :status
      """)
  long countByStatus(@Param("status") ReservationStatus status);

  @Query(
      """
      select count(r) from Reservation r
      where r.createdAt >= :from
      """)
  long countCreatedSince(@Param("from") LocalDateTime from);

  @Query(
      """
      select r from Reservation r
      join fetch r.locker l
      where r.status in :activeStatuses
        and (r.reservationEnd <= :now or r.createdAt <= :cutoff)
      """)
  List<Reservation> findExpiredCandidates(
      @Param("activeStatuses") Iterable<ReservationStatus> activeStatuses,
      @Param("now") LocalDateTime now,
      @Param("cutoff") LocalDateTime cutoff);
}


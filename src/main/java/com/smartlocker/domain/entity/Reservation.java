package com.smartlocker.domain.entity;

import com.smartlocker.domain.enums.ReservationStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
    name = "reservations",
    indexes = {
      @Index(name = "idx_res_user", columnList = "user_id"),
      @Index(name = "idx_res_locker", columnList = "locker_id"),
      @Index(name = "idx_res_qr", columnList = "qr_code_data", unique = true),
      @Index(name = "idx_res_status", columnList = "status")
    })
public class Reservation {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "locker_id", nullable = false)
  private Locker locker;

  @Column(name = "reservation_start", nullable = false)
  private LocalDateTime reservationStart;

  @Column(name = "reservation_end", nullable = false)
  private LocalDateTime reservationEnd;

  @Column(name = "qr_code_data", nullable = false, length = 128, unique = true)
  private String qrCodeData;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private ReservationStatus status = ReservationStatus.RESERVED;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();
}


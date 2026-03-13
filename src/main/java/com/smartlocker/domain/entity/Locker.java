package com.smartlocker.domain.entity;

import com.smartlocker.domain.enums.LockerSize;
import com.smartlocker.domain.enums.LockerStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
    name = "lockers",
    indexes = {
      @Index(name = "idx_lockers_terminal", columnList = "terminal_id"),
      @Index(name = "idx_lockers_terminal_number", columnList = "terminal_id, locker_number", unique = true),
      @Index(name = "idx_lockers_status", columnList = "status")
    })
public class Locker {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "locker_number", nullable = false)
  private Integer lockerNumber;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private LockerSize size;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private LockerStatus status = LockerStatus.AVAILABLE;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "terminal_id", nullable = false)
  private Terminal terminal;
}


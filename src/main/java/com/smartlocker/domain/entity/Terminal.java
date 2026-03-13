package com.smartlocker.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
    name = "terminals",
    indexes = {@Index(name = "idx_terminals_location", columnList = "location_id")})
public class Terminal {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "location_id", nullable = false)
  private Location location;

  @Column(nullable = false, length = 64)
  private String terminalCode;

  @Column(nullable = true, length = 120)
  private String displayName;
}


package com.smartlocker.domain.entity;

import com.smartlocker.domain.enums.UserRole;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
    name = "users",
    indexes = {
      @Index(name = "idx_users_phone", columnList = "phone", unique = true),
      @Index(name = "idx_users_api_token", columnList = "api_token", unique = true)
    })
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 32, unique = true)
  private String phone;

  @Column(nullable = true, length = 120)
  private String fullName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private UserRole role = UserRole.USER;

  @Column(name = "api_token", nullable = true, length = 64, unique = true)
  private String apiToken;

  @Column(name = "token_issued_at", nullable = true)
  private LocalDateTime tokenIssuedAt;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();
}


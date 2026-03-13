package com.smartlocker.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public final class AuthDtos {
  private AuthDtos() {}

  public record LoginRequest(
      @NotBlank
      @Pattern(regexp = "^[0-9+]{8,20}$", message = "phone must be digits/+ and 8-20 chars")
          String phone) {}

  public record LoginResponse(Long userId, String phone, String otpCode, String message) {}

  public record VerifyOtpRequest(
      @NotBlank
      @Pattern(regexp = "^[0-9+]{8,20}$", message = "phone must be digits/+ and 8-20 chars")
          String phone,
      @NotBlank @Pattern(regexp = "^[0-9]{4,10}$", message = "otp must be 4-10 digits") String otp) {}

  public record VerifyOtpResponse(Long userId, String token, String role) {}
}


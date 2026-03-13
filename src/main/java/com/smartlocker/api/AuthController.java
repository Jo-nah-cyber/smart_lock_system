package com.smartlocker.api;

import com.smartlocker.service.AuthService;
import com.smartlocker.web.dto.AuthDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
  private final AuthService authService;

  @PostMapping("/login")
  public AuthDtos.LoginResponse login(@Valid @RequestBody AuthDtos.LoginRequest req) {
    return authService.login(req);
  }

  @PostMapping("/verify-otp")
  public AuthDtos.VerifyOtpResponse verifyOtp(@Valid @RequestBody AuthDtos.VerifyOtpRequest req) {
    return authService.verifyOtp(req);
  }
}


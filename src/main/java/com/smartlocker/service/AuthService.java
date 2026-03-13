package com.smartlocker.service;

import com.smartlocker.domain.entity.OtpCode;
import com.smartlocker.domain.entity.User;
import com.smartlocker.domain.repo.OtpCodeRepository;
import com.smartlocker.domain.repo.UserRepository;
import com.smartlocker.web.dto.AuthDtos;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
  private static final SecureRandom RNG = new SecureRandom();
  private static final int OTP_TTL_MINUTES = 5;

  private final UserRepository userRepository;
  private final OtpCodeRepository otpCodeRepository;

  @Transactional
  public AuthDtos.LoginResponse login(AuthDtos.LoginRequest req) {
    User user =
        userRepository
            .findByPhone(req.phone())
            .orElseGet(
                () -> {
                  User u = new User();
                  u.setPhone(req.phone());
                  return userRepository.save(u);
                });

    String code = String.format("%06d", RNG.nextInt(1_000_000));
    OtpCode otp = new OtpCode();
    otp.setUser(user);
    otp.setCode(code);
    otp.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_TTL_MINUTES));
    otpCodeRepository.save(otp);

    return new AuthDtos.LoginResponse(
        user.getId(),
        user.getPhone(),
        code,
        "OTP generated (dev mode): use otpCode from response");
  }

  @Transactional
  public AuthDtos.VerifyOtpResponse verifyOtp(AuthDtos.VerifyOtpRequest req) {
    User user =
        userRepository
            .findByPhone(req.phone())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

    OtpCode otp =
        otpCodeRepository
            .findValidOtp(user, req.otp(), LocalDateTime.now())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid OTP"));

    otp.setUsedAt(LocalDateTime.now());
    otpCodeRepository.save(otp);

    String token = UUID.randomUUID().toString().replace("-", "");
    user.setApiToken(token);
    user.setTokenIssuedAt(LocalDateTime.now());
    userRepository.save(user);

    return new AuthDtos.VerifyOtpResponse(user.getId(), token, user.getRole().name());
  }
}


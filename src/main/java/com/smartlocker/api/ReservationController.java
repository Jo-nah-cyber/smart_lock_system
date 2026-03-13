package com.smartlocker.api;

import com.smartlocker.service.ReservationService;
import com.smartlocker.web.dto.ReservationDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ReservationController {
  private final ReservationService reservationService;

  @PostMapping("/reserve")
  public ReservationDtos.ReserveResponse reserve(@Valid @RequestBody ReservationDtos.ReserveRequest req) {
    return reservationService.reserve(req);
  }

  @PostMapping("/unlock/qr")
  public ReservationDtos.QrUnlockResponse unlockByQr(
      @Valid @RequestBody ReservationDtos.QrUnlockRequest req) {
    return reservationService.unlockByQr(req);
  }
}


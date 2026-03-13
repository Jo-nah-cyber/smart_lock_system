package com.smartlocker.web.dto;

import com.smartlocker.domain.enums.LockerSize;
import com.smartlocker.domain.enums.ReservationStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class ReservationDtos {
  private ReservationDtos() {}

  public record ReserveRequest(
      @NotNull Long terminalId,
      LockerSize size,
      Long lockerId,
      @NotNull LocalDateTime reservationStart,
      @NotNull @Future LocalDateTime reservationEnd) {}

  public record ReserveResponse(
      Long reservationId,
      Long lockerId,
      Integer lockerNumber,
      LocalDateTime reservationStart,
      LocalDateTime reservationEnd,
      String qrCodeData,
      ReservationStatus status) {}

  public record QrUnlockRequest(@NotNull @Size(min = 8, max = 128) String qrCodeData) {}

  public record QrUnlockResponse(
      Long reservationId, Long lockerId, Integer lockerNumber, ReservationStatus status) {}
}


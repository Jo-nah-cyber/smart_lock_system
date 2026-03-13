package com.smartlocker.service;

import com.smartlocker.config.RequestUserContext;
import com.smartlocker.domain.entity.Locker;
import com.smartlocker.domain.entity.Reservation;
import com.smartlocker.domain.entity.User;
import com.smartlocker.domain.enums.LockerStatus;
import com.smartlocker.domain.enums.ReservationStatus;
import com.smartlocker.domain.repo.LockerRepository;
import com.smartlocker.domain.repo.ReservationRepository;
import com.smartlocker.web.dto.ReservationDtos;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ReservationService {
  private final LockerRepository lockerRepository;
  private final ReservationRepository reservationRepository;

  @Transactional
  public ReservationDtos.ReserveResponse reserve(ReservationDtos.ReserveRequest req) {
    if (!req.reservationEnd().isAfter(req.reservationStart())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "reservationEnd must be after reservationStart");
    }
    if (req.reservationStart().isBefore(LocalDateTime.now().minusMinutes(1))) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "reservationStart must be now/future");
    }

    User user = RequestUserContext.getRequired();

    Locker locker;
    if (req.lockerId() != null) {
      locker =
          lockerRepository
              .findByIdForUpdate(req.lockerId())
              .orElseThrow(
                  () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Locker not found"));

      if (!locker.getTerminal().getId().equals(req.terminalId())) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Locker does not belong to terminal");
      }
      if (locker.getStatus() != LockerStatus.AVAILABLE) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Locker is not available");
      }
      if (req.size() != null && locker.getSize() != req.size()) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Locker size does not match requested size");
      }
    } else {
      locker =
          lockerRepository
              .findFirstAvailableForUpdate(req.terminalId(), LockerStatus.AVAILABLE, req.size())
              .orElseThrow(
                  () -> new ResponseStatusException(HttpStatus.CONFLICT, "No available lockers"));
    }

    locker.setStatus(LockerStatus.RESERVED);
    lockerRepository.save(locker);

    Reservation r = new Reservation();
    r.setUser(user);
    r.setLocker(locker);
    r.setReservationStart(req.reservationStart());
    r.setReservationEnd(req.reservationEnd());
    r.setStatus(ReservationStatus.RESERVED);
    // First save to obtain generated reservation ID
    reservationRepository.save(r);

    // Generate QR payload containing reservationId and lockerId
    String qrPayload = "RESERVATION:" + r.getId() + "|LOCKER:" + locker.getId();
    r.setQrCodeData(qrPayload);
    reservationRepository.save(r);

    return new ReservationDtos.ReserveResponse(
        r.getId(),
        locker.getId(),
        locker.getLockerNumber(),
        r.getReservationStart(),
        r.getReservationEnd(),
        r.getQrCodeData(),
        r.getStatus());
  }

  @Transactional
  public ReservationDtos.QrUnlockResponse unlockByQr(ReservationDtos.QrUnlockRequest req) {
    User user = RequestUserContext.getRequired();

    Reservation r =
        reservationRepository
            .findByQrForUpdate(req.qrCodeData(), List.of(ReservationStatus.RESERVED, ReservationStatus.UNLOCKED))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found for QR"));

    if (!r.getUser().getId().equals(user.getId())) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "QR does not belong to this user");
    }

    LocalDateTime now = LocalDateTime.now();
    if (now.isBefore(r.getReservationStart()) || now.isAfter(r.getReservationEnd())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Reservation is not active in current time window");
    }

    Locker locker = r.getLocker();
    locker.setStatus(LockerStatus.OCCUPIED);
    lockerRepository.save(locker);

    r.setStatus(ReservationStatus.UNLOCKED);
    reservationRepository.save(r);

    return new ReservationDtos.QrUnlockResponse(r.getId(), locker.getId(), locker.getLockerNumber(), r.getStatus());
  }
}


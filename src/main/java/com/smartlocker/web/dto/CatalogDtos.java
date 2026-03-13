package com.smartlocker.web.dto;

import com.smartlocker.domain.enums.LockerSize;
import com.smartlocker.domain.enums.LockerStatus;

public final class CatalogDtos {
  private CatalogDtos() {}

  public record LocationDto(Long id, String name, String address) {}

  public record TerminalDto(Long id, Long locationId, String terminalCode, String displayName) {}

  public record LockerDto(
      Long id, Integer lockerNumber, LockerSize size, LockerStatus status, Long terminalId) {}
}


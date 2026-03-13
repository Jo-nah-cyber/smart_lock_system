package com.smartlocker.service;

import com.smartlocker.domain.repo.LockerRepository;
import com.smartlocker.domain.repo.LocationRepository;
import com.smartlocker.domain.repo.TerminalRepository;
import com.smartlocker.web.dto.CatalogDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CatalogService {
  private final LocationRepository locationRepository;
  private final TerminalRepository terminalRepository;
  private final LockerRepository lockerRepository;

  @Transactional(readOnly = true)
  public List<CatalogDtos.LocationDto> getLocations() {
    return locationRepository.findAll().stream()
        .map(l -> new CatalogDtos.LocationDto(l.getId(), l.getName(), l.getAddress()))
        .toList();
  }

  @Transactional(readOnly = true)
  public List<CatalogDtos.TerminalDto> getTerminals(Long locationId) {
    return terminalRepository.findByLocationIdOrderByIdAsc(locationId).stream()
        .map(
            t ->
                new CatalogDtos.TerminalDto(
                    t.getId(),
                    t.getLocation().getId(),
                    t.getTerminalCode(),
                    t.getDisplayName()))
        .toList();
  }

  @Transactional(readOnly = true)
  public List<CatalogDtos.LockerDto> getLockers(Long terminalId) {
    return lockerRepository.findByTerminalIdOrderByLockerNumberAsc(terminalId).stream()
        .map(
            l ->
                new CatalogDtos.LockerDto(
                    l.getId(),
                    l.getLockerNumber(),
                    l.getSize(),
                    l.getStatus(),
                    l.getTerminal().getId()))
        .toList();
  }
}


package com.smartlocker.api;

import com.smartlocker.service.CatalogService;
import com.smartlocker.web.dto.CatalogDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CatalogController {
  private final CatalogService catalogService;

  @GetMapping("/locations")
  public List<CatalogDtos.LocationDto> getLocations() {
    return catalogService.getLocations();
  }

  @GetMapping("/terminals/{locationId}")
  public List<CatalogDtos.TerminalDto> getTerminals(@PathVariable Long locationId) {
    return catalogService.getTerminals(locationId);
  }

  @GetMapping("/lockers/{terminalId}")
  public List<CatalogDtos.LockerDto> getLockers(@PathVariable Long terminalId) {
    return catalogService.getLockers(terminalId);
  }
}


package com.smartlocker.domain.repo;

import com.smartlocker.domain.entity.Terminal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TerminalRepository extends JpaRepository<Terminal, Long> {
  List<Terminal> findByLocationIdOrderByIdAsc(Long locationId);
}


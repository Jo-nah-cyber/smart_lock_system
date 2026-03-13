package com.smartlocker.domain.repo;

import com.smartlocker.domain.entity.Locker;
import com.smartlocker.domain.enums.LockerSize;
import com.smartlocker.domain.enums.LockerStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface LockerRepository extends JpaRepository<Locker, Long> {
  List<Locker> findByTerminalIdOrderByLockerNumberAsc(Long terminalId);

  long countByStatus(LockerStatus status);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select l from Locker l where l.id = :id")
  Optional<Locker> findByIdForUpdate(@Param("id") Long id);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      """
      select l from Locker l
      where l.terminal.id = :terminalId
        and l.status = :status
        and (:size is null or l.size = :size)
      order by l.lockerNumber asc
      """)
  Optional<Locker> findFirstAvailableForUpdate(
      @Param("terminalId") Long terminalId,
      @Param("status") LockerStatus status,
      @Param("size") LockerSize size);
}


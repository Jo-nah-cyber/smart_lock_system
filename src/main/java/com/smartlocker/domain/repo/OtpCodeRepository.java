package com.smartlocker.domain.repo;

import com.smartlocker.domain.entity.OtpCode;
import com.smartlocker.domain.entity.User;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {
  @Query(
      """
      select o from OtpCode o
      where o.user = :user
        and o.code = :code
        and o.usedAt is null
        and o.expiresAt > :now
      order by o.createdAt desc
      """)
  Optional<OtpCode> findValidOtp(
      @Param("user") User user, @Param("code") String code, @Param("now") LocalDateTime now);
}


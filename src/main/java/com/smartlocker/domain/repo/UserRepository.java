package com.smartlocker.domain.repo;

import com.smartlocker.domain.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByPhone(String phone);

  Optional<User> findByApiToken(String apiToken);
}


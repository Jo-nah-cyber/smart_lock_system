package com.smartlocker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartLockerSystemApplication {
  public static void main(String[] args) {
    SpringApplication.run(SmartLockerSystemApplication.class, args);
  }
}


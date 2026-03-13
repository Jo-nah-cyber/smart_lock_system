package com.smartlocker.api;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {
  public record ApiError(Instant timestamp, int status, String error, String message, String path) {}

  @ExceptionHandler(ResponseStatusException.class)
  public ApiError handleResponseStatus(ResponseStatusException ex, HttpServletRequest req) {
    HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
    return new ApiError(
        Instant.now(),
        status.value(),
        status.getReasonPhrase(),
        ex.getReason() == null ? status.getReasonPhrase() : ex.getReason(),
        req.getRequestURI());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiError handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
    String msg =
        ex.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .orElse("Validation error");
    return new ApiError(Instant.now(), 400, "Bad Request", msg, req.getRequestURI());
  }

  @ExceptionHandler(IllegalStateException.class)
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  public ApiError handleIllegalState(IllegalStateException ex, HttpServletRequest req) {
    return new ApiError(Instant.now(), 401, "Unauthorized", ex.getMessage(), req.getRequestURI());
  }

  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public ApiError handleAny(Exception ex, HttpServletRequest req) {
    return new ApiError(Instant.now(), 500, "Internal Server Error", ex.getMessage(), req.getRequestURI());
  }
}


package com.smartlocker.config;

import com.smartlocker.domain.entity.User;
import com.smartlocker.domain.repo.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {
  public static final String HEADER_TOKEN = "X-Auth-Token";

  private static final Set<String> PUBLIC_PREFIXES = Set.of("/auth");

  private final UserRepository userRepository;

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
      throws Exception {
    String path = request.getRequestURI();
    if (isPublic(path, request.getMethod())) {
      return true;
    }

    String token = request.getHeader(HEADER_TOKEN);
    if (token == null || token.isBlank()) {
      response.sendError(HttpStatus.UNAUTHORIZED.value(), "Missing X-Auth-Token");
      return false;
    }

    User user =
        userRepository
            .findByApiToken(token)
            .orElse(null);
    if (user == null) {
      response.sendError(HttpStatus.UNAUTHORIZED.value(), "Invalid X-Auth-Token");
      return false;
    }

    RequestUserContext.set(user);
    return true;
  }

  @Override
  public void afterCompletion(
      HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
    RequestUserContext.clear();
  }

  private boolean isPublic(String path, String method) {
    for (String p : PUBLIC_PREFIXES) {
      if (path.startsWith(p)) return true;
    }
    if (HttpMethod.GET.matches(method)) {
      return path.startsWith("/locations")
          || path.startsWith("/terminals")
          || path.startsWith("/lockers");
    }
    return false;
  }
}


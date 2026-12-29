package com.website.lider.technologies.controller;

import com.website.lider.technologies.service.ControlAuthService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/control/auth")
public class ControlAuthController {
  private final ControlAuthService service;

  public ControlAuthController(ControlAuthService service) {
    this.service = service;
  }

  public record Login(String email, String password) {}

  public record Verification(String challengeId, String code) {}

  @PostMapping("/login")
  public ResponseEntity<Map<String, String>> login(
          @RequestBody Login input, HttpServletRequest request) {
    return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(service.begin(input.email(), input.password(), request.getRemoteAddr()));
  }

  @PostMapping("/verify")
  public ResponseEntity<Map<String, String>> verify(
          @RequestBody Verification input, HttpServletRequest request) {
    return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(
                    Map.of(
                            "token",
                            service.verify(input.challengeId(), input.code(), request.getRemoteAddr())));
  }

  @ExceptionHandler(ControlAuthService.Failure.class)
  public ResponseEntity<Map<String, String>> failure(ControlAuthService.Failure e) {
    return ResponseEntity.status(e.status)
            .cacheControl(CacheControl.noStore())
            .body(Map.of("error", e.getMessage()));
  }
}

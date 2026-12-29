package com.website.lider.technologies.controller;

import com.website.lider.technologies.service.ControlAuthService;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/control/security")
public class ControlSecurityController {
  private final ControlAuthService auth;

  public ControlSecurityController(ControlAuthService auth) {
    this.auth = auth;
  }

  public record Change(String password, String pin, String email) {}

  public record Verify(String challengeId, String code) {}

  @GetMapping("/otp-email")
  public ResponseEntity<Map<String, String>> recipient() {
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(Map.of("email", auth.recipient()));
  }

  @PostMapping("/otp-email/request")
  public ResponseEntity<Map<String, String>> request(
      Principal user, @RequestBody Change input, HttpServletRequest request) {
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(
            auth.beginRecipientChange(
                user.getName(),
                input.password(),
                input.pin(),
                input.email(),
                request.getRemoteAddr()));
  }

  @PostMapping("/otp-email/verify")
  public ResponseEntity<Map<String, Boolean>> verify(
      Principal user, @RequestBody Verify input, HttpServletRequest request) {
    auth.finishRecipientChange(
        user.getName(), input.challengeId(), input.code(), request.getRemoteAddr());
    return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("ok", true));
  }

  @ExceptionHandler(ControlAuthService.Failure.class)
  public ResponseEntity<Map<String, String>> failure(ControlAuthService.Failure e) {
    return ResponseEntity.status(e.status)
        .cacheControl(CacheControl.noStore())
        .body(Map.of("error", e.getMessage()));
  }
}

package com.website.lider.technologies.controller;

import com.website.lider.technologies.dto.LoginRequestDTO;
import com.website.lider.technologies.dto.LoginResponseDTO;
import com.website.lider.technologies.service.AuthService;
import com.website.lider.technologies.utility.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

  private final AuthService authService;

  @PostMapping("/login")
  public ResponseEntity<ApiResponse<LoginResponseDTO>> login(
      @Valid @RequestBody LoginRequestDTO request) {

    log.info("Login attempt for email: {}", request.getEmail());

    LoginResponseDTO response = authService.login(request);

    return ResponseEntity.ok(ApiResponse.success("Login successful", response));
  }
}

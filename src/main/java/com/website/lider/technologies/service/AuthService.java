package com.website.lider.technologies.service;

import com.website.lider.technologies.dto.LoginRequestDTO;
import com.website.lider.technologies.dto.LoginResponseDTO;
import com.website.lider.technologies.entity.User;
import com.website.lider.technologies.repository.UserRepository;
import com.website.lider.technologies.utility.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

  private final UserRepository userRepository;
  private final JwtUtil jwtUtil;
  private final PasswordEncoder passwordEncoder;

  public LoginResponseDTO login(LoginRequestDTO request) {

    User user =
        userRepository
            .findByEmail(request.getEmail())
            .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

    if (!user.getIsActive()) {
      throw new BadCredentialsException("Invalid email or password");
    }

    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
      throw new BadCredentialsException("Invalid email or password");
    }

    if (user.getRole() == com.website.lider.technologies.enums.UserRole.ADMIN)
      throw new BadCredentialsException("Use the two-step control panel sign-in");

    String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());

    log.info("User logged in successfully: {}", user.getEmail());

    return new LoginResponseDTO(
        token, user.getId(), user.getName(), user.getEmail(), user.getRole());
  }
}

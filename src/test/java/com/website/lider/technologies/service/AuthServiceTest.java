package com.website.lider.technologies.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.website.lider.technologies.dto.LoginRequestDTO;
import com.website.lider.technologies.entity.User;
import com.website.lider.technologies.enums.UserRole;
import com.website.lider.technologies.repository.UserRepository;
import com.website.lider.technologies.utility.JwtUtil;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class AuthServiceTest {
  private final UserRepository users = mock(UserRepository.class);
  private final JwtUtil jwt = mock(JwtUtil.class);
  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
  private final AuthService service = new AuthService(users, jwt, encoder);

  @Test
  void rejectsWrongPassword() {
    User user = new User("Test", "test@example.com", encoder.encode("correct"), UserRole.USER);
    when(users.findByEmail("test@example.com")).thenReturn(Optional.of(user));
    LoginRequestDTO request = new LoginRequestDTO();
    request.setEmail("test@example.com");
    request.setPassword("wrong");
    assertThrows(BadCredentialsException.class, () -> service.login(request));
    verifyNoInteractions(jwt);
  }

  @Test
  void acceptsMatchingHash() {
    User user = new User("Test", "test@example.com", encoder.encode("correct"), UserRole.USER);
    user.setId(1L);
    when(users.findByEmail("test@example.com")).thenReturn(Optional.of(user));
    when(jwt.generateToken("test@example.com", "USER", 1L)).thenReturn("test-token");
    LoginRequestDTO request = new LoginRequestDTO();
    request.setEmail("test@example.com");
    request.setPassword("correct");
    assertNotNull(service.login(request));
    verify(jwt).generateToken("test@example.com", "USER", 1L);
  }
}

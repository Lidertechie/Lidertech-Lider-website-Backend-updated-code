package com.website.lider.technologies.dto;

import com.website.lider.technologies.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO {

  private String token;
  private String tokenType = "Bearer";
  private Long userId;
  private String name;
  private String email;
  private UserRole role;

  public LoginResponseDTO(String token, Long userId, String name, String email, UserRole role) {
    this.token = token;
    this.tokenType = "Bearer";
    this.userId = userId;
    this.name = name;
    this.email = email;
    this.role = role;
  }
}

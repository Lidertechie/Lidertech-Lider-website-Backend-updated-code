package com.website.lider.technologies.dto;

import com.website.lider.technologies.enums.UserRole;
import lombok.Data;

@Data
public class CreateUserDTO {

  private String name;
  private String email;
  private String password;
  private UserRole role;
}

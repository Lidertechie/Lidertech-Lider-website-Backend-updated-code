package com.website.lider.technologies.dto;

import com.website.lider.technologies.enums.UserRole;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

  private Long id;

  private String name;

  private String email;

  private UserRole role;

  private Boolean isActive;

  private LocalDateTime createdAt;
}

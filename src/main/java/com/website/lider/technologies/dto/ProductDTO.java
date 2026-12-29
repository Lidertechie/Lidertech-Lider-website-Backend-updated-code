package com.website.lider.technologies.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

  private Long id;

  private String name;

  private String code;

  private String description;

  private Boolean active;

  private LocalDateTime createdAt;
}

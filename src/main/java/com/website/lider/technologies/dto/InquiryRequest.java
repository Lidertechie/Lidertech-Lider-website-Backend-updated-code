package com.website.lider.technologies.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InquiryRequest {

  @NotBlank(message = "Product code is required")
  private String productCode;

  @NotBlank(message = "Customer name is required")
  @Size(min = 2, max = 255, message = "Customer name must be between 2 and 255 characters")
  private String customerName;

  @NotBlank(message = "Email is required")
  @Email(message = "Please provide a valid email address")
  private String email;

  @Size(max = 50, message = "Phone number cannot exceed 50 characters")
  private String phone;

  @Size(max = 255, message = "Company name cannot exceed 255 characters")
  private String company;

  @Size(max = 100, message = "Country cannot exceed 100 characters")
  private String country;

  @NotBlank(message = "Message is required")
  @Size(min = 10, max = 2000, message = "Message must be between 10 and 2000 characters")
  private String message;

  private String captchaToken;
}

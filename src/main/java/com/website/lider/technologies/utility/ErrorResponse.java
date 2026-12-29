package com.website.lider.technologies.utility;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

  private String errorCode;
  private String errorMessage;
  private List<String> details;
  private Map<String, String> validationErrors;
  private String stackTrace; // Only for development environment

  public static ErrorResponse of(String errorCode, String errorMessage) {
    return ErrorResponse.builder().errorCode(errorCode).errorMessage(errorMessage).build();
  }

  public static ErrorResponse withValidationErrors(Map<String, String> validationErrors) {
    return ErrorResponse.builder()
        .errorCode("VALIDATION_ERROR")
        .errorMessage("Validation failed")
        .validationErrors(validationErrors)
        .build();
  }
}

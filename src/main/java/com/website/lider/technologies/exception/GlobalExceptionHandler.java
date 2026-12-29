package com.website.lider.technologies.exception;

import com.website.lider.technologies.utility.ApiResponse;
import com.website.lider.technologies.utility.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Global exception handler for consistent API error responses */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  /** Handle validation errors */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Object>> handleValidationExceptions(
      MethodArgumentNotValidException ex, HttpServletRequest request) {

    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult()
        .getAllErrors()
        .forEach(error -> {
          String fieldName = ((FieldError) error).getField();
          String errorMessage = error.getDefaultMessage();
          errors.put(fieldName, errorMessage);
        });

    ErrorResponse errorDetails = ErrorResponse.withValidationErrors(errors);
    ApiResponse<Object> response = ApiResponse.error("Validation failed", errorDetails);
    response.setPath(request.getRequestURI());

    return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
  }

  /** Handle resource not found exceptions */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ApiResponse<Object>> handleResourceNotFoundException(
      ResourceNotFoundException ex, HttpServletRequest request) {

    ErrorResponse errorDetails = ErrorResponse.of("RESOURCE_NOT_FOUND", ex.getMessage());
    ApiResponse<Object> response = ApiResponse.error(ex.getMessage(), errorDetails);
    response.setPath(request.getRequestURI());

    return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
  }

  /** Handle business logic exceptions */
  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ApiResponse<Object>> handleBusinessException(
      BusinessException ex, HttpServletRequest request) {

    ErrorResponse errorDetails = ErrorResponse.of("BUSINESS_ERROR", ex.getMessage());
    ApiResponse<Object> response = ApiResponse.error(ex.getMessage(), errorDetails);
    response.setPath(request.getRequestURI());

    return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
  }

  /** Handle illegal argument exceptions */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(
      IllegalArgumentException ex, HttpServletRequest request) {

    ErrorResponse errorDetails = ErrorResponse.of("INVALID_ARGUMENT", ex.getMessage());
    ApiResponse<Object> response = ApiResponse.error(ex.getMessage(), errorDetails);
    response.setPath(request.getRequestURI());

    return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<ApiResponse<Object>> handleBadCredentials(BadCredentialsException ex) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(
            ApiResponse.error(
                "Invalid email or password",
                ErrorResponse.of("UNAUTHORIZED", "Invalid email or password")));
  }

  @ExceptionHandler(org.springframework.web.server.ResponseStatusException.class)
  public ResponseEntity<Map<String, String>> handleStatus(
      org.springframework.web.server.ResponseStatusException ex) {
    return ResponseEntity.status(ex.getStatusCode())
        .body(Map.of("error", ex.getReason() == null ? "Request failed." : ex.getReason()));
  }

  /** Handle all other exceptions */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Object>> handleGlobalException(
      Exception ex, HttpServletRequest request) {
    log.error("Unhandled error on {}", request.getRequestURI(), ex);
    ErrorResponse errorDetails =
        ErrorResponse.of("INTERNAL_SERVER_ERROR", "An unexpected error occurred");
    ApiResponse<Object> response = ApiResponse.error("An unexpected error occurred", errorDetails);
    response.setPath(request.getRequestURI());

    return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
  }
}

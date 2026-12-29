package com.website.lider.technologies.utility;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

  private boolean success;
  private String message;
  private T data;
  private ErrorResponse error;
  private int status;
  private LocalDateTime timestamp;
  private String path;

  /** Create a successful response with data */
  public static <T> ApiResponse<T> successResponse(String message, T data, int status) {
    return ApiResponse.<T>builder()
        .success(true)
        .message(message)
        .status(status)
        .data(data)
        .timestamp(LocalDateTime.now())
        .build();
  }

  /** Create a successful response with custom message */
  public static <T> ApiResponse<T> success(String message, T data) {
    return ApiResponse.<T>builder()
        .success(true)
        .message(message)
        .data(data)
        .timestamp(LocalDateTime.now())
        .build();
  }

  /** Create an error response */
  public static <T> ApiResponse<T> error(String message) {
    return ApiResponse.<T>builder()
        .success(false)
        .message(message)
        .timestamp(LocalDateTime.now())
        .build();
  }

  /** Create an error response with details */
  public static <T> ApiResponse<T> error(String message, ErrorResponse errorDetails) {
    return ApiResponse.<T>builder()
        .success(false)
        .message(message)
        .error(errorDetails)
        .timestamp(LocalDateTime.now())
        .build();
  }

  /** Create an error response with path */
  public static <T> ApiResponse<T> error(String message, String path) {
    return ApiResponse.<T>builder()
        .success(false)
        .message(message)
        .path(path)
        .timestamp(LocalDateTime.now())
        .build();
  }
}

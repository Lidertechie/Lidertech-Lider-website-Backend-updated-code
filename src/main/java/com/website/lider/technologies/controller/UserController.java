package com.website.lider.technologies.controller;

import com.website.lider.technologies.dto.CreateUserDTO;
import com.website.lider.technologies.dto.UserDTO;
import com.website.lider.technologies.enums.UserRole;
import com.website.lider.technologies.service.UserService;
import com.website.lider.technologies.utility.ApiResponse;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

  private final UserService userService;

  @GetMapping
  public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers() {
    log.info("Getting all users");
    List<UserDTO> users = userService.getAllUsers();

    return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
  }

  @GetMapping("/active")
  public ResponseEntity<ApiResponse<List<UserDTO>>> getActiveUsers() {
    log.info("Getting active users");
    List<UserDTO> users = userService.getActiveUsers();

    return ResponseEntity.ok(ApiResponse.success("Active users retrieved successfully", users));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable Long id) {
    log.info("Getting user with id: {}", id);
    UserDTO user = userService.getUserById(id);

    return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
  }

  @GetMapping("/username/{name}")
  public ResponseEntity<ApiResponse<UserDTO>> getUserByUsername(@PathVariable String name) {

    log.info("Getting user with username: {}", name);
    UserDTO user = userService.getUserByUsername(name);

    return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
  }

  @GetMapping("/email/{email}")
  public ResponseEntity<ApiResponse<UserDTO>> getUserByEmail(@PathVariable String email) {
    log.info("Getting user with email: {}", email);
    UserDTO user = userService.getUserByEmail(email);

    return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
  }

  @GetMapping("/role/{role}")
  public ResponseEntity<ApiResponse<List<UserDTO>>> getUsersByRole(@PathVariable String role) {

    log.info("Getting users with role: {}", role);

    try {
      UserRole userRole = UserRole.valueOf(role.toUpperCase());
      List<UserDTO> users = userService.getUsersByRole(userRole);

      return ResponseEntity.ok(
          ApiResponse.success(
              String.format("Found %d user(s) with role: %s", users.size(), role), users));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest()
          .body(
              ApiResponse.error(
                  String.format(
                      "Invalid role: %s. Valid roles are: USER, SALES, MANAGER, ADMIN", role)));
    }
  }

  @GetMapping("/sales-team")
  public ResponseEntity<ApiResponse<List<UserDTO>>> getSalesTeam() {
    log.info("Getting sales team members");

    List<UserDTO> salesUsers = userService.getUsersByRole(UserRole.SALES);
    List<UserDTO> managerUsers = userService.getUsersByRole(UserRole.MANAGER);

    salesUsers.addAll(managerUsers);

    return ResponseEntity.ok(
        ApiResponse.success(
            String.format("Found %d sales team member(s)", salesUsers.size()), salesUsers));
  }

  @GetMapping("/stats")
  public ResponseEntity<ApiResponse<Map<String, Object>>> getUserStats() {
    log.info("Getting user statistics");

    List<UserDTO> allUsers = userService.getAllUsers();
    List<UserDTO> activeUsers = userService.getActiveUsers();

    long adminCount = allUsers.stream().filter(u -> u.getRole() == UserRole.ADMIN).count();

    long managerCount = allUsers.stream().filter(u -> u.getRole() == UserRole.MANAGER).count();

    long salesCount = allUsers.stream().filter(u -> u.getRole() == UserRole.SALES).count();

    long userCount = allUsers.stream().filter(u -> u.getRole() == UserRole.USER).count();

    Map<String, Object> stats =
        Map.of(
            "totalUsers", allUsers.size(),
            "activeUsers", activeUsers.size(),
            "inactiveUsers", allUsers.size() - activeUsers.size(),
            "usersByRole",
                Map.of(
                    "ADMIN", adminCount,
                    "MANAGER", managerCount,
                    "SALES", salesCount,
                    "USER", userCount));

    return ResponseEntity.ok(ApiResponse.success("User statistics retrieved successfully", stats));
  }

  @GetMapping("/check-username")
  public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkUsername(
      @RequestParam String username) {

    log.info("Checking availability of username: {}", username);

    try {
      userService.getUserByUsername(username);
      return ResponseEntity.ok(
          ApiResponse.success("Username is already taken", Map.of("available", false)));
    } catch (Exception e) {
      return ResponseEntity.ok(
          ApiResponse.success("Username is available", Map.of("available", true)));
    }
  }

  @GetMapping("/check-email")
  public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkEmail(@RequestParam String email) {

    log.info("Checking availability of email: {}", email);

    try {
      userService.getUserByEmail(email);
      return ResponseEntity.ok(
          ApiResponse.success("Email is already registered", Map.of("available", false)));
    } catch (Exception e) {
      return ResponseEntity.ok(
          ApiResponse.success("Email is available", Map.of("available", true)));
    }
  }

  @PostMapping
  public ResponseEntity<ApiResponse<UserDTO>> createUser(@RequestBody CreateUserDTO request) {

    log.info("Creating user with email: {}", request.getEmail());

    UserDTO user = userService.createUser(request);

    return ResponseEntity.ok(ApiResponse.success("User created successfully", user));
  }
}

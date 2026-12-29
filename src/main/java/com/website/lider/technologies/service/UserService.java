package com.website.lider.technologies.service;

import com.website.lider.technologies.dto.CreateUserDTO;
import com.website.lider.technologies.dto.UserDTO;
import com.website.lider.technologies.entity.User;
import com.website.lider.technologies.enums.UserRole;
import com.website.lider.technologies.exception.ResourceNotFoundException;
import com.website.lider.technologies.repository.UserRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public List<UserDTO> getAllUsers() {
    return userRepository.findAll().stream().map(this::convertToDTO).collect(Collectors.toList());
  }

  public List<UserDTO> getActiveUsers() {
    return userRepository.findByIsActiveTrue().stream()
        .map(this::convertToDTO)
        .collect(Collectors.toList());
  }

  public List<UserDTO> getUsersByRole(UserRole role) {
    return userRepository.findByRole(role).stream()
        .map(this::convertToDTO)
        .collect(Collectors.toList());
  }

  public UserDTO getUserById(Long id) {
    User user =
        userRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    return convertToDTO(user);
  }

  public User getUserEntityById(Long id) {
    return userRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
  }

  public UserDTO getUserByUsername(String username) {
    User user =
        userRepository
            .findByName(username)
            .orElseThrow(
                () -> new ResourceNotFoundException("User not found with username: " + username));
    return convertToDTO(user);
  }

  public UserDTO getUserByEmail(String email) {
    User user =
        userRepository
            .findByEmail(email)
            .orElseThrow(
                () -> new ResourceNotFoundException("User not found with email: " + email));
    return convertToDTO(user);
  }

  private UserDTO convertToDTO(User user) {
    UserDTO dto = new UserDTO();
    dto.setId(user.getId());
    dto.setName(user.getName());
    dto.setEmail(user.getEmail());
    dto.setRole(user.getRole());
    dto.setIsActive(user.getIsActive());
    dto.setCreatedAt(user.getCreatedAt());
    return dto;
  }

  @Transactional
  public UserDTO createUser(CreateUserDTO request) {

    if (userRepository.findByEmail(request.getEmail()).isPresent()) {
      throw new RuntimeException("Email already exists");
    }

    User user = new User();
    user.setName(request.getName());
    user.setEmail(request.getEmail());

    user.setPassword(passwordEncoder.encode(request.getPassword()));

    user.setRole(request.getRole() != null ? request.getRole() : UserRole.USER);

    user.setIsActive(true);

    User savedUser = userRepository.save(user);

    return convertToDTO(savedUser);
  }
}

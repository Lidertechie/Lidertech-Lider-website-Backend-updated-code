package com.website.lider.technologies.entity;

import com.website.lider.technologies.enums.ContactStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "contact_messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactEnquiry {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Size(max = 150)
  @Column(nullable = false)
  private String name;

  @NotBlank
  @Email
  @Size(max = 150)
  @Column(nullable = false)
  private String email;

  private String phone;

  private String subject;

  @NotBlank
  @Size(max = 2000)
  @Column(nullable = false, length = 2000)
  private String message;

  @Enumerated(EnumType.STRING)
  private ContactStatus status; // NEW, READ, RESPONDED

  private LocalDateTime createdAt = LocalDateTime.now();
}

package com.website.lider.technologies.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "career_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CareerApplication {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /* ======================
  PERSONAL INFORMATION
  ====================== */

  @Column(name = "first_name", nullable = false, length = 100)
  private String firstName;

  @Column(name = "last_name", nullable = false, length = 100)
  private String lastName;

  @Column(nullable = false, length = 150)
  private String email;

  @Column(name = "phone_number", nullable = false, length = 15)
  private String phoneNumber;

  @Column(name = "date_of_birth")
  private LocalDate dateOfBirth;

  @Column(length = 20)
  private String gender; // Male / Female / Others

  /* ======================
  EDUCATION & EXPERIENCE
  ====================== */

  @Column(columnDefinition = "TEXT", nullable = false)
  private String education;

  @Column(name = "employment_status", nullable = false, length = 50)
  private String employmentStatus; // Employed / Unemployed / Student

  @Column(length = 100)
  private String state;

  @Column(columnDefinition = "TEXT")
  private String address;

  @Column(name = "zip_code", length = 10)
  private String zipCode;

  @Column(name = "resume_url", length = 1000)
  private String resumeUrl;

  @Column(name = "resume_file_name")
  private String resumeFileName;

  /* ======================
  MESSAGE & AGREEMENT
  ====================== */

  @Column(columnDefinition = "TEXT")
  private String message; // Optional comment

  @Column(name = "terms_accepted")
  private Boolean termsAccepted;

  /* ======================
  SYSTEM FIELDS
  ====================== */

  @CreationTimestamp
  @Column(name = "applied_at", nullable = false, updatable = false)
  private LocalDateTime appliedAt;
}

package com.website.lider.technologies.entity;

import com.website.lider.technologies.enums.InquiryStatus;
import com.website.lider.technologies.enums.Priority;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.LastModifiedDate;

@Entity
@Table(name = "inquiries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inquiry {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  @Column(name = "customer_name", nullable = false)
  private String customerName;

  @Column(nullable = false)
  @Email
  private String email;

  @Column(length = 50)
  private String phone;

  private String company;

  private String companyAddress;

  private String country;

  @Column(columnDefinition = "TEXT", nullable = false)
  private String message;

  @Enumerated(EnumType.STRING)
  @Column(length = 50)
  private InquiryStatus status = InquiryStatus.NEW;

  @Enumerated(EnumType.STRING)
  @Column(length = 20)
  private Priority priority = Priority.MEDIUM;

  @Column(name = "lead_score")
  private Integer leadScore = 0;

  private String source = "WEBSITE";

  @Column(name = "ip_address", length = 45)
  private String ipAddress;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @Column(name = "assigned_to")
  private String assignedTo;
}

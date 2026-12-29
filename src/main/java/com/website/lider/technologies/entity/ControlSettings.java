package com.website.lider.technologies.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "control_settings")
public class ControlSettings {
  @Id private Long id;

  @Column(name = "otp_email", nullable = false, length = 512)
  private String otpEmail;

  protected ControlSettings() {}

  public ControlSettings(Long id, String email) {
    this.id = id;
    this.otpEmail = email;
  }

  public String getOtpEmail() {
    return otpEmail;
  }

  public void setOtpEmail(String email) {
    otpEmail = email;
  }
}

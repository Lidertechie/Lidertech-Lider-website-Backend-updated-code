package com.website.lider.technologies.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "private_uploads")
public class PrivateUpload {
  @Id
  @Column(length = 32)
  private String id;

  @Column(name = "file_data", nullable = false)
  private byte[] data;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected PrivateUpload() {}

  public PrivateUpload(String id, byte[] data) {
    this.id = id;
    this.data = data;
    this.createdAt = Instant.now();
  }

  public byte[] getData() {
    return data;
  }
}
package com.website.lider.technologies.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "site_media")
public class SiteMedia {
  @Id
  @Column(length = 32)
  private String id;


  @Column(name = "image_data", nullable = false)
  private byte[] data;

  protected SiteMedia() {}

  public SiteMedia(String id, byte[] data) {
    this.id = id;
    this.data = data;
























  }

  public byte[] getData() {
    return data;
  }
}

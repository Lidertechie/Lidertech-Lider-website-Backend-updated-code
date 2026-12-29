package com.website.lider.technologies.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "site_content")
public class SiteContent {
  @Id private Long id;
  @Version private long version;


  @Column(name = "draft_content", columnDefinition = "TEXT", nullable = false)
  private String draft;


//  @Column(name = "published_content", columnDefinition = "LONGTEXT", nullable = false)
//  private String published;


  @Column(name = "published_content", nullable = false, columnDefinition = "TEXT")
  private String publishedContent;

  protected SiteContent() {}

  public SiteContent(Long id, String seed) {
    this.id = id;
    draft = seed;
    publishedContent = seed;
  }

  public long getVersion() {
    return version;
  }

  public String getDraft() {
    return draft;
  }

  public String getPublished() {
    return publishedContent;
  }

  public void update(String value, boolean publish) {
    draft = value;
    if (publish) publishedContent = value;
  }
}

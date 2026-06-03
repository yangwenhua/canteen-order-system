package com.canteen.order.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Notice {
  private String id;
  private String title;
  private String type;
  private String content;
  private String image;
  private String publisher;
  private LocalDate publishedAt;
  private String status;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getType() { return type; }
  public void setType(String type) { this.type = type; }
  public String getContent() { return content; }
  public void setContent(String content) { this.content = content; }
  public String getImage() { return image; }
  public void setImage(String image) { this.image = image; }
  public String getPublisher() { return publisher; }
  public void setPublisher(String publisher) { this.publisher = publisher; }
  public LocalDate getPublishedAt() { return publishedAt; }
  public void setPublishedAt(LocalDate publishedAt) { this.publishedAt = publishedAt; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

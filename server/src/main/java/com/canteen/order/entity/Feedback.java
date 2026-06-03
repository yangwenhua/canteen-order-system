package com.canteen.order.entity;

import java.time.LocalDateTime;

public class Feedback {
  private String id;
  private String userId;
  private String content;
  private String contact;
  private String status;
  private String reply;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }
  public String getUserId() { return userId; }
  public void setUserId(String userId) { this.userId = userId; }
  public String getContent() { return content; }
  public void setContent(String content) { this.content = content; }
  public String getContact() { return contact; }
  public void setContact(String contact) { this.contact = contact; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getReply() { return reply; }
  public void setReply(String reply) { this.reply = reply; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

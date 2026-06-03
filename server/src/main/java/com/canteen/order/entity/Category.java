package com.canteen.order.entity;

import java.time.LocalDateTime;

public class Category {
  private Long id;
  private String name;
  private String creator;
  private Boolean displayInDaily;
  private Integer sortOrder;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getCreator() { return creator; }
  public void setCreator(String creator) { this.creator = creator; }
  public Boolean getDisplayInDaily() { return displayInDaily; }
  public void setDisplayInDaily(Boolean displayInDaily) { this.displayInDaily = displayInDaily; }
  public Integer getSortOrder() { return sortOrder; }
  public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

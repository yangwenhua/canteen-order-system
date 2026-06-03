package com.canteen.order.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Dish {
  private String id;
  private String category;
  private String name;
  private String description;
  private String image;
  private BigDecimal price;
  private String mealTypes;
  private String status;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }
  public String getCategory() { return category; }
  public void setCategory(String category) { this.category = category; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }
  public String getImage() { return image; }
  public void setImage(String image) { this.image = image; }
  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }
  public String getMealTypes() { return mealTypes; }
  public void setMealTypes(String mealTypes) { this.mealTypes = mealTypes; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

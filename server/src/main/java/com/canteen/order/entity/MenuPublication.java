package com.canteen.order.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MenuPublication {
  private String id;
  private LocalDate menuDate;
  private String mealType;
  private String dishIds;
  private String dishNames;
  private String stockJson;
  private String status;
  private String publisher;
  private LocalDateTime publishedAt;
  private LocalDateTime updatedAt;

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }
  public LocalDate getMenuDate() { return menuDate; }
  public void setMenuDate(LocalDate menuDate) { this.menuDate = menuDate; }
  public String getMealType() { return mealType; }
  public void setMealType(String mealType) { this.mealType = mealType; }
  public String getDishIds() { return dishIds; }
  public void setDishIds(String dishIds) { this.dishIds = dishIds; }
  public String getDishNames() { return dishNames; }
  public void setDishNames(String dishNames) { this.dishNames = dishNames; }
  public String getStockJson() { return stockJson; }
  public void setStockJson(String stockJson) { this.stockJson = stockJson; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getPublisher() { return publisher; }
  public void setPublisher(String publisher) { this.publisher = publisher; }
  public LocalDateTime getPublishedAt() { return publishedAt; }
  public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

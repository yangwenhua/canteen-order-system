package com.canteen.order.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
  private String id;
  private String userId;
  private String mealType;
  private LocalDate pickupDate;
  private String pickupLocation;
  private String pickupCode;
  private String status;
  private BigDecimal totalAmount;
  private LocalDateTime createdAt;
  private LocalDateTime cancelledAt;
  private LocalDateTime updatedAt;
  private List<OrderItem> items = new ArrayList<>();
  private Integer itemCount;

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }
  public String getUserId() { return userId; }
  public void setUserId(String userId) { this.userId = userId; }
  public String getMealType() { return mealType; }
  public void setMealType(String mealType) { this.mealType = mealType; }
  public LocalDate getPickupDate() { return pickupDate; }
  public void setPickupDate(LocalDate pickupDate) { this.pickupDate = pickupDate; }
  public String getPickupLocation() { return pickupLocation; }
  public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }
  public String getPickupCode() { return pickupCode; }
  public void setPickupCode(String pickupCode) { this.pickupCode = pickupCode; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public BigDecimal getTotalAmount() { return totalAmount; }
  public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getCancelledAt() { return cancelledAt; }
  public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
  public List<OrderItem> getItems() { return items; }
  public void setItems(List<OrderItem> items) { this.items = items; }
  public Integer getItemCount() { return itemCount; }
  public void setItemCount(Integer itemCount) { this.itemCount = itemCount; }
}

package com.canteen.order.entity;

import java.math.BigDecimal;

public class OrderItem {
  private Long id;
  private String orderId;
  private String dishId;
  private String name;
  private String category;
  private String image;
  private BigDecimal price;
  private Integer quantity;
  private BigDecimal subtotal;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getOrderId() { return orderId; }
  public void setOrderId(String orderId) { this.orderId = orderId; }
  public String getDishId() { return dishId; }
  public void setDishId(String dishId) { this.dishId = dishId; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getCategory() { return category; }
  public void setCategory(String category) { this.category = category; }
  public String getImage() { return image; }
  public void setImage(String image) { this.image = image; }
  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }
  public Integer getQuantity() { return quantity; }
  public void setQuantity(Integer quantity) { this.quantity = quantity; }
  public BigDecimal getSubtotal() { return subtotal; }
  public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}

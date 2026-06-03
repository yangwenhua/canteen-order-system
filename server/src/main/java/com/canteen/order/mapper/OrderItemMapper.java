package com.canteen.order.mapper;

import com.canteen.order.entity.OrderItem;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface OrderItemMapper {
  @Select("SELECT * FROM order_items WHERE order_id = #{orderId} ORDER BY id ASC")
  List<OrderItem> listByOrderId(String orderId);

  @Select("""
      SELECT COALESCE(SUM(oi.quantity), 0)
      FROM order_items oi
      JOIN orders o ON oi.order_id = o.id
      WHERE o.pickup_date = #{pickupDate}
        AND o.meal_type = #{mealType}
        AND o.status <> 'cancelled'
        AND oi.dish_id = #{dishId}
      """)
  int sumReservedQuantity(LocalDate pickupDate, String mealType, String dishId);

  @Insert("""
      INSERT INTO order_items (order_id, dish_id, name, category, image, price, quantity, subtotal)
      VALUES (#{orderId}, #{dishId}, #{name}, #{category}, #{image}, #{price}, #{quantity}, #{subtotal})
      """)
  void insert(OrderItem item);
}

package com.canteen.order.mapper;

import com.canteen.order.entity.Order;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface OrderMapper {
  @Select("""
      <script>
      SELECT * FROM orders
      <where>
        <if test='userId != null and userId != ""'>user_id = #{userId}</if>
        <if test='status != null and status != ""'>AND status = #{status}</if>
        <if test='mealType != null and mealType != ""'>AND meal_type = #{mealType}</if>
        <if test='pickupDate != null'>AND pickup_date = #{pickupDate}</if>
      </where>
      ORDER BY created_at DESC
      <if test='limit &gt; 0'>LIMIT #{limit} OFFSET #{offset}</if>
      </script>
      """)
  List<Order> list(String userId, String status, String mealType, LocalDate pickupDate, int limit, int offset);

  @Select("""
      <script>
      SELECT COUNT(*) FROM orders
      <where>
        <if test='userId != null and userId != ""'>user_id = #{userId}</if>
        <if test='status != null and status != ""'>AND status = #{status}</if>
        <if test='mealType != null and mealType != ""'>AND meal_type = #{mealType}</if>
        <if test='pickupDate != null'>AND pickup_date = #{pickupDate}</if>
      </where>
      </script>
      """)
  long count(String userId, String status, String mealType, LocalDate pickupDate);

  @Select("SELECT * FROM orders WHERE id = #{id}")
  Order findById(String id);

  @Select("SELECT COUNT(*) FROM orders WHERE meal_type = #{mealType}")
  long countByMealType(String mealType);

  @Insert("""
      INSERT INTO orders (id, user_id, meal_type, pickup_date, pickup_location, pickup_code, status, total_amount, created_at)
      VALUES (#{id}, #{userId}, #{mealType}, #{pickupDate}, #{pickupLocation}, #{pickupCode}, #{status}, #{totalAmount}, #{createdAt})
      """)
  void insert(Order order);

  @Update("UPDATE orders SET status='cancelled', cancelled_at=NOW(), updated_at=NOW() WHERE id=#{id} AND status='pending_pickup'")
  int cancel(String id);

  @Update("UPDATE orders SET status=#{status}, updated_at=NOW() WHERE id=#{id}")
  int updateStatus(String id, String status);
}

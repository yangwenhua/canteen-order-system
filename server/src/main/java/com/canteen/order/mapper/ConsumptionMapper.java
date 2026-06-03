package com.canteen.order.mapper;

import com.canteen.order.entity.Consumption;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ConsumptionMapper {
  @Select("""
      <script>
      SELECT * FROM consumptions
      <where>
        <if test='userId != null and userId != ""'>user_id = #{userId}</if>
      </where>
      ORDER BY occurred_at DESC
      <if test='limit &gt; 0'>LIMIT #{limit} OFFSET #{offset}</if>
      </script>
      """)
  List<Consumption> list(String userId, int limit, int offset);

  @Select("""
      <script>
      SELECT COUNT(*) FROM consumptions
      <where>
        <if test='userId != null and userId != ""'>user_id = #{userId}</if>
      </where>
      </script>
      """)
  long count(String userId);

  @Insert("""
      INSERT INTO consumptions (id, user_id, order_id, title, amount, type, status, occurred_at)
      VALUES (#{id}, #{userId}, #{orderId}, #{title}, #{amount}, #{type}, #{status}, #{occurredAt})
      """)
  void insert(Consumption consumption);

  @Update("UPDATE consumptions SET status='cancelled' WHERE order_id=#{orderId}")
  void markCancelledByOrderId(String orderId);
}

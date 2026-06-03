package com.canteen.order.mapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ReportMapper {
  @Select("""
      <script>
      SELECT COUNT(*) AS orderCount, COALESCE(SUM(total_amount), 0) AS revenue
      FROM orders
      WHERE status != 'cancelled'
      <if test='startDate != null'>AND DATE(created_at) &gt;= #{startDate}</if>
      <if test='endDate != null'>AND DATE(created_at) &lt;= #{endDate}</if>
      </script>
      """)
  Map<String, Object> summary(LocalDate startDate, LocalDate endDate);

  @Select("""
      <script>
      SELECT COUNT(*) FROM orders
      WHERE status = 'cancelled'
      <if test='startDate != null'>AND DATE(created_at) &gt;= #{startDate}</if>
      <if test='endDate != null'>AND DATE(created_at) &lt;= #{endDate}</if>
      </script>
      """)
  long cancelledCount(LocalDate startDate, LocalDate endDate);

  @Select("""
      <script>
      SELECT oi.category AS name, SUM(oi.quantity) AS value
      FROM order_items oi JOIN orders o ON oi.order_id = o.id
      WHERE o.status != 'cancelled'
      <if test='startDate != null'>AND DATE(o.created_at) &gt;= #{startDate}</if>
      <if test='endDate != null'>AND DATE(o.created_at) &lt;= #{endDate}</if>
      GROUP BY oi.category
      </script>
      """)
  List<Map<String, Object>> categoryShare(LocalDate startDate, LocalDate endDate);

  @Select("""
      <script>
      SELECT meal_type AS name, COUNT(*) AS value
      FROM orders
      WHERE status != 'cancelled'
      <if test='startDate != null'>AND DATE(created_at) &gt;= #{startDate}</if>
      <if test='endDate != null'>AND DATE(created_at) &lt;= #{endDate}</if>
      GROUP BY meal_type
      </script>
      """)
  List<Map<String, Object>> mealTypeShare(LocalDate startDate, LocalDate endDate);

  @Select("""
      <script>
      SELECT DATE(created_at) AS date, COUNT(*) AS orderCount, COALESCE(SUM(total_amount), 0) AS revenue
      FROM orders
      WHERE status != 'cancelled'
      <if test='startDate != null'>AND DATE(created_at) &gt;= #{startDate}</if>
      <if test='endDate != null'>AND DATE(created_at) &lt;= #{endDate}</if>
      GROUP BY DATE(created_at)
      ORDER BY DATE(created_at)
      </script>
      """)
  List<Map<String, Object>> daily(LocalDate startDate, LocalDate endDate);
}

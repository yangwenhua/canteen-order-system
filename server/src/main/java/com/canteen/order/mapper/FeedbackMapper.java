package com.canteen.order.mapper;

import com.canteen.order.entity.Feedback;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface FeedbackMapper {
  @Select("""
      <script>
      SELECT * FROM feedback
      <where>
        <if test='status != null and status != ""'>status = #{status}</if>
        <if test='q != null and q != ""'>AND content LIKE CONCAT('%', #{q}, '%')</if>
      </where>
      ORDER BY created_at DESC
      LIMIT #{limit} OFFSET #{offset}
      </script>
      """)
  List<Feedback> list(String status, String q, int limit, int offset);

  @Select("""
      <script>
      SELECT COUNT(*) FROM feedback
      <where>
        <if test='status != null and status != ""'>status = #{status}</if>
        <if test='q != null and q != ""'>AND content LIKE CONCAT('%', #{q}, '%')</if>
      </where>
      </script>
      """)
  long count(String status, String q);

  @Insert("INSERT INTO feedback (id, user_id, content, contact, status) VALUES (#{id}, #{userId}, #{content}, #{contact}, #{status})")
  void insert(Feedback feedback);

  @Update("UPDATE feedback SET status=#{status}, reply=#{reply}, updated_at=NOW() WHERE id=#{id}")
  int update(Feedback feedback);
}

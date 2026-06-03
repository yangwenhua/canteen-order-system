package com.canteen.order.mapper;

import com.canteen.order.entity.User;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {
  @Select("SELECT * FROM users WHERE phone = #{phone}")
  User findByPhone(String phone);

  @Select("SELECT * FROM users WHERE id = #{id}")
  User findById(String id);

  @Select("""
      <script>
      SELECT * FROM users
      <where>
        <if test='status != null and status != ""'>status = #{status}</if>
        <if test='q != null and q != ""'>AND (name LIKE CONCAT('%', #{q}, '%') OR phone LIKE CONCAT('%', #{q}, '%'))</if>
      </where>
      ORDER BY created_at DESC, id DESC
      LIMIT #{limit} OFFSET #{offset}
      </script>
      """)
  List<User> list(String status, String q, int limit, int offset);

  @Select("""
      <script>
      SELECT COUNT(*) FROM users
      <where>
        <if test='status != null and status != ""'>status = #{status}</if>
        <if test='q != null and q != ""'>AND (name LIKE CONCAT('%', #{q}, '%') OR phone LIKE CONCAT('%', #{q}, '%'))</if>
      </where>
      </script>
      """)
  long count(String status, String q);

  @Insert("""
      INSERT INTO users (id, phone, name, department, role, status)
      VALUES (#{id}, #{phone}, #{name}, #{department}, #{role}, #{status})
      """)
  void insert(User user);

  @Update("""
      UPDATE users SET phone=#{phone}, name=#{name}, department=#{department}, role=#{role},
      status=#{status}, updated_at=NOW() WHERE id=#{id}
      """)
  int update(User user);

  @Delete("DELETE FROM users WHERE id = #{id}")
  int delete(String id);
}

package com.canteen.order.mapper;

import com.canteen.order.entity.Notice;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface NoticeMapper {
  @Select("""
      <script>
      SELECT * FROM notices
      <where>
        <if test='status != null and status != ""'>status = #{status}</if>
        <if test='q != null and q != ""'>AND (title LIKE CONCAT('%', #{q}, '%') OR content LIKE CONCAT('%', #{q}, '%') OR type LIKE CONCAT('%', #{q}, '%'))</if>
      </where>
      ORDER BY published_at DESC, created_at DESC
      <if test='limit &gt; 0'>LIMIT #{limit} OFFSET #{offset}</if>
      </script>
      """)
  List<Notice> list(String status, String q, int limit, int offset);

  @Select("""
      <script>
      SELECT COUNT(*) FROM notices
      <where>
        <if test='status != null and status != ""'>status = #{status}</if>
        <if test='q != null and q != ""'>AND (title LIKE CONCAT('%', #{q}, '%') OR content LIKE CONCAT('%', #{q}, '%') OR type LIKE CONCAT('%', #{q}, '%'))</if>
      </where>
      </script>
      """)
  long count(String status, String q);

  @Select("SELECT * FROM notices WHERE id = #{id}")
  Notice findById(String id);

  @Insert("""
      INSERT INTO notices (id, title, type, content, image, publisher, published_at, status)
      VALUES (#{id}, #{title}, #{type}, #{content}, #{image}, #{publisher}, #{publishedAt}, #{status})
      """)
  void insert(Notice notice);

  @Update("""
      UPDATE notices SET title=#{title}, type=#{type}, content=#{content}, image=#{image},
      publisher=#{publisher}, published_at=#{publishedAt}, status=#{status}, updated_at=NOW()
      WHERE id=#{id}
      """)
  int update(Notice notice);

  @Delete("DELETE FROM notices WHERE id = #{id}")
  int delete(String id);
}

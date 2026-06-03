package com.canteen.order.mapper;

import com.canteen.order.entity.Category;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface CategoryMapper {
  @Select("""
      <script>
      SELECT * FROM categories
      <where>
        <if test='q != null and q != ""'>name LIKE CONCAT('%', #{q}, '%')</if>
      </where>
      ORDER BY sort_order ASC, id ASC
      LIMIT #{limit} OFFSET #{offset}
      </script>
      """)
  List<Category> list(String q, int limit, int offset);

  @Select("""
      <script>
      SELECT COUNT(*) FROM categories
      <where>
        <if test='q != null and q != ""'>name LIKE CONCAT('%', #{q}, '%')</if>
      </where>
      </script>
      """)
  long count(String q);

  @Select("SELECT * FROM categories WHERE id = #{id}")
  Category findById(Long id);

  @Insert("""
      INSERT INTO categories (name, creator, display_in_daily, sort_order)
      VALUES (#{name}, #{creator}, #{displayInDaily}, #{sortOrder})
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(Category category);

  @Update("""
      UPDATE categories SET name=#{name}, creator=#{creator}, display_in_daily=#{displayInDaily},
      sort_order=#{sortOrder}, updated_at=NOW() WHERE id=#{id}
      """)
  int update(Category category);

  @Delete("DELETE FROM categories WHERE id = #{id}")
  int delete(Long id);
}

package com.canteen.order.mapper;

import com.canteen.order.entity.Dish;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface DishMapper {
  @Select("SELECT name FROM categories WHERE display_in_daily = 1 ORDER BY sort_order ASC, id ASC")
  List<String> listCategories();

  @Select("""
      <script>
      SELECT * FROM dishes
      <where>
        <if test='status != null and status != ""'>status = #{status}</if>
        <if test='category != null and category != ""'>AND category = #{category}</if>
        <if test='mealType != null and mealType != ""'>AND FIND_IN_SET(#{mealType}, meal_types)</if>
        <if test='q != null and q != ""'>AND (name LIKE CONCAT('%', #{q}, '%') OR description LIKE CONCAT('%', #{q}, '%'))</if>
      </where>
      ORDER BY created_at ASC, id ASC
      </script>
      """)
  List<Dish> list(String status, String category, String mealType, String q);

  @Select("SELECT * FROM dishes WHERE id = #{id}")
  Dish findById(String id);

  @Select("""
      <script>
      SELECT * FROM dishes WHERE id IN
      <foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>
      </script>
      """)
  List<Dish> findByIds(List<String> ids);

  @Insert("""
      INSERT INTO dishes (id, category, name, description, image, price, meal_types, status)
      VALUES (#{id}, #{category}, #{name}, #{description}, #{image}, #{price}, #{mealTypes}, #{status})
      """)
  void insert(Dish dish);

  @Update("""
      UPDATE dishes SET category=#{category}, name=#{name}, description=#{description}, image=#{image},
      price=#{price}, meal_types=#{mealTypes}, status=#{status}, updated_at=NOW() WHERE id=#{id}
      """)
  int update(Dish dish);

  @Delete("DELETE FROM dishes WHERE id = #{id}")
  int delete(String id);
}

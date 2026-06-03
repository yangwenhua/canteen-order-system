package com.canteen.order.mapper;

import com.canteen.order.entity.MenuPublication;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface MenuPublicationMapper {
  @Select("""
      <script>
      SELECT * FROM menu_publications
      <where>
        <if test='menuDate != null'>menu_date = #{menuDate}</if>
        <if test='mealType != null and mealType != ""'>AND meal_type = #{mealType}</if>
        <if test='status != null and status != ""'>AND status = #{status}</if>
      </where>
      ORDER BY menu_date DESC, FIELD(meal_type, 'breakfast', 'lunch'), published_at DESC
      LIMIT #{limit} OFFSET #{offset}
      </script>
      """)
  List<MenuPublication> list(LocalDate menuDate, String mealType, String status, int limit, int offset);

  @Select("""
      <script>
      SELECT COUNT(*) FROM menu_publications
      <where>
        <if test='menuDate != null'>menu_date = #{menuDate}</if>
        <if test='mealType != null and mealType != ""'>AND meal_type = #{mealType}</if>
        <if test='status != null and status != ""'>AND status = #{status}</if>
      </where>
      </script>
      """)
  long count(LocalDate menuDate, String mealType, String status);

  @Select("SELECT * FROM menu_publications WHERE id = #{id}")
  MenuPublication findById(String id);

  @Select("SELECT * FROM menu_publications WHERE menu_date = #{menuDate} AND meal_type = #{mealType} AND status = 'published' LIMIT 1")
  MenuPublication findPublished(LocalDate menuDate, String mealType);

  @Select("SELECT * FROM menu_publications WHERE menu_date = #{menuDate} AND meal_type = #{mealType} LIMIT 1")
  MenuPublication findByDateMeal(LocalDate menuDate, String mealType);

  @Select("SELECT * FROM menu_publications WHERE menu_date = #{menuDate} AND meal_type = #{mealType} AND status = 'published' LIMIT 1 FOR UPDATE")
  MenuPublication findPublishedForUpdate(LocalDate menuDate, String mealType);

  @Select("""
      SELECT * FROM menu_publications
      WHERE menu_date BETWEEN #{startDate} AND #{endDate}
      ORDER BY menu_date ASC, FIELD(meal_type, 'breakfast', 'lunch')
      """)
  List<MenuPublication> listRange(LocalDate startDate, LocalDate endDate);

  @Insert("""
      INSERT INTO menu_publications (id, menu_date, meal_type, dish_ids, dish_names, stock_json, status, publisher, published_at)
      VALUES (#{id}, #{menuDate}, #{mealType}, #{dishIds}, #{dishNames}, #{stockJson}, #{status}, #{publisher}, NOW())
      """)
  void insert(MenuPublication publication);

  @Update("""
      UPDATE menu_publications SET menu_date=#{menuDate}, meal_type=#{mealType}, dish_ids=#{dishIds},
      dish_names=#{dishNames}, stock_json=#{stockJson}, status=#{status}, publisher=#{publisher},
      updated_at=NOW() WHERE id=#{id}
      """)
  int update(MenuPublication publication);

  @Delete("DELETE FROM menu_publications WHERE id = #{id}")
  int delete(String id);
}

package com.canteen.order.mapper;

import com.canteen.order.entity.SurveyQuestion;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface SurveyQuestionMapper {
  @Select("""
      <script>
      SELECT * FROM survey_questions
      <where>
        <if test='status != null and status != ""'>status = #{status}</if>
      </where>
      ORDER BY sort_order ASC, created_at ASC
      LIMIT #{limit} OFFSET #{offset}
      </script>
      """)
  List<SurveyQuestion> list(String status, int limit, int offset);

  @Select("""
      <script>
      SELECT COUNT(*) FROM survey_questions
      <where>
        <if test='status != null and status != ""'>status = #{status}</if>
      </where>
      </script>
      """)
  long count(String status);

  @Select("SELECT * FROM survey_questions WHERE id = #{id}")
  SurveyQuestion findById(String id);

  @Insert("""
      INSERT INTO survey_questions (id, title, type, options_json, required_flag, sort_order, status)
      VALUES (#{id}, #{title}, #{type}, #{optionsJson}, #{requiredFlag}, #{sortOrder}, #{status})
      """)
  void insert(SurveyQuestion question);

  @Update("""
      UPDATE survey_questions SET title=#{title}, type=#{type}, options_json=#{optionsJson},
      required_flag=#{requiredFlag}, sort_order=#{sortOrder}, status=#{status}, updated_at=NOW() WHERE id=#{id}
      """)
  int update(SurveyQuestion question);

  @Delete("DELETE FROM survey_questions WHERE id = #{id}")
  int delete(String id);
}

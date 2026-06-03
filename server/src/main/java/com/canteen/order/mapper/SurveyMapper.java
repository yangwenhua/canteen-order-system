package com.canteen.order.mapper;

import com.canteen.order.entity.Survey;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface SurveyMapper {
  @Select("SELECT * FROM surveys ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}")
  List<Survey> list(int limit, int offset);

  @Select("SELECT COUNT(*) FROM surveys")
  long count();

  @Insert("INSERT INTO surveys (id, user_id, answers_json, status) VALUES (#{id}, #{userId}, #{answersJson}, #{status})")
  void insert(Survey survey);
}

package com.canteen.order.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LogMapper {
  @Insert("INSERT INTO operation_logs (id, action, target, detail) VALUES (#{id}, #{action}, #{target}, #{detail})")
  void insertOperation(String id, String action, String target, String detail);

  @Insert("INSERT INTO external_push_logs (id, target, payload, skipped, reason) VALUES (#{id}, #{target}, #{payload}, 1, #{reason})")
  void insertExternal(String id, String target, String payload, String reason);
}

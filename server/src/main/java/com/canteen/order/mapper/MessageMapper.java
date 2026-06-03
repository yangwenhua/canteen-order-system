package com.canteen.order.mapper;

import com.canteen.order.entity.Message;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface MessageMapper {
  @Select("""
      <script>
      SELECT * FROM messages
      <where>
        <if test='userId != null and userId != ""'>user_id = #{userId}</if>
      </where>
      ORDER BY created_at DESC
      <if test='limit &gt; 0'>LIMIT #{limit} OFFSET #{offset}</if>
      </script>
      """)
  List<Message> list(String userId, int limit, int offset);

  @Insert("INSERT INTO messages (id, user_id, title, content, `read`, created_at) VALUES (#{id}, #{userId}, #{title}, #{content}, #{read}, #{createdAt})")
  void insert(Message message);

  @Update("UPDATE messages SET `read`=1 WHERE id=#{id}")
  int markRead(String id);

  @Update("""
      <script>
      UPDATE messages SET `read`=1
      <where>
        <if test='userId != null and userId != ""'>user_id = #{userId}</if>
      </where>
      </script>
      """)
  int markAllRead(String userId);
}

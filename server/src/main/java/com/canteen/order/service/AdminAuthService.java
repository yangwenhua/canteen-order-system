package com.canteen.order.service;

import com.canteen.order.config.BusinessException;
import com.canteen.order.entity.User;
import com.canteen.order.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {
  private final UserMapper userMapper;

  public AdminAuthService(UserMapper userMapper) {
    this.userMapper = userMapper;
  }

  public User requireAdmin(String authorization) {
    String token = authorization == null ? "" : authorization.replaceFirst("(?i)^Bearer\\s+", "");
    if (!token.startsWith("mock-token-")) {
      throw BusinessException.forbidden("无后台访问权限");
    }
    User user = userMapper.findById(token.substring("mock-token-".length()));
    if (user == null || !("admin".equals(user.getRole()) || "manager".equals(user.getRole()))) {
      throw BusinessException.forbidden("无后台访问权限");
    }
    return user;
  }
}

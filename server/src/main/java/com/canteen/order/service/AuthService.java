package com.canteen.order.service;

import com.canteen.order.config.BusinessException;
import com.canteen.order.dto.AuthResult;
import com.canteen.order.dto.Requests.LoginRequest;
import com.canteen.order.entity.User;
import com.canteen.order.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final UserMapper userMapper;

  public AuthService(UserMapper userMapper) {
    this.userMapper = userMapper;
  }

  public AuthResult login(LoginRequest request) {
    if (request.phone() == null || !request.phone().matches("^1\\d{10}$")) {
      throw BusinessException.badRequest("手机号格式不正确");
    }
    if (request.code() == null || request.code().isBlank()) {
      throw BusinessException.badRequest("验证码不能为空");
    }
    User user = userMapper.findByPhone(request.phone());
    if (user == null || !"active".equals(user.getStatus())) {
      throw BusinessException.forbidden("该应用暂不对外部人员开放");
    }
    return new AuthResult("mock-token-" + user.getId(), user);
  }
}

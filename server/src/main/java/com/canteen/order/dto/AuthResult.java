package com.canteen.order.dto;

import com.canteen.order.entity.User;

public record AuthResult(String token, User user) {}

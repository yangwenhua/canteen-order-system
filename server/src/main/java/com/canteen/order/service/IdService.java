package com.canteen.order.service;

import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class IdService {
  public String create(String prefix) {
    return prefix + "-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6);
  }
}

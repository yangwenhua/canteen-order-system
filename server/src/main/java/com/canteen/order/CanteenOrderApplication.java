package com.canteen.order;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.canteen.order.mapper")
public class CanteenOrderApplication {
  public static void main(String[] args) {
    SpringApplication.run(CanteenOrderApplication.class, args);
  }
}

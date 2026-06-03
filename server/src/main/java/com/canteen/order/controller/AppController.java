package com.canteen.order.controller;

import com.canteen.order.dto.ApiResponse;
import com.canteen.order.dto.Requests.*;
import com.canteen.order.service.AuthService;
import com.canteen.order.service.CanteenService;
import com.canteen.order.service.OrderService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AppController {
  private final AuthService authService;
  private final CanteenService canteenService;
  private final OrderService orderService;

  public AppController(AuthService authService, CanteenService canteenService, OrderService orderService) {
    this.authService = authService;
    this.canteenService = canteenService;
    this.orderService = orderService;
  }

  @GetMapping("/health")
  public ApiResponse<Map<String, Object>> health() {
    return ApiResponse.ok(Map.of("status", "ok", "service", "canteen-order-server"));
  }

  @PostMapping("/auth/login")
  public ApiResponse<?> login(@Valid @RequestBody LoginRequest request) {
    return ApiResponse.ok(authService.login(request));
  }

  @GetMapping("/notices")
  public ApiResponse<?> notices() {
    return ApiResponse.ok(canteenService.publicNotices());
  }

  @GetMapping("/menu")
  public ApiResponse<?> menu(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    return ApiResponse.ok(canteenService.menu(date));
  }

  @GetMapping("/dishes")
  public ApiResponse<?> dishes(
      @RequestParam(required = false) String category,
      @RequestParam(required = false) String mealType,
      @RequestParam(required = false) String q
  ) {
    return ApiResponse.ok(canteenService.dishes(category, mealType, q));
  }

  @PostMapping("/orders")
  public ApiResponse<?> createOrder(@Valid @RequestBody CreateOrderRequest request) {
    return ApiResponse.ok(orderService.create(request));
  }

  @GetMapping("/orders")
  public ApiResponse<?> orders(
      @RequestParam(required = false) String userId,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupDate
  ) {
    return ApiResponse.ok(orderService.list(userId, status, pickupDate, 0, 0));
  }

  @GetMapping("/orders/{id}")
  public ApiResponse<?> orderDetail(@PathVariable String id) {
    return ApiResponse.ok(orderService.detail(id));
  }

  @PostMapping("/orders/{id}/cancel")
  public ApiResponse<?> cancelOrder(@PathVariable String id) {
    return ApiResponse.ok(orderService.cancel(id));
  }

  @GetMapping("/consumptions")
  public ApiResponse<?> consumptions(@RequestParam(required = false) String userId) {
    return ApiResponse.ok(canteenService.consumptions(userId));
  }

  @GetMapping("/messages")
  public ApiResponse<?> messages(@RequestParam(required = false) String userId) {
    return ApiResponse.ok(canteenService.messages(userId));
  }

  @PostMapping("/messages/{id}/read")
  public ApiResponse<?> readMessage(@PathVariable String id) {
    return ApiResponse.ok(canteenService.markRead(id));
  }

  @PostMapping("/messages/read-all")
  public ApiResponse<?> readAll(@RequestBody(required = false) MessageReadAllRequest request) {
    return ApiResponse.ok(canteenService.markAllRead(request == null ? null : request.userId()));
  }

  @PostMapping("/feedback")
  public ApiResponse<?> feedback(@Valid @RequestBody FeedbackRequest request) {
    return ApiResponse.ok(canteenService.createFeedback(request));
  }

  @PostMapping("/surveys")
  public ApiResponse<?> survey(@RequestBody SurveyRequest request) {
    return ApiResponse.ok(canteenService.createSurvey(request));
  }

  @GetMapping("/surveys/config")
  public ApiResponse<?> surveyConfig() {
    return ApiResponse.ok(canteenService.surveyConfig());
  }

  @GetMapping("/reports/summary")
  public ApiResponse<?> summary(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @RequestParam(required = false) Integer target
  ) {
    return ApiResponse.ok(canteenService.summary(startDate, endDate, target));
  }

  @GetMapping("/reports/daily")
  public ApiResponse<?> daily(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
  ) {
    return ApiResponse.ok(canteenService.daily(startDate, endDate));
  }

  @GetMapping("/integrations/status")
  public ApiResponse<?> integrationStatus() {
    return ApiResponse.ok(canteenService.integrationStatus());
  }

  @PostMapping("/integrations/reserve-push")
  public ApiResponse<?> reservePush(@RequestBody(required = false) ReservePushRequest request) {
    return ApiResponse.ok(canteenService.reservePush(request == null ? new ReservePushRequest("unknown", Map.of()) : request));
  }
}

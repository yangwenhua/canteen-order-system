package com.canteen.order.controller;

import com.canteen.order.dto.ApiResponse;
import com.canteen.order.dto.Requests.*;
import com.canteen.order.service.AdminAuthService;
import com.canteen.order.service.AdminService;
import com.canteen.order.service.CanteenService;
import com.canteen.order.service.OrderService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
  private final AdminAuthService adminAuthService;
  private final AdminService adminService;
  private final CanteenService canteenService;
  private final OrderService orderService;

  public AdminController(AdminAuthService adminAuthService, AdminService adminService, CanteenService canteenService, OrderService orderService) {
    this.adminAuthService = adminAuthService;
    this.adminService = adminService;
    this.canteenService = canteenService;
    this.orderService = orderService;
  }

  @GetMapping("/users")
  public ApiResponse<?> users(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(required = false) String status, @RequestParam(required = false) String q, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "50") int pageSize) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.users(status, q, page, pageSize));
  }

  @PostMapping("/users")
  public ApiResponse<?> createUser(@RequestHeader(value = "Authorization", required = false) String auth, @RequestBody AdminUserRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.createUser(request));
  }

  @PutMapping("/users/{id}")
  public ApiResponse<?> updateUser(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id, @RequestBody AdminUserRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.updateUser(id, request));
  }

  @DeleteMapping("/users/{id}")
  public ApiResponse<?> deleteUser(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id) {
    adminAuthService.requireAdmin(auth);
    adminService.deleteUser(id);
    return ApiResponse.ok();
  }

  @GetMapping("/categories")
  public ApiResponse<?> categories(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(required = false) String q, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "50") int pageSize) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.categories(q, page, pageSize));
  }

  @PostMapping("/categories")
  public ApiResponse<?> createCategory(@RequestHeader(value = "Authorization", required = false) String auth, @RequestBody AdminCategoryRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.createCategory(request));
  }

  @PutMapping("/categories/{id}")
  public ApiResponse<?> updateCategory(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable Long id, @RequestBody AdminCategoryRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.updateCategory(id, request));
  }

  @DeleteMapping("/categories/{id}")
  public ApiResponse<?> deleteCategory(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable Long id) {
    adminAuthService.requireAdmin(auth);
    adminService.deleteCategory(id);
    return ApiResponse.ok();
  }

  @PostMapping("/uploads")
  public ApiResponse<?> upload(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam("file") MultipartFile file) throws IOException {
    adminAuthService.requireAdmin(auth);
    if (file.isEmpty()) return ApiResponse.fail(400, "请选择上传文件");
    String original = file.getOriginalFilename() == null ? "image.png" : file.getOriginalFilename();
    String suffix = original.contains(".") ? original.substring(original.lastIndexOf('.')) : ".png";
    String filename = UUID.randomUUID() + suffix;
    Path dir = Path.of("uploads");
    Files.createDirectories(dir);
    Files.copy(file.getInputStream(), dir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
    return ApiResponse.ok(Map.of("url", "/uploads/" + filename));
  }

  @GetMapping("/dishes")
  public ApiResponse<?> dishes(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(required = false) String status, @RequestParam(required = false) String category, @RequestParam(required = false) String mealType, @RequestParam(required = false) String q, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "50") int pageSize) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.dishes(status, category, mealType, q, page, pageSize));
  }

  @PostMapping("/dishes")
  public ApiResponse<?> createDish(@RequestHeader(value = "Authorization", required = false) String auth, @RequestBody AdminDishRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.createDish(request));
  }

  @PutMapping("/dishes/{id}")
  public ApiResponse<?> updateDish(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id, @RequestBody AdminDishRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.updateDish(id, request));
  }

  @DeleteMapping("/dishes/{id}")
  public ApiResponse<?> deleteDish(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id) {
    adminAuthService.requireAdmin(auth);
    adminService.deleteDish(id);
    return ApiResponse.ok();
  }

  @GetMapping("/notices")
  public ApiResponse<?> notices(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(required = false) String status, @RequestParam(required = false) String q, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "50") int pageSize) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.notices(status, q, page, pageSize));
  }

  @PostMapping("/notices")
  public ApiResponse<?> createNotice(@RequestHeader(value = "Authorization", required = false) String auth, @RequestBody AdminNoticeRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.createNotice(request));
  }

  @PutMapping("/notices/{id}")
  public ApiResponse<?> updateNotice(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id, @RequestBody AdminNoticeRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.updateNotice(id, request));
  }

  @DeleteMapping("/notices/{id}")
  public ApiResponse<?> deleteNotice(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id) {
    adminAuthService.requireAdmin(auth);
    adminService.deleteNotice(id);
    return ApiResponse.ok();
  }

  @GetMapping("/orders")
  public ApiResponse<?> orders(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(required = false) String userId, @RequestParam(required = false) String status, @RequestParam(required = false) String mealType, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupDate, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "50") int pageSize) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.orders(userId, status, mealType, pickupDate, page, pageSize));
  }

  @GetMapping("/orders/{id}")
  public ApiResponse<?> order(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(orderService.detail(id));
  }

  @PostMapping("/orders/{id}/status")
  public ApiResponse<?> orderStatus(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id, @RequestBody StatusRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(orderService.updateStatus(id, request.status()));
  }

  @GetMapping("/menu-publications")
  public ApiResponse<?> menuPublications(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate menuDate, @RequestParam(required = false) String mealType, @RequestParam(required = false) String status, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "50") int pageSize) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.menuPublications(menuDate, mealType, status, page, pageSize));
  }

  @GetMapping("/menu-week")
  public ApiResponse<?> menuWeek(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.menuWeek(weekStart));
  }

  @PostMapping("/menu-week")
  public ApiResponse<?> saveMenuWeek(@RequestHeader(value = "Authorization", required = false) String auth, @RequestBody AdminMenuWeekRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.saveMenuWeek(request));
  }

  @PostMapping("/menu-publications")
  public ApiResponse<?> createMenuPublication(@RequestHeader(value = "Authorization", required = false) String auth, @RequestBody AdminMenuPublicationRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.createMenuPublication(request));
  }

  @PutMapping("/menu-publications/{id}")
  public ApiResponse<?> updateMenuPublication(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id, @RequestBody AdminMenuPublicationRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.updateMenuPublication(id, request));
  }

  @DeleteMapping("/menu-publications/{id}")
  public ApiResponse<?> deleteMenuPublication(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id) {
    adminAuthService.requireAdmin(auth);
    adminService.deleteMenuPublication(id);
    return ApiResponse.ok();
  }

  @GetMapping("/feedback")
  public ApiResponse<?> feedback(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(required = false) String status, @RequestParam(required = false) String q, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "50") int pageSize) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(canteenService.adminFeedback(status, q, page, pageSize));
  }

  @PutMapping("/feedback/{id}")
  public ApiResponse<?> feedbackUpdate(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id, @RequestBody AdminFeedbackRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(canteenService.updateFeedback(id, request));
  }

  @GetMapping("/surveys")
  public ApiResponse<?> surveys(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "50") int pageSize) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(canteenService.adminSurveys(page, pageSize));
  }

  @GetMapping("/survey-questions")
  public ApiResponse<?> surveyQuestions(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(required = false) String status, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "50") int pageSize) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.surveyQuestions(status, page, pageSize));
  }

  @PostMapping("/survey-questions")
  public ApiResponse<?> createSurveyQuestion(@RequestHeader(value = "Authorization", required = false) String auth, @RequestBody AdminSurveyQuestionRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.createSurveyQuestion(request));
  }

  @PutMapping("/survey-questions/{id}")
  public ApiResponse<?> updateSurveyQuestion(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id, @RequestBody AdminSurveyQuestionRequest request) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(adminService.updateSurveyQuestion(id, request));
  }

  @DeleteMapping("/survey-questions/{id}")
  public ApiResponse<?> deleteSurveyQuestion(@RequestHeader(value = "Authorization", required = false) String auth, @PathVariable String id) {
    adminAuthService.requireAdmin(auth);
    adminService.deleteSurveyQuestion(id);
    return ApiResponse.ok();
  }

  @GetMapping("/consumptions")
  public ApiResponse<?> consumptions(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(required = false) String userId, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "50") int pageSize) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(canteenService.adminConsumptions(userId, page, pageSize));
  }

  @GetMapping("/messages")
  public ApiResponse<?> messages(@RequestHeader(value = "Authorization", required = false) String auth, @RequestParam(required = false) String userId) {
    adminAuthService.requireAdmin(auth);
    return ApiResponse.ok(canteenService.messages(userId));
  }
}

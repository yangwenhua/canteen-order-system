package com.canteen.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Requests {
  public record LoginRequest(@NotBlank String phone, @NotBlank String code) {}

  public record OrderItemRequest(@NotBlank String dishId, Integer quantity) {}

  public record CreateOrderRequest(
      String userId,
      String mealType,
      LocalDate pickupDate,
      String pickupLocation,
      @NotEmpty List<OrderItemRequest> items
  ) {}

  public record FeedbackRequest(String userId, @NotBlank String content, String contact) {}

  public record SurveyRequest(String userId, Map<String, Object> answers) {}

  public record MessageReadAllRequest(String userId) {}

  public record StatusRequest(@NotBlank String status) {}

  public record ReservePushRequest(String target, Map<String, Object> payload) {}

  public record AdminUserRequest(String phone, String name, String department, String role, String status) {}

  public record AdminDishRequest(
      String category,
      String name,
      String description,
      String image,
      BigDecimal price,
      List<String> mealTypes,
      String status
  ) {}

  public record AdminNoticeRequest(
      String title,
      String type,
      String content,
      String image,
      String publisher,
      LocalDate publishedAt,
      String status
  ) {}

  public record AdminFeedbackRequest(String status, String reply) {}

  public record AdminMenuPublicationRequest(
      LocalDate menuDate,
      String mealType,
      List<String> dishIds,
      List<String> dishNames,
      Map<String, Integer> stocks,
      String status,
      String publisher
  ) {}

  public record AdminMenuWeekItemRequest(String dishId, Integer stock) {}

  public record AdminMenuWeekDayRequest(
      LocalDate menuDate,
      List<AdminMenuWeekItemRequest> breakfast,
      List<AdminMenuWeekItemRequest> lunch
  ) {}

  public record AdminMenuWeekRequest(
      LocalDate weekStart,
      String status,
      String publisher,
      List<AdminMenuWeekDayRequest> days
  ) {}

  public record AdminCategoryRequest(
      String name,
      String creator,
      Boolean displayInDaily,
      Integer sortOrder
  ) {}

  public record AdminSurveyQuestionRequest(
      String title,
      String type,
      List<String> options,
      Boolean requiredFlag,
      Integer sortOrder,
      String status
  ) {}
}

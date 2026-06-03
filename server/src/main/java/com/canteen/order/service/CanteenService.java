package com.canteen.order.service;

import com.canteen.order.config.BusinessException;
import com.canteen.order.dto.PageResult;
import com.canteen.order.dto.Requests.*;
import com.canteen.order.entity.*;
import com.canteen.order.mapper.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class CanteenService {
  private final DishMapper dishMapper;
  private final MenuPublicationMapper menuPublicationMapper;
  private final OrderItemMapper orderItemMapper;
  private final SurveyQuestionMapper surveyQuestionMapper;
  private final NoticeMapper noticeMapper;
  private final FeedbackMapper feedbackMapper;
  private final SurveyMapper surveyMapper;
  private final MessageMapper messageMapper;
  private final ConsumptionMapper consumptionMapper;
  private final ReportMapper reportMapper;
  private final LogMapper logMapper;
  private final IdService idService;
  private final ObjectMapper objectMapper;

  public CanteenService(
      DishMapper dishMapper,
      MenuPublicationMapper menuPublicationMapper,
      OrderItemMapper orderItemMapper,
      SurveyQuestionMapper surveyQuestionMapper,
      NoticeMapper noticeMapper,
      FeedbackMapper feedbackMapper,
      SurveyMapper surveyMapper,
      MessageMapper messageMapper,
      ConsumptionMapper consumptionMapper,
      ReportMapper reportMapper,
      LogMapper logMapper,
      IdService idService,
      ObjectMapper objectMapper
  ) {
    this.dishMapper = dishMapper;
    this.menuPublicationMapper = menuPublicationMapper;
    this.orderItemMapper = orderItemMapper;
    this.surveyQuestionMapper = surveyQuestionMapper;
    this.noticeMapper = noticeMapper;
    this.feedbackMapper = feedbackMapper;
    this.surveyMapper = surveyMapper;
    this.messageMapper = messageMapper;
    this.consumptionMapper = consumptionMapper;
    this.reportMapper = reportMapper;
    this.logMapper = logMapper;
    this.idService = idService;
    this.objectMapper = objectMapper;
  }

  public Map<String, Object> dishes(String category, String mealType, String q) {
    return Map.of(
        "categories", dishMapper.listCategories(),
        "dishes", dishMapper.list("on_sale", category, mealType, q)
    );
  }

  public List<Notice> publicNotices() {
    return noticeMapper.list("published", null, 0, 0);
  }

  public Map<String, Object> menu(LocalDate date) {
    LocalDate target = date == null ? LocalDate.now() : date;
    MenuPublication breakfast = menuPublicationMapper.findPublished(target, "breakfast");
    MenuPublication lunch = menuPublicationMapper.findPublished(target, "lunch");
    List<Map<String, Object>> breakfastItems = menuItems(breakfast);
    List<Map<String, Object>> lunchItems = menuItems(lunch);
    return Map.of(
        "date", target,
        "template", "default",
        "breakfast", menuNames(breakfast, List.of("肉丝面", "大肉包", "油条", "南瓜粥", "肠粉", "胡辣汤")),
        "lunch", menuNames(lunch, List.of("荤素搭配套餐", "牛腱子卤肉", "家常炒菜", "蔬菜汤汁")),
        "breakfastItems", breakfastItems,
        "lunchItems", lunchItems,
        "generated", breakfast == null && lunch == null
    );
  }

  public List<SurveyQuestion> surveyConfig() {
    return surveyQuestionMapper.list("enabled", 200, 0);
  }

  public Feedback createFeedback(FeedbackRequest request) {
    if (request.content() == null || request.content().isBlank()) {
      throw BusinessException.badRequest("反馈内容不能为空");
    }
    Feedback feedback = new Feedback();
    feedback.setId(idService.create("feedback"));
    feedback.setUserId(blankDefault(request.userId(), "user-1"));
    feedback.setContent(request.content().trim());
    feedback.setContact(blankDefault(request.contact(), ""));
    feedback.setStatus("pending");
    feedbackMapper.insert(feedback);
    return feedback;
  }

  public Survey createSurvey(SurveyRequest request) {
    if (request.answers() == null || request.answers().isEmpty()) {
      throw BusinessException.badRequest("问卷答案不能为空");
    }
    Survey survey = new Survey();
    survey.setId(idService.create("survey"));
    survey.setUserId(blankDefault(request.userId(), "user-1"));
    survey.setAnswersJson(toJson(request.answers()));
    survey.setStatus("submitted");
    surveyMapper.insert(survey);
    return survey;
  }

  public List<Message> messages(String userId) {
    return messageMapper.list(userId, 0, 0);
  }

  public Map<String, Object> markRead(String id) {
    if (messageMapper.markRead(id) <= 0) {
      throw BusinessException.notFound("消息不存在");
    }
    return Map.of("updated", true);
  }

  public Map<String, Object> markAllRead(String userId) {
    return Map.of("updated", messageMapper.markAllRead(userId));
  }

  public List<Consumption> consumptions(String userId) {
    return consumptionMapper.list(userId, 0, 0);
  }

  public Map<String, Object> summary(LocalDate startDate, LocalDate endDate, Integer target) {
    Map<String, Object> base = reportMapper.summary(startDate, endDate);
    long orderCount = ((Number) base.getOrDefault("orderCount", 0)).longValue();
    BigDecimal revenue = new BigDecimal(String.valueOf(base.getOrDefault("revenue", "0")));
    int targetValue = target == null || target <= 0 ? 100 : target;
    Map<String, Object> result = new LinkedHashMap<>();
    Map<String, Object> range = new LinkedHashMap<>();
    range.put("startDate", startDate);
    range.put("endDate", endDate);
    result.put("range", range);
    result.put("orderCount", orderCount);
    result.put("cancelledCount", reportMapper.cancelledCount(startDate, endDate));
    result.put("revenue", revenue);
    result.put("categoryShare", toShareMap(reportMapper.categoryShare(startDate, endDate)));
    result.put("mealTypeShare", toShareMap(reportMapper.mealTypeShare(startDate, endDate)));
    result.put("targetAchievementRate", BigDecimal.valueOf(orderCount).divide(BigDecimal.valueOf(targetValue), 4, java.math.RoundingMode.HALF_UP));
    result.put("risk", orderCount == 0 ? "no_order_data" : "normal");
    return result;
  }

  public List<Map<String, Object>> daily(LocalDate startDate, LocalDate endDate) {
    return reportMapper.daily(startDate, endDate);
  }

  public Map<String, Object> reservePush(ReservePushRequest request) {
    String target = blankDefault(request.target(), "unknown");
    String payload = toJson(request.payload() == null ? Map.of() : request.payload());
    logMapper.insertExternal(idService.create("external"), target, payload, "external_integration_reserved");
    return Map.of("target", target, "payload", request.payload() == null ? Map.of() : request.payload(), "skipped", true, "reason", "external_integration_reserved");
  }

  public Map<String, Object> integrationStatus() {
    return Map.of(
        "modelService", Map.of("enabled", false, "name", "模型服务", "status", "reserved"),
        "koaSystem", Map.of("enabled", false, "name", "KOA系统", "status", "reserved")
    );
  }

  public PageResult<Feedback> adminFeedback(String status, String q, int page, int pageSize) {
    int[] paging = paging(page, pageSize);
    return new PageResult<>(feedbackMapper.list(status, q, paging[1], paging[0]), page, paging[1], feedbackMapper.count(status, q));
  }

  public Feedback updateFeedback(String id, AdminFeedbackRequest request) {
    Feedback feedback = new Feedback();
    feedback.setId(id);
    feedback.setStatus(blankDefault(request.status(), "processed"));
    feedback.setReply(blankDefault(request.reply(), ""));
    if (feedbackMapper.update(feedback) <= 0) {
      throw BusinessException.notFound("反馈不存在");
    }
    return feedback;
  }

  public PageResult<Survey> adminSurveys(int page, int pageSize) {
    int[] paging = paging(page, pageSize);
    return new PageResult<>(surveyMapper.list(paging[1], paging[0]), page, paging[1], surveyMapper.count());
  }

  public PageResult<Consumption> adminConsumptions(String userId, int page, int pageSize) {
    int[] paging = paging(page, pageSize);
    return new PageResult<>(consumptionMapper.list(userId, paging[1], paging[0]), page, paging[1], consumptionMapper.count(userId));
  }

  private List<String> menuNames(MenuPublication publication, List<String> fallback) {
    if (publication == null) return fallback;
    List<String> ids = splitCsv(publication.getDishIds());
    if (!ids.isEmpty()) {
      Map<String, Dish> byId = new HashMap<>();
      for (Dish dish : dishMapper.findByIds(ids)) byId.put(dish.getId(), dish);
      return ids.stream().map(id -> byId.containsKey(id) ? byId.get(id).getName() : id).toList();
    }
    return splitCsv(publication.getDishNames());
  }

  private List<Map<String, Object>> menuItems(MenuPublication publication) {
    if (publication == null) return List.of();
    List<String> ids = splitCsv(publication.getDishIds());
    if (ids.isEmpty()) return List.of();
    Map<String, Integer> stocks = readStock(publication.getStockJson());
    Map<String, Dish> byId = new HashMap<>();
    for (Dish dish : dishMapper.findByIds(ids)) byId.put(dish.getId(), dish);
    List<Map<String, Object>> items = new ArrayList<>();
    for (String id : ids) {
      Dish dish = byId.get(id);
      if (dish == null) continue;
      Map<String, Object> item = new LinkedHashMap<>();
      item.put("id", dish.getId());
      item.put("dishId", dish.getId());
      item.put("category", dish.getCategory());
      item.put("name", dish.getName());
      item.put("description", dish.getDescription());
      item.put("image", dish.getImage());
      item.put("price", dish.getPrice());
      item.put("mealTypes", dish.getMealTypes());
      int totalStock = stocks.getOrDefault(id, 0);
      int reserved = orderItemMapper.sumReservedQuantity(publication.getMenuDate(), publication.getMealType(), id);
      item.put("stock", Math.max(totalStock - reserved, 0));
      item.put("totalStock", totalStock);
      items.add(item);
    }
    return items;
  }

  private Map<String, Integer> readStock(String value) {
    if (value == null || value.isBlank()) return Map.of();
    try {
      return objectMapper.readValue(value, objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Integer.class));
    } catch (JsonProcessingException error) {
      return Map.of();
    }
  }

  private List<String> splitCsv(String value) {
    if (value == null || value.isBlank()) return List.of();
    return Arrays.stream(value.split(",")).map(String::trim).filter(item -> !item.isBlank()).toList();
  }

  private String blankDefault(String value, String fallback) {
    return value == null || value.isBlank() ? fallback : value;
  }

  private String toJson(Object value) {
    try {
      return objectMapper.writeValueAsString(value);
    } catch (JsonProcessingException error) {
      throw BusinessException.badRequest("JSON 数据格式不正确");
    }
  }

  private Map<String, Object> toShareMap(List<Map<String, Object>> rows) {
    Map<String, Object> map = new LinkedHashMap<>();
    for (Map<String, Object> row : rows) {
      map.put(String.valueOf(row.get("name")), row.get("value"));
    }
    return map;
  }

  private int[] paging(int page, int pageSize) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 200);
    return new int[] {(safePage - 1) * safeSize, safeSize};
  }
}

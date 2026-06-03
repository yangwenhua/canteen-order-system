package com.canteen.order.service;

import com.canteen.order.config.BusinessException;
import com.canteen.order.dto.PageResult;
import com.canteen.order.dto.Requests.*;
import com.canteen.order.entity.*;
import com.canteen.order.mapper.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
  private final UserMapper userMapper;
  private final CategoryMapper categoryMapper;
  private final DishMapper dishMapper;
  private final NoticeMapper noticeMapper;
  private final MenuPublicationMapper menuPublicationMapper;
  private final SurveyQuestionMapper surveyQuestionMapper;
  private final OrderService orderService;
  private final IdService idService;
  private final ObjectMapper objectMapper;

  public AdminService(UserMapper userMapper, CategoryMapper categoryMapper, DishMapper dishMapper, NoticeMapper noticeMapper, MenuPublicationMapper menuPublicationMapper, SurveyQuestionMapper surveyQuestionMapper, OrderService orderService, IdService idService, ObjectMapper objectMapper) {
    this.userMapper = userMapper;
    this.categoryMapper = categoryMapper;
    this.dishMapper = dishMapper;
    this.noticeMapper = noticeMapper;
    this.menuPublicationMapper = menuPublicationMapper;
    this.surveyQuestionMapper = surveyQuestionMapper;
    this.orderService = orderService;
    this.idService = idService;
    this.objectMapper = objectMapper;
  }

  public PageResult<User> users(String status, String q, int page, int pageSize) {
    int[] p = paging(page, pageSize);
    return new PageResult<>(userMapper.list(status, q, p[1], p[0]), page, p[1], userMapper.count(status, q));
  }

  public User createUser(AdminUserRequest request) {
    if (request.phone() == null || !request.phone().matches("^1\\d{10}$")) {
      throw BusinessException.badRequest("手机号格式不正确");
    }
    User user = new User();
    user.setId(idService.create("user"));
    user.setPhone(request.phone());
    user.setName(defaultValue(request.name(), "内部员工"));
    user.setDepartment(defaultValue(request.department(), "员工食堂"));
    user.setRole(defaultValue(request.role(), "employee"));
    user.setStatus(defaultValue(request.status(), "active"));
    userMapper.insert(user);
    return user;
  }

  public User updateUser(String id, AdminUserRequest request) {
    User existing = userMapper.findById(id);
    if (existing == null) throw BusinessException.notFound("用户不存在");
    existing.setPhone(defaultValue(request.phone(), existing.getPhone()));
    existing.setName(defaultValue(request.name(), existing.getName()));
    existing.setDepartment(defaultValue(request.department(), existing.getDepartment()));
    existing.setRole(defaultValue(request.role(), existing.getRole()));
    existing.setStatus(defaultValue(request.status(), existing.getStatus()));
    userMapper.update(existing);
    return userMapper.findById(id);
  }

  public void deleteUser(String id) {
    if (userMapper.delete(id) <= 0) throw BusinessException.notFound("用户不存在");
  }

  public PageResult<Category> categories(String q, int page, int pageSize) {
    int[] p = paging(page, pageSize);
    return new PageResult<>(categoryMapper.list(q, p[1], p[0]), page, p[1], categoryMapper.count(q));
  }

  public Category createCategory(AdminCategoryRequest request) {
    Category category = new Category();
    fillCategory(category, request);
    categoryMapper.insert(category);
    return category;
  }

  public Category updateCategory(Long id, AdminCategoryRequest request) {
    Category category = categoryMapper.findById(id);
    if (category == null) throw BusinessException.notFound("菜品类别不存在");
    fillCategory(category, request);
    categoryMapper.update(category);
    return categoryMapper.findById(id);
  }

  public void deleteCategory(Long id) {
    if (categoryMapper.delete(id) <= 0) throw BusinessException.notFound("菜品类别不存在");
  }

  public PageResult<Dish> dishes(String status, String category, String mealType, String q, int page, int pageSize) {
    List<Dish> list = dishMapper.list(status, category, mealType, q);
    int from = Math.min((Math.max(page, 1) - 1) * Math.max(pageSize, 1), list.size());
    int to = Math.min(from + Math.max(pageSize, 1), list.size());
    return new PageResult<>(list.subList(from, to), page, pageSize, list.size());
  }

  public Dish createDish(AdminDishRequest request) {
    if (request.name() == null || request.name().isBlank()) throw BusinessException.badRequest("菜品名称不能为空");
    Dish dish = new Dish();
    dish.setId(idService.create("dish"));
    fillDish(dish, request);
    dishMapper.insert(dish);
    return dish;
  }

  public Dish updateDish(String id, AdminDishRequest request) {
    Dish dish = dishMapper.findById(id);
    if (dish == null) throw BusinessException.notFound("菜品不存在");
    fillDish(dish, request);
    dishMapper.update(dish);
    return dishMapper.findById(id);
  }

  public void deleteDish(String id) {
    if (dishMapper.delete(id) <= 0) throw BusinessException.notFound("菜品不存在");
  }

  public PageResult<Notice> notices(String status, String q, int page, int pageSize) {
    int[] p = paging(page, pageSize);
    return new PageResult<>(noticeMapper.list(status, q, p[1], p[0]), page, p[1], noticeMapper.count(status, q));
  }

  public Notice createNotice(AdminNoticeRequest request) {
    if (request.title() == null || request.title().isBlank()) throw BusinessException.badRequest("公告标题不能为空");
    Notice notice = new Notice();
    notice.setId(idService.create("notice"));
    fillNotice(notice, request);
    noticeMapper.insert(notice);
    return notice;
  }

  public Notice updateNotice(String id, AdminNoticeRequest request) {
    Notice notice = noticeMapper.findById(id);
    if (notice == null) throw BusinessException.notFound("公告不存在");
    fillNotice(notice, request);
    noticeMapper.update(notice);
    return noticeMapper.findById(id);
  }

  public void deleteNotice(String id) {
    if (noticeMapper.delete(id) <= 0) throw BusinessException.notFound("公告不存在");
  }

  public PageResult<Order> orders(String userId, String status, String mealType, LocalDate pickupDate, int page, int pageSize) {
    int[] p = paging(page, pageSize);
    return new PageResult<>(orderService.list(userId, status, mealType, pickupDate, p[1], p[0]), page, p[1], orderService.count(userId, status, mealType, pickupDate));
  }

  public PageResult<MenuPublication> menuPublications(LocalDate menuDate, String mealType, String status, int page, int pageSize) {
    int[] p = paging(page, pageSize);
    return new PageResult<>(menuPublicationMapper.list(menuDate, mealType, status, p[1], p[0]), page, p[1], menuPublicationMapper.count(menuDate, mealType, status));
  }

  public Map<String, Object> menuWeek(LocalDate weekStart) {
    LocalDate start = weekStart == null ? LocalDate.now().with(java.time.DayOfWeek.MONDAY) : weekStart;
    LocalDate end = start.plusDays(6);
    Map<LocalDate, Map<String, MenuPublication>> byDate = new LinkedHashMap<>();
    for (int i = 0; i < 7; i++) {
      byDate.put(start.plusDays(i), new LinkedHashMap<>());
    }
    for (MenuPublication publication : menuPublicationMapper.listRange(start, end)) {
      byDate.computeIfAbsent(publication.getMenuDate(), key -> new LinkedHashMap<>()).put(publication.getMealType(), publication);
    }
    List<MenuPublication> publications = byDate.values().stream().flatMap(day -> day.values().stream()).toList();
    boolean hasLegacyNames = publications.stream().anyMatch(publication -> splitCsv(publication.getDishIds()).isEmpty() && !splitCsv(publication.getDishNames()).isEmpty());
    Set<String> ids = publications.stream()
        .flatMap(publication -> splitCsv(publication.getDishIds()).stream())
        .collect(Collectors.toCollection(LinkedHashSet::new));
    Map<String, Dish> dishes = ids.isEmpty() ? Map.of() : dishMapper.findByIds(new ArrayList<>(ids)).stream().collect(Collectors.toMap(Dish::getId, Function.identity()));
    Map<String, Dish> dishesByName = hasLegacyNames
        ? dishMapper.list("on_sale", null, null, null).stream().collect(Collectors.toMap(Dish::getName, Function.identity(), (left, right) -> left))
        : Map.of();
    List<Map<String, Object>> days = new ArrayList<>();
    for (Map.Entry<LocalDate, Map<String, MenuPublication>> entry : byDate.entrySet()) {
      Map<String, Object> day = new LinkedHashMap<>();
      day.put("menuDate", entry.getKey());
      day.put("breakfast", publicationItems(entry.getValue().get("breakfast"), dishes, dishesByName));
      day.put("lunch", publicationItems(entry.getValue().get("lunch"), dishes, dishesByName));
      days.add(day);
    }
    return Map.of("weekStart", start, "weekEnd", end, "days", days);
  }

  public Map<String, Object> saveMenuWeek(AdminMenuWeekRequest request) {
    if (request.weekStart() == null) throw BusinessException.badRequest("请选择周起始日期");
    if (request.days() == null || request.days().isEmpty()) throw BusinessException.badRequest("请配置周食谱");
    String status = defaultValue(request.status(), "published");
    String publisher = defaultValue(request.publisher(), "admin");
    for (AdminMenuWeekDayRequest day : request.days()) {
      upsertMenu(day.menuDate(), "breakfast", day.breakfast(), status, publisher);
      upsertMenu(day.menuDate(), "lunch", day.lunch(), status, publisher);
    }
    return menuWeek(request.weekStart());
  }

  public MenuPublication createMenuPublication(AdminMenuPublicationRequest request) {
    MenuPublication publication = new MenuPublication();
    publication.setId(idService.create("menu"));
    fillMenuPublication(publication, request);
    menuPublicationMapper.insert(publication);
    return publication;
  }

  public MenuPublication updateMenuPublication(String id, AdminMenuPublicationRequest request) {
    MenuPublication publication = menuPublicationMapper.findById(id);
    if (publication == null) throw BusinessException.notFound("菜谱发布记录不存在");
    fillMenuPublication(publication, request);
    menuPublicationMapper.update(publication);
    return menuPublicationMapper.findById(id);
  }

  public void deleteMenuPublication(String id) {
    if (menuPublicationMapper.delete(id) <= 0) throw BusinessException.notFound("菜谱发布记录不存在");
  }

  public PageResult<SurveyQuestion> surveyQuestions(String status, int page, int pageSize) {
    int[] p = paging(page, pageSize);
    return new PageResult<>(surveyQuestionMapper.list(status, p[1], p[0]), page, p[1], surveyQuestionMapper.count(status));
  }

  public SurveyQuestion createSurveyQuestion(AdminSurveyQuestionRequest request) {
    SurveyQuestion question = new SurveyQuestion();
    question.setId(idService.create("question"));
    fillSurveyQuestion(question, request);
    surveyQuestionMapper.insert(question);
    return question;
  }

  public SurveyQuestion updateSurveyQuestion(String id, AdminSurveyQuestionRequest request) {
    SurveyQuestion question = surveyQuestionMapper.findById(id);
    if (question == null) throw BusinessException.notFound("问卷题目不存在");
    fillSurveyQuestion(question, request);
    surveyQuestionMapper.update(question);
    return surveyQuestionMapper.findById(id);
  }

  public void deleteSurveyQuestion(String id) {
    if (surveyQuestionMapper.delete(id) <= 0) throw BusinessException.notFound("问卷题目不存在");
  }

  private void fillDish(Dish dish, AdminDishRequest request) {
    dish.setCategory(defaultValue(request.category(), dish.getCategory() == null ? "精选套餐" : dish.getCategory()));
    dish.setName(defaultValue(request.name(), dish.getName()));
    dish.setDescription(defaultValue(request.description(), dish.getDescription() == null ? "" : dish.getDescription()));
    dish.setImage(defaultValue(request.image(), dish.getImage() == null ? "/assets/order/dish-package.png" : dish.getImage()));
    dish.setPrice(request.price() == null ? (dish.getPrice() == null ? java.math.BigDecimal.ZERO : dish.getPrice()) : request.price());
    dish.setMealTypes(request.mealTypes() == null || request.mealTypes().isEmpty() ? defaultValue(dish.getMealTypes(), "breakfast,lunch") : String.join(",", request.mealTypes()));
    dish.setStatus(defaultValue(request.status(), dish.getStatus() == null ? "on_sale" : dish.getStatus()));
  }

  private void fillCategory(Category category, AdminCategoryRequest request) {
    if (request.name() == null || request.name().isBlank()) throw BusinessException.badRequest("类别名称不能为空");
    category.setName(request.name().trim());
    category.setCreator(defaultValue(request.creator(), category.getCreator() == null ? "admin" : category.getCreator()));
    category.setDisplayInDaily(request.displayInDaily() == null ? (category.getDisplayInDaily() == null || category.getDisplayInDaily()) : request.displayInDaily());
    category.setSortOrder(request.sortOrder() == null ? (category.getSortOrder() == null ? 0 : category.getSortOrder()) : request.sortOrder());
  }

  private void fillNotice(Notice notice, AdminNoticeRequest request) {
    notice.setTitle(defaultValue(request.title(), notice.getTitle()));
    notice.setType(defaultValue(request.type(), notice.getType() == null ? "公告" : notice.getType()));
    notice.setContent(defaultValue(request.content(), notice.getContent() == null ? "" : notice.getContent()));
    notice.setImage(defaultValue(request.image(), notice.getImage() == null ? "" : notice.getImage()));
    notice.setPublisher(defaultValue(request.publisher(), notice.getPublisher() == null ? "admin" : notice.getPublisher()));
    notice.setPublishedAt(request.publishedAt() == null ? (notice.getPublishedAt() == null ? LocalDate.now() : notice.getPublishedAt()) : request.publishedAt());
    notice.setStatus(defaultValue(request.status(), notice.getStatus() == null ? "published" : notice.getStatus()));
  }

  private void fillMenuPublication(MenuPublication publication, AdminMenuPublicationRequest request) {
    if (request.menuDate() == null && publication.getMenuDate() == null) throw BusinessException.badRequest("请选择菜谱日期");
    String mealType = defaultValue(request.mealType(), publication.getMealType() == null ? "breakfast" : publication.getMealType());
    if (!List.of("breakfast", "lunch").contains(mealType)) throw BusinessException.badRequest("餐别不合法");
    List<String> dishIds = request.dishIds() == null ? splitCsv(publication.getDishIds()) : request.dishIds();
    dishIds = dishIds.stream().map(String::trim).filter(id -> !id.isBlank()).distinct().toList();
    if (dishIds.isEmpty()) throw BusinessException.badRequest("请至少选择一个菜品");
    List<Dish> dishes = dishMapper.findByIds(dishIds);
    Map<String, Dish> byId = dishes.stream().collect(Collectors.toMap(Dish::getId, Function.identity()));
    List<String> dishNames = dishIds.stream().map(id -> byId.containsKey(id) ? byId.get(id).getName() : id).toList();
    publication.setMenuDate(request.menuDate() == null ? publication.getMenuDate() : request.menuDate());
    publication.setMealType(mealType);
    publication.setDishIds(String.join(",", dishIds));
    publication.setDishNames(String.join(",", dishNames));
    publication.setStockJson(toJson(request.stocks() == null ? Map.of() : request.stocks()));
    publication.setStatus(defaultValue(request.status(), publication.getStatus() == null ? "published" : publication.getStatus()));
    publication.setPublisher(defaultValue(request.publisher(), publication.getPublisher() == null ? "admin" : publication.getPublisher()));
  }

  private void upsertMenu(LocalDate menuDate, String mealType, List<AdminMenuWeekItemRequest> items, String status, String publisher) {
    if (menuDate == null) return;
    List<AdminMenuWeekItemRequest> safeItems = items == null ? List.of() : items.stream()
        .filter(item -> item != null && item.dishId() != null && !item.dishId().isBlank())
        .toList();
    if (safeItems.isEmpty()) {
      MenuPublication existing = menuPublicationMapper.findByDateMeal(menuDate, mealType);
      if (existing != null) menuPublicationMapper.delete(existing.getId());
      return;
    }
    List<String> dishIds = safeItems.stream().map(AdminMenuWeekItemRequest::dishId).distinct().toList();
    Map<String, Integer> stocks = new LinkedHashMap<>();
    for (AdminMenuWeekItemRequest item : safeItems) {
      stocks.put(item.dishId(), item.stock() == null ? 0 : Math.max(item.stock(), 0));
    }
    MenuPublication publication = menuPublicationMapper.findByDateMeal(menuDate, mealType);
    if (publication == null) {
      publication = new MenuPublication();
      publication.setId(idService.create("menu"));
    }
    fillMenuPublication(publication, new AdminMenuPublicationRequest(menuDate, mealType, dishIds, null, stocks, status, publisher));
    if (menuPublicationMapper.findById(publication.getId()) == null) menuPublicationMapper.insert(publication);
    else menuPublicationMapper.update(publication);
  }

  private List<Map<String, Object>> publicationItems(MenuPublication publication, Map<String, Dish> dishes, Map<String, Dish> dishesByName) {
    if (publication == null) return List.of();
    Map<String, Integer> stocks = readStock(publication.getStockJson());
    List<Map<String, Object>> items = new ArrayList<>();
    for (String id : splitCsv(publication.getDishIds())) {
      Dish dish = dishes.get(id);
      if (dish == null) continue;
      Map<String, Object> item = new LinkedHashMap<>();
      item.put("dishId", id);
      item.put("stock", stocks.getOrDefault(id, 0));
      item.put("dish", dish);
      items.add(item);
    }
    if (!items.isEmpty()) return items;
    for (String name : splitCsv(publication.getDishNames())) {
      Dish dish = dishesByName.get(name);
      if (dish == null) continue;
      Map<String, Object> item = new LinkedHashMap<>();
      item.put("dishId", dish.getId());
      item.put("stock", stocks.getOrDefault(dish.getId(), 0));
      item.put("dish", dish);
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

  private void fillSurveyQuestion(SurveyQuestion question, AdminSurveyQuestionRequest request) {
    if (request.title() == null || request.title().isBlank()) throw BusinessException.badRequest("题目标题不能为空");
    String type = defaultValue(request.type(), question.getType() == null ? "radio" : question.getType());
    if (!List.of("radio", "checkbox", "textarea").contains(type)) throw BusinessException.badRequest("题型不合法");
    List<String> options = "textarea".equals(type) ? List.of() : (request.options() == null ? readOptions(question.getOptionsJson()) : request.options());
    options = options.stream().map(String::trim).filter(option -> !option.isBlank()).toList();
    if (!"textarea".equals(type) && options.isEmpty()) throw BusinessException.badRequest("选项不能为空");
    question.setTitle(request.title().trim());
    question.setType(type);
    question.setOptionsJson(toJson(options));
    question.setRequiredFlag(request.requiredFlag() == null ? (question.getRequiredFlag() == null || question.getRequiredFlag()) : request.requiredFlag());
    question.setSortOrder(request.sortOrder() == null ? (question.getSortOrder() == null ? 0 : question.getSortOrder()) : request.sortOrder());
    question.setStatus(defaultValue(request.status(), question.getStatus() == null ? "enabled" : question.getStatus()));
  }

  private List<String> splitCsv(String value) {
    if (value == null || value.isBlank()) return new ArrayList<>();
    return List.of(value.split(","));
  }

  private List<String> readOptions(String value) {
    if (value == null || value.isBlank()) return new ArrayList<>();
    try {
      return objectMapper.readValue(value, objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
    } catch (JsonProcessingException error) {
      return new ArrayList<>();
    }
  }

  private String toJson(Object value) {
    try {
      return objectMapper.writeValueAsString(value);
    } catch (JsonProcessingException error) {
      throw BusinessException.badRequest("JSON 数据格式不正确");
    }
  }

  private String defaultValue(String value, String fallback) {
    return value == null || value.isBlank() ? fallback : value;
  }

  private int[] paging(int page, int pageSize) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 200);
    return new int[] {(safePage - 1) * safeSize, safeSize};
  }
}

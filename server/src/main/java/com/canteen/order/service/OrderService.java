package com.canteen.order.service;

import com.canteen.order.config.BusinessException;
import com.canteen.order.dto.Requests.CreateOrderRequest;
import com.canteen.order.dto.Requests.OrderItemRequest;
import com.canteen.order.entity.*;
import com.canteen.order.mapper.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
  private final UserMapper userMapper;
  private final DishMapper dishMapper;
  private final MenuPublicationMapper menuPublicationMapper;
  private final OrderMapper orderMapper;
  private final OrderItemMapper orderItemMapper;
  private final ConsumptionMapper consumptionMapper;
  private final MessageMapper messageMapper;
  private final LogMapper logMapper;
  private final IdService idService;
  private final ObjectMapper objectMapper;

  public OrderService(
      UserMapper userMapper,
      DishMapper dishMapper,
      MenuPublicationMapper menuPublicationMapper,
      OrderMapper orderMapper,
      OrderItemMapper orderItemMapper,
      ConsumptionMapper consumptionMapper,
      MessageMapper messageMapper,
      LogMapper logMapper,
      IdService idService,
      ObjectMapper objectMapper
  ) {
    this.userMapper = userMapper;
    this.dishMapper = dishMapper;
    this.menuPublicationMapper = menuPublicationMapper;
    this.orderMapper = orderMapper;
    this.orderItemMapper = orderItemMapper;
    this.consumptionMapper = consumptionMapper;
    this.messageMapper = messageMapper;
    this.logMapper = logMapper;
    this.idService = idService;
    this.objectMapper = objectMapper;
  }

  @Transactional
  public Order create(CreateOrderRequest request) {
    if (request.items() == null || request.items().isEmpty()) {
      throw BusinessException.badRequest("订单菜品不能为空");
    }
    String userId = request.userId() == null || request.userId().isBlank() ? "user-1" : request.userId();
    User user = userMapper.findById(userId);
    if (user == null || !"active".equals(user.getStatus())) {
      throw BusinessException.forbidden("用户无权提交订单");
    }
    String mealType = "lunch".equals(request.mealType()) ? "lunch" : "breakfast";
    LocalDate pickupDate = request.pickupDate() == null ? LocalDate.now() : request.pickupDate();
    Map<String, Integer> requestedQuantities = aggregateQuantities(request.items());
    MenuPublication publication = menuPublicationMapper.findPublishedForUpdate(pickupDate, mealType);
    if (publication == null) {
      throw BusinessException.badRequest("当前日期餐别尚未发布菜谱");
    }
    Map<String, Integer> stockMap = readStock(publication.getStockJson());
    validateStock(pickupDate, mealType, requestedQuantities, stockMap);

    LocalDateTime now = LocalDateTime.now();
    Order order = new Order();
    order.setId(idService.create("order"));
    order.setUserId(userId);
    order.setMealType(mealType);
    order.setPickupDate(pickupDate);
    order.setPickupLocation(request.pickupLocation() == null || request.pickupLocation().isBlank() ? "员工食堂取餐柜" : request.pickupLocation());
    order.setPickupCode(createPickupCode(mealType));
    order.setStatus("pending_pickup");
    order.setCreatedAt(now);

    BigDecimal total = BigDecimal.ZERO;
    for (Map.Entry<String, Integer> entry : requestedQuantities.entrySet()) {
      Dish dish = dishMapper.findById(entry.getKey());
      if (dish == null || !"on_sale".equals(dish.getStatus())) {
        throw BusinessException.badRequest("菜品不存在或已下架：" + entry.getKey());
      }
      int quantity = entry.getValue();
      BigDecimal subtotal = dish.getPrice().multiply(BigDecimal.valueOf(quantity));
      OrderItem item = new OrderItem();
      item.setOrderId(order.getId());
      item.setDishId(dish.getId());
      item.setName(dish.getName());
      item.setCategory(dish.getCategory());
      item.setImage(dish.getImage());
      item.setPrice(dish.getPrice());
      item.setQuantity(quantity);
      item.setSubtotal(subtotal);
      order.getItems().add(item);
      total = total.add(subtotal);
    }
    order.setTotalAmount(total);
    orderMapper.insert(order);
    for (OrderItem item : order.getItems()) {
      orderItemMapper.insert(item);
    }

    Consumption consumption = new Consumption();
    consumption.setId(idService.create("consumption"));
    consumption.setUserId(order.getUserId());
    consumption.setOrderId(order.getId());
    consumption.setTitle(mealText(order.getMealType()) + "订单");
    consumption.setAmount(order.getTotalAmount());
    consumption.setType("order");
    consumption.setStatus("success");
    consumption.setOccurredAt(now);
    consumptionMapper.insert(consumption);

    Message message = new Message();
    message.setId(idService.create("message"));
    message.setUserId(order.getUserId());
    message.setTitle("订餐成功");
    message.setContent("您的" + mealText(order.getMealType()) + "订单已生成，请按时取餐。");
    message.setRead(false);
    message.setCreatedAt(now);
    messageMapper.insert(message);

    logMapper.insertOperation(idService.create("log"), "order_create", order.getId(), "{\"totalAmount\":" + total + "}");
    fillItems(order);
    return withItemCount(order);
  }

  public List<Order> list(String userId, String status, LocalDate pickupDate, int limit, int offset) {
    return list(userId, status, null, pickupDate, limit, offset);
  }

  public List<Order> list(String userId, String status, String mealType, LocalDate pickupDate, int limit, int offset) {
    List<Order> orders = orderMapper.list(userId, status, mealType, pickupDate, limit, offset);
    orders.forEach(this::fillItems);
    orders.forEach(this::withItemCount);
    return orders;
  }

  public long count(String userId, String status, LocalDate pickupDate) {
    return count(userId, status, null, pickupDate);
  }

  public long count(String userId, String status, String mealType, LocalDate pickupDate) {
    return orderMapper.count(userId, status, mealType, pickupDate);
  }

  public Order detail(String id) {
    Order order = orderMapper.findById(id);
    if (order == null) {
      throw BusinessException.notFound("订单不存在");
    }
    fillItems(order);
    return withItemCount(order);
  }

  @Transactional
  public Order cancel(String id) {
    Order current = detail(id);
    if (!"pending_pickup".equals(current.getStatus())) {
      throw BusinessException.badRequest("当前订单状态不可取消");
    }
    orderMapper.cancel(id);
    consumptionMapper.markCancelledByOrderId(id);
    Message message = new Message();
    message.setId(idService.create("message"));
    message.setUserId(current.getUserId());
    message.setTitle("订单已取消");
    message.setContent("订单 " + current.getPickupCode() + " 已取消。");
    message.setRead(false);
    message.setCreatedAt(LocalDateTime.now());
    messageMapper.insert(message);
    logMapper.insertOperation(idService.create("log"), "order_cancel", id, "{}");
    return detail(id);
  }

  @Transactional
  public Order updateStatus(String id, String status) {
    if (!List.of("pending_pickup", "picked_up", "completed", "cancelled").contains(status)) {
      throw BusinessException.badRequest("订单状态不合法");
    }
    if (orderMapper.updateStatus(id, status) <= 0) {
      throw BusinessException.notFound("订单不存在");
    }
    logMapper.insertOperation(idService.create("log"), "order_status_update", id, "{\"status\":\"" + status + "\"}");
    return detail(id);
  }

  private String createPickupCode(String mealType) {
    long count = orderMapper.countByMealType(mealType) + 1;
    return mealText(mealType) + "-026-" + String.format("%03d", 125 + count);
  }

  private String mealText(String mealType) {
    return "lunch".equals(mealType) ? "午餐" : "早餐";
  }

  private Map<String, Integer> aggregateQuantities(List<OrderItemRequest> items) {
    Map<String, Integer> quantities = new LinkedHashMap<>();
    for (OrderItemRequest item : items) {
      if (item.dishId() == null || item.dishId().isBlank()) {
        throw BusinessException.badRequest("订单菜品不能为空");
      }
      int quantity = item.quantity() == null || item.quantity() <= 0 ? 1 : item.quantity();
      quantities.merge(item.dishId(), quantity, Integer::sum);
    }
    return quantities;
  }

  private void validateStock(LocalDate pickupDate, String mealType, Map<String, Integer> requestedQuantities, Map<String, Integer> stockMap) {
    for (Map.Entry<String, Integer> entry : requestedQuantities.entrySet()) {
      String dishId = entry.getKey();
      int totalStock = stockMap.getOrDefault(dishId, 0);
      if (totalStock <= 0) {
        throw BusinessException.badRequest("该菜品暂无可预订库存");
      }
      int reserved = orderItemMapper.sumReservedQuantity(pickupDate, mealType, dishId);
      int remaining = totalStock - reserved;
      if (entry.getValue() > remaining) {
        Dish dish = dishMapper.findById(dishId);
        String dishName = dish == null ? "该菜品" : dish.getName();
        throw BusinessException.badRequest(dishName + "库存不足，剩余" + Math.max(remaining, 0) + "份");
      }
    }
  }

  private Map<String, Integer> readStock(String stockJson) {
    if (stockJson == null || stockJson.isBlank()) {
      return Map.of();
    }
    try {
      return objectMapper.readValue(stockJson, new TypeReference<Map<String, Integer>>() {});
    } catch (Exception error) {
      throw BusinessException.badRequest("菜谱库存数据异常");
    }
  }

  private void fillItems(Order order) {
    order.setItems(orderItemMapper.listByOrderId(order.getId()));
  }

  private Order withItemCount(Order order) {
    int count = order.getItems().stream().mapToInt(item -> item.getQuantity() == null ? 0 : item.getQuantity()).sum();
    order.setItemCount(count);
    return order;
  }
}

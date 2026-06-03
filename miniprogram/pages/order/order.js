const { categories, dishes, weekDays } = require("../../utils/mock");
const { request, toAssetUrl } = require("../../utils/request");

function formatDate(date) {
  const yyyy = date.getFullYear();
  const mm = String(date.getMonth() + 1).padStart(2, "0");
  const dd = String(date.getDate()).padStart(2, "0");
  return `${yyyy}-${mm}-${dd}`;
}

function buildWeekDays(date = new Date()) {
  const labels = ["周一", "周二", "周三", "周四", "周五", "周六", "周日"];
  const target = new Date(date);
  const day = target.getDay() || 7;
  target.setDate(target.getDate() - day + 1);
  return labels.map((week, index) => {
    const itemDate = new Date(target);
    itemDate.setDate(itemDate.getDate() + index);
    return {
      week,
      day: String(itemDate.getDate()).padStart(2, "0"),
      date: formatDate(itemDate),
      active: index === day - 1
    };
  });
}

function normalizeDish(dish, index) {
  const stock = dish.stock === undefined || dish.stock === null ? null : Number(dish.stock || 0);
  return {
    ...dish,
    id: dish.id || dish.dishId,
    price: Number(dish.price || 0),
    stock,
    hasStockLimit: stock !== null,
    soldOut: stock !== null && stock <= 0,
    stockText: stock === null ? "" : stock > 0 ? `剩余${stock}份` : "已售罄",
    image: toAssetUrl(dish.image) || dishes[index % dishes.length].image
  };
}

Page({
  data: {
    categories,
    dishes,
    visibleDishes: dishes.filter((item) => item.category === "精选套餐"),
    weekDays,
    selectedDate: "2026-01-21",
    activeCategory: "精选套餐",
    mealType: "breakfast",
    timeTip: "早餐可预订的时间为 ",
    timeRange: "6:00~8:00",
    cart: {},
    cartCount: 0,
    cartTotal: "0.00",
    loading: false,
    submitting: false,
    selectedDish: null,
    showDishDetail: false
  },

  onLoad() {
    const currentWeekDays = buildWeekDays();
    const active = currentWeekDays.find((item) => item.active) || currentWeekDays[0];
    this.setData({ weekDays: currentWeekDays, selectedDate: active.date });
    this.loadDishes();
  },

  onShow() {
    if (typeof this.getTabBar === "function" && this.getTabBar()) {
      this.getTabBar().setData({ selected: 1 });
    }
    const preferredMealType = wx.getStorageSync("preferredMealType");
    if (preferredMealType === "breakfast" || preferredMealType === "lunch") {
      wx.removeStorageSync("preferredMealType");
      if (preferredMealType !== this.data.mealType) {
        this.setData({
          mealType: preferredMealType,
          timeTip: preferredMealType === "breakfast" ? "早餐可预订的时间为 " : "午餐可预订的时间为 ",
          timeRange: preferredMealType === "breakfast" ? "6:00~8:00" : "10:30~12:30",
          cart: {},
          cartCount: 0,
          cartTotal: "0.00"
        }, () => this.loadDishes());
        return;
      }
    }
    const inventoryChanged = wx.getStorageSync("orderInventoryChanged");
    if (!inventoryChanged) return;
    const shouldRefresh = inventoryChanged.pickupDate === this.data.selectedDate
      && inventoryChanged.mealType === this.data.mealType;
    if (!shouldRefresh) return;
    wx.removeStorageSync("orderInventoryChanged");
    const updates = inventoryChanged.clearCart ? {
      cart: {},
      cartCount: 0,
      cartTotal: "0.00"
    } : {};
    this.setData(updates, () => {
      this.loadDishes();
    });
  },

  onPullDownRefresh() {
    this.loadDishes().finally(() => wx.stopPullDownRefresh());
  },

  async loadDishes() {
    this.setData({ loading: true });
    try {
      const result = await request(`/menu?date=${this.data.selectedDate}`);
      const menuItems = this.data.mealType === "breakfast" ? result.breakfastItems : result.lunchItems;
      let loadedDishes = (menuItems || []).map(normalizeDish);
      let loadedCategories = Array.from(new Set(loadedDishes.map((dish) => dish.category).filter(Boolean)));
      if (!loadedDishes.length) {
        const fallback = await request(`/dishes?mealType=${this.data.mealType}`);
        loadedDishes = (fallback.dishes || []).map(normalizeDish);
        loadedCategories = Array.from(new Set(loadedDishes.map((dish) => dish.category).filter(Boolean)));
      }
      const activeCategory = loadedCategories.includes(this.data.activeCategory)
        ? this.data.activeCategory
        : (loadedCategories[0] || "");
      this.setData({
        categories: loadedCategories,
        activeCategory,
        dishes: loadedDishes
      }, () => {
        this.refreshVisibleDishes();
      });
      return loadedDishes;
    } catch (error) {
      wx.showToast({ title: "菜品加载失败，显示本地数据", icon: "none" });
      this.refreshVisibleDishes();
      return this.data.dishes;
    } finally {
      this.setData({ loading: false });
    }
  },

  goBack() {
    wx.switchTab({ url: "/pages/home/home" });
  },

  selectCategory(event) {
    this.setData({ activeCategory: event.currentTarget.dataset.category }, () => {
      this.refreshVisibleDishes();
    });
  },

  selectMeal(event) {
    const mealType = event.currentTarget.dataset.meal;
    this.setData({
      mealType,
      timeTip: mealType === "breakfast" ? "早餐可预订的时间为 " : "午餐可预订的时间为 ",
      timeRange: mealType === "breakfast" ? "6:00~8:00" : "10:30~12:30",
      cart: {},
      cartCount: 0,
      cartTotal: "0.00"
    }, () => this.loadDishes());
  },

  selectDay(event) {
    const date = event.currentTarget.dataset.date;
    this.setData({
      weekDays: this.data.weekDays.map((item) => ({
        ...item,
        active: item.date === date
      })),
      selectedDate: date,
      cart: {},
      cartCount: 0,
      cartTotal: "0.00"
    }, () => this.loadDishes());
  },

  refreshVisibleDishes() {
    const visibleDishes = this.data.dishes.filter((item) => item.category === this.data.activeCategory);
    this.setData({ visibleDishes });
  },

  addDish(event) {
    const id = event.currentTarget.dataset.id;
    const dish = this.data.dishes.find((item) => item.id === id);
    if (!dish) return;

    const cart = { ...this.data.cart };
    if (dish.hasStockLimit && dish.stock <= 0) {
      wx.showToast({ title: "该菜品已售罄", icon: "none" });
      return;
    }
    if (dish.hasStockLimit && (cart[id] || 0) >= dish.stock) {
      wx.showToast({ title: `库存仅剩${dish.stock}份`, icon: "none" });
      return;
    }
    cart[id] = (cart[id] || 0) + 1;
    const entries = Object.keys(cart).map((key) => {
      const current = this.data.dishes.find((item) => item.id === key);
      return { dish: current, quantity: cart[key] };
    });
    const count = entries.reduce((sum, item) => sum + item.quantity, 0);
    const total = entries.reduce((sum, item) => sum + item.dish.price * item.quantity, 0);

    this.setData({
      cart,
      cartCount: count,
      cartTotal: total.toFixed(2)
    });
  },

  minusDish(event) {
    const id = event.currentTarget.dataset.id;
    const cart = { ...this.data.cart };
    if (!cart[id]) return;
    cart[id] -= 1;
    if (cart[id] <= 0) {
      delete cart[id];
    }
    this.updateCart(cart);
  },

  updateCart(cart) {
    const entries = Object.keys(cart).map((key) => {
      const current = this.data.dishes.find((item) => item.id === key);
      return { dish: current, quantity: cart[key] };
    }).filter((item) => item.dish);
    const count = entries.reduce((sum, item) => sum + item.quantity, 0);
    const total = entries.reduce((sum, item) => sum + item.dish.price * item.quantity, 0);
    this.setData({
      cart,
      cartCount: count,
      cartTotal: total.toFixed(2)
    });
  },

  openDishDetail(event) {
    const id = event.currentTarget.dataset.id;
    const selectedDish = this.data.dishes.find((item) => item.id === id);
    if (!selectedDish) return;
    this.setData({ selectedDish, showDishDetail: true });
  },

  closeDishDetail() {
    this.setData({ selectedDish: null, showDishDetail: false });
  },

  noop() {},

  async checkout() {
    if (!this.data.cartCount) {
      wx.showToast({ title: "请先选择菜品", icon: "none" });
      return;
    }
    const latestDishes = await this.loadDishes();
    const stockError = this.validateCartStock(latestDishes || this.data.dishes);
    if (stockError) {
      wx.showToast({ title: stockError, icon: "none" });
      return;
    }
    const user = wx.getStorageSync("user") || { id: "user-1" };
    const items = Object.keys(this.data.cart).map((id) => {
      const dish = this.data.dishes.find((item) => item.id === id);
      return {
        dishId: id,
        name: dish.name,
        category: dish.category,
        image: dish.image,
        price: dish.price,
        quantity: this.data.cart[id]
      };
    });

    wx.setStorageSync("pendingOrder", {
      userId: user.id,
      mealType: this.data.mealType,
      pickupDate: this.data.selectedDate,
      items,
      totalAmount: Number(this.data.cartTotal)
    });
    wx.navigateTo({ url: "/pages/order-confirm/order-confirm" });
  },

  validateCartStock(latestDishes) {
    const dishMap = {};
    latestDishes.forEach((dish) => {
      dishMap[dish.id] = dish;
    });
    for (const id of Object.keys(this.data.cart)) {
      const dish = dishMap[id];
      const quantity = this.data.cart[id];
      if (!dish) return "菜品已不可预订，请重新选择";
      if (dish.hasStockLimit && dish.stock <= 0) return `${dish.name}已售罄`;
      if (dish.hasStockLimit && quantity > dish.stock) return `${dish.name}仅剩${dish.stock}份`;
    }
    return "";
  }
});

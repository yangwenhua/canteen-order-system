const { notices, dishes } = require("../../utils/mock");
const { request, toAssetUrl } = require("../../utils/request");

function formatDate(date = new Date()) {
  const yyyy = date.getFullYear();
  const mm = String(date.getMonth() + 1).padStart(2, "0");
  const dd = String(date.getDate()).padStart(2, "0");
  return `${yyyy}-${mm}-${dd}`;
}

function buildMealPreview(items, fallbackItems) {
  const source = (items && items.length ? items : fallbackItems).slice(0, 4);
  const first = source[0] || {};
  const title = source.map((item) => item.name || item).filter(Boolean).slice(0, 2).join("、") || "今日菜品";
  const matched = dishes.find((dish) => dish.name === first.name || dish.name === first);
  const image = toAssetUrl(first.image) || (matched ? matched.image : "/assets/order/dish-package.png");
  return {
    image,
    title,
    desc: source.length ? `共 ${source.length} 道菜品，点击进入订餐` : "今日菜谱暂未发布",
    tags: source.map((item) => item.name || item).filter(Boolean).slice(0, 3)
  };
}

const fallbackBreakfast = dishes.slice(2, 6);
const fallbackLunch = [dishes[0], dishes[1], dishes[4], dishes[6]].filter(Boolean);

Page({
  data: {
    notices,
    breakfastPreview: buildMealPreview([], fallbackBreakfast),
    lunchPreview: buildMealPreview([], fallbackLunch),
    loading: false,
    selectedMeal: ""
  },

  onLoad() {
    this.loadHomeData();
  },

  onShow() {
    if (typeof this.getTabBar === "function" && this.getTabBar()) {
      this.getTabBar().setData({ selected: 0 });
    }
  },

  onPullDownRefresh() {
    this.loadHomeData().finally(() => {
      wx.stopPullDownRefresh();
    });
  },

  async loadHomeData() {
    await Promise.all([this.loadMenuPreview(), this.loadNotices()]);
  },

  async loadMenuPreview() {
    try {
      const result = await request(`/menu?date=${formatDate()}`);
      this.setData({
        breakfastPreview: buildMealPreview(result.breakfastItems || result.breakfast, fallbackBreakfast),
        lunchPreview: buildMealPreview(result.lunchItems || result.lunch, fallbackLunch)
      });
    } catch (error) {
      this.setData({
        breakfastPreview: buildMealPreview([], fallbackBreakfast),
        lunchPreview: buildMealPreview([], fallbackLunch)
      });
    }
  },

  async loadNotices() {
    this.setData({ loading: true });
    try {
      const list = await request("/notices");
      const merged = list.length >= 3
        ? list
        : [...list, ...notices.slice(list.length).map((item) => ({
          id: item.id,
          title: item.title,
          publishedAt: "2026-01-21"
        }))];
      this.setData({
        notices: merged.slice(0, 3).map((item, index) => ({
          id: item.id,
          title: item.title,
          date: "2026年1月21日",
          image: notices[index % notices.length].image
        }))
      });
    } catch (error) {
      wx.showToast({ title: "公告加载失败，显示本地数据", icon: "none" });
    } finally {
      this.setData({ loading: false });
    }
  },

  goOrder() {
    wx.switchTab({ url: "/pages/order/order" });
  },

  goOrderWithMeal(event) {
    wx.setStorageSync("preferredMealType", event.currentTarget.dataset.meal || "");
    this.goOrder();
  },

  goPage(event) {
    const url = event.currentTarget.dataset.url;
    if (!url) return;
    if (url === "/pages/order/order" || url === "/pages/records/records" || url === "/pages/profile/profile" || url === "/pages/home/home") {
      wx.switchTab({ url });
      return;
    }
    wx.navigateTo({ url });
  },

  goMenu() {
    wx.navigateTo({ url: "/pages/menu/menu" });
  },

  goMessages() {
    wx.navigateTo({ url: "/pages/messages/messages" });
  }
});

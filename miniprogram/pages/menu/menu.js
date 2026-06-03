const { request, toAssetUrl } = require("../../utils/request");
const { dishes } = require("../../utils/mock");

const fallbackImages = [
  "/assets/order/dish-package.png",
  "/assets/order/dish-beef.png",
  "/assets/order/dish-secondary.png"
];

function withImages(names) {
  return names.map((item, index) => {
    const name = typeof item === "string" ? item : item.name;
    const presetImage = typeof item === "object" ? item.image : "";
    const matched = dishes.find((dish) => dish.name === name || dish.name.includes(name) || name.includes(dish.name));
    return {
      name,
      image: toAssetUrl(presetImage) || (matched ? matched.image : fallbackImages[index % fallbackImages.length])
    };
  });
}

function formatDisplayDate(value) {
  const date = value ? new Date(`${value}T00:00:00`) : new Date();
  const weekMap = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"];
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${month}/${day} ${weekMap[date.getDay()]}`;
}

function formatDate(date = new Date()) {
  const yyyy = date.getFullYear();
  const mm = String(date.getMonth() + 1).padStart(2, "0");
  const dd = String(date.getDate()).padStart(2, "0");
  return `${yyyy}-${mm}-${dd}`;
}

Page({
  data: {
    date: "02/11 周三",
    template: "template-green",
    breakfast: withImages(["肉丝面", "大肉包", "油条", "南瓜粥", "肠粉", "胡辣汤"]),
    lunch: withImages(["荤素搭配套餐", "牛腱子卤肉", "家常炒菜", "蔬菜汤汁"]),
    loading: false
  },

  onLoad() {
    this.loadMenu();
  },

  async loadMenu() {
    this.setData({ loading: true });
    try {
      const today = formatDate();
      const result = await request(`/menu?date=${today}`);
      this.setData({
        date: formatDisplayDate(result.date || today),
        template: result.template,
        breakfast: withImages((result.breakfastItems && result.breakfastItems.length) ? result.breakfastItems : (result.breakfast || this.data.breakfast)),
        lunch: withImages((result.lunchItems && result.lunchItems.length) ? result.lunchItems : (result.lunch || this.data.lunch))
      });
    } catch (error) {
      wx.showToast({ title: "菜谱加载失败，显示本地数据", icon: "none" });
    } finally {
      this.setData({ loading: false });
    }
  },

  goBack() {
    wx.navigateBack();
  }
});

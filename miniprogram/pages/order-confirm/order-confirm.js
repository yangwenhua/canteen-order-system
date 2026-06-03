const { request, toAssetUrl } = require("../../utils/request");
const { dishes } = require("../../utils/mock");

function getDishImage(item, index) {
  if (item.image) return toAssetUrl(item.image);
  const matched = dishes.find((dish) => dish.id === item.dishId || dish.name === item.name);
  return matched ? matched.image : dishes[index % dishes.length].image;
}

function enrichOrder(order) {
  return {
    ...order,
    items: order.items.map((item, index) => ({
      ...item,
      image: getDishImage(item, index)
    }))
  };
}

Page({
  data: {
    order: null,
    submitting: false
  },

  onLoad() {
    const order = wx.getStorageSync("pendingOrder");
    if (!order || !order.items || !order.items.length) {
      wx.showToast({ title: "暂无待确认订单", icon: "none" });
      setTimeout(() => wx.navigateBack(), 600);
      return;
    }
    this.setData({ order: enrichOrder(order) });
  },

  goBack() {
    wx.navigateBack();
  },

  async submitOrder() {
    if (!this.data.order || this.data.submitting) return;
    this.setData({ submitting: true });
    try {
      const created = await request("/orders", {
        method: "POST",
        data: this.data.order
      });
      wx.removeStorageSync("pendingOrder");
      wx.setStorageSync("orderInventoryChanged", {
        pickupDate: this.data.order.pickupDate,
        mealType: this.data.order.mealType,
        clearCart: true
      });
      wx.showToast({ title: "预订成功", icon: "success" });
      setTimeout(() => {
        wx.redirectTo({ url: `/pages/order-detail/order-detail?id=${created.id}` });
      }, 500);
    } catch (error) {
      wx.showToast({ title: error.message || "提交失败", icon: "none" });
    } finally {
      this.setData({ submitting: false });
    }
  }
});

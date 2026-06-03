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
    id: "",
    order: null,
    loading: false,
    cancelling: false
  },

  onLoad(options) {
    this.setData({ id: options.id || "" });
    this.loadOrder();
  },

  goBack() {
    wx.navigateBack();
  },

  async loadOrder() {
    if (!this.data.id) return;
    this.setData({ loading: true });
    try {
      const order = await request(`/orders/${this.data.id}`);
      this.setData({ order: enrichOrder(order) });
    } catch (error) {
      wx.showToast({ title: error.message || "订单加载失败", icon: "none" });
    } finally {
      this.setData({ loading: false });
    }
  },

  cancelOrder() {
    if (this.data.cancelling) return;
    wx.showModal({
      title: "取消预订",
      content: "确定取消当前预订吗？",
      success: async (result) => {
        if (!result.confirm) return;
        this.setData({ cancelling: true });
        try {
          const order = await request(`/orders/${this.data.id}/cancel`, { method: "POST" });
          this.setData({ order: enrichOrder(order) });
          wx.showToast({ title: "已取消", icon: "success" });
        } catch (error) {
          wx.showToast({ title: error.message || "取消失败", icon: "none" });
        } finally {
          this.setData({ cancelling: false });
        }
      }
    });
  }
});

const { request } = require("../../utils/request");

Page({
  data: {
    items: [],
    loading: false
  },

  onShow() {
    this.loadItems();
  },

  goBack() {
    wx.navigateBack();
  },

  async loadItems() {
    const user = wx.getStorageSync("user") || { id: "user-1" };
    this.setData({ loading: true });
    try {
      const items = await request(`/consumptions?userId=${user.id}`);
      this.setData({
        items: items.map((item) => ({
          title: item.title,
          amount: Number(item.amount || 0).toFixed(2),
          time: item.occurredAt ? item.occurredAt.slice(0, 16).replace("T", " ") : ""
        }))
      });
    } catch (error) {
      wx.showToast({ title: "消费记录加载失败", icon: "none" });
    } finally {
      this.setData({ loading: false });
    }
  }
});

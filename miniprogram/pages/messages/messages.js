const { request } = require("../../utils/request");

Page({
  data: {
    messages: [],
    loading: false
  },

  onShow() {
    this.loadMessages();
  },

  goBack() {
    wx.navigateBack();
  },

  async loadMessages() {
    const user = wx.getStorageSync("user") || { id: "user-1" };
    this.setData({ loading: true });
    try {
      const messages = await request(`/messages?userId=${user.id}`);
      this.setData({
        messages: messages.map((item) => ({
          ...item,
          createdAtText: item.createdAt ? item.createdAt.slice(0, 16).replace("T", " ") : ""
        }))
      });
    } catch (error) {
      wx.showToast({ title: "消息加载失败", icon: "none" });
    } finally {
      this.setData({ loading: false });
    }
  },

  async readMessage(event) {
    const id = event.currentTarget.dataset.id;
    const target = this.data.messages.find((item) => item.id === id);
    if (!target || target.read) return;
    this.setData({
      messages: this.data.messages.map((item) => item.id === id ? { ...item, read: true } : item)
    });
    try {
      await request(`/messages/${id}/read`, { method: "POST" });
    } catch (error) {
      wx.showToast({ title: "已读状态同步失败", icon: "none" });
    }
  }
});

const { request } = require("../../utils/request");

Page({
  data: {
    content: "",
    contact: "",
    submitting: false
  },

  goBack() {
    wx.navigateBack();
  },

  onContentInput(event) {
    this.setData({ content: event.detail.value });
  },

  onContactInput(event) {
    this.setData({ contact: event.detail.value });
  },

  async submit() {
    if (!this.data.content.trim()) {
      wx.showToast({ title: "请填写反馈内容", icon: "none" });
      return;
    }
    this.setData({ submitting: true });
    try {
      await request("/feedback", {
        method: "POST",
        data: {
          content: this.data.content,
          contact: this.data.contact
        }
      });
      wx.showToast({ title: "提交成功", icon: "success" });
      this.setData({ content: "", contact: "" });
      setTimeout(() => wx.navigateBack(), 600);
    } catch (error) {
      wx.showToast({ title: error.message || "提交失败", icon: "none" });
    } finally {
      this.setData({ submitting: false });
    }
  }
});

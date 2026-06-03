const { request } = require("../../utils/request");

Page({
  data: {
    taste: "",
    speed: "",
    hygiene: "",
    suggestion: "",
    options: ["满意", "一般", "不满意"],
    submitting: false
  },

  goBack() {
    wx.navigateBack();
  },

  choose(event) {
    const field = event.currentTarget.dataset.field;
    const value = event.currentTarget.dataset.value;
    this.setData({ [field]: value });
  },

  onSuggestionInput(event) {
    this.setData({ suggestion: event.detail.value });
  },

  async submit() {
    if (!this.data.taste || !this.data.speed || !this.data.hygiene) {
      wx.showToast({ title: "请完成问卷", icon: "none" });
      return;
    }
    this.setData({ submitting: true });
    try {
      await request("/surveys", {
        method: "POST",
        data: {
          answers: {
            taste: this.data.taste,
            speed: this.data.speed,
            hygiene: this.data.hygiene,
            suggestion: this.data.suggestion
          }
        }
      });
      wx.showToast({ title: "提交成功", icon: "success" });
      this.setData({ taste: "", speed: "", hygiene: "", suggestion: "" });
      setTimeout(() => wx.navigateBack(), 600);
    } catch (error) {
      wx.showToast({ title: error.message || "提交失败", icon: "none" });
    } finally {
      this.setData({ submitting: false });
    }
  }
});

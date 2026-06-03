const { request } = require("../../utils/request");

Page({
  data: {
    phone: "",
    code: "",
    sliderVerified: false,
    sliderX: 0,
    sliderMax: 0,
    agreed: true,
    codeSent: false,
    loading: false
  },

  onReady() {
    this.measureSlider();
  },

  onPhoneInput(event) {
    this.setData({ phone: event.detail.value });
  },

  onCodeInput(event) {
    this.setData({ code: event.detail.value });
  },

  requestCode() {
    if (!/^1\d{10}$/.test(this.data.phone)) {
      wx.showToast({ title: "请输入正确手机号", icon: "none" });
      return;
    }
    this.setData({ code: this.data.code || "123456", codeSent: true });
    wx.showToast({ title: "验证码已发送", icon: "none" });
  },

  measureSlider() {
    wx.createSelectorQuery()
      .in(this)
      .select(".slider-track")
      .boundingClientRect()
      .select(".slider-handle")
      .boundingClientRect()
      .exec((rects) => {
        const track = rects[0];
        const handle = rects[1];
        if (!track || !handle) return;
        this.setData({ sliderMax: Math.max(track.width - handle.width - 4, 0) });
      });
  },

  onSliderChange(event) {
    if (this.data.sliderVerified) return;
    if (event.detail.source && !["touch", "friction"].includes(event.detail.source)) return;
    const x = event.detail.x || 0;
    const passX = this.data.sliderMax * 0.78;
    if (this.data.sliderMax && x >= passX) {
      this.setData({
        sliderVerified: true,
        sliderX: this.data.sliderMax
      });
      wx.showToast({ title: "验证通过", icon: "success" });
    }
  },

  onSliderTouchEnd() {
    if (this.data.sliderVerified) return;
    this.setData({ sliderX: 0 });
  },

  verifySlider() {
    if (this.data.sliderVerified) return;
    this.setData({
      sliderVerified: true,
      sliderX: this.data.sliderMax
    });
    wx.showToast({ title: "验证通过", icon: "success" });
  },

  toggleAgreement() {
    this.setData({ agreed: !this.data.agreed });
  },

  async submitLogin() {
    const { phone, code, sliderVerified, agreed } = this.data;
    if (!/^1\d{10}$/.test(phone)) {
      wx.showToast({ title: "请输入正确手机号", icon: "none" });
      return;
    }
    if (!code) {
      wx.showToast({ title: "请输入验证码", icon: "none" });
      return;
    }
    if (!sliderVerified) {
      wx.showToast({ title: "请完成滑块验证", icon: "none" });
      return;
    }
    if (!agreed) {
      wx.showToast({ title: "请先同意用户隐私协议", icon: "none" });
      return;
    }
    this.setData({ loading: true });
    try {
      const result = await request("/auth/login", {
        method: "POST",
        data: { phone, code }
      });
      const app = getApp();
      app.globalData.user = result.user;
      wx.setStorageSync("token", result.token);
      wx.setStorageSync("user", result.user);
      wx.switchTab({ url: "/pages/home/home" });
    } catch (error) {
      wx.showToast({ title: error.message || "登录失败", icon: "none" });
    } finally {
      this.setData({ loading: false });
    }
  }
});

Page({
  data: {
    user: {
      name: "内部员工",
      department: "员工食堂"
    },
    avatarText: "员"
  },

  onShow() {
    if (typeof this.getTabBar === "function" && this.getTabBar()) {
      this.getTabBar().setData({ selected: 3 });
    }
    const user = wx.getStorageSync("user");
    if (user) {
      this.setData({
        user,
        avatarText: (user.name || "员").slice(0, 1)
      });
    }
  },

  goConsumption() {
    wx.navigateTo({ url: "/pages/consumption/consumption" });
  },

  goMessages() {
    wx.navigateTo({ url: "/pages/messages/messages" });
  }
});

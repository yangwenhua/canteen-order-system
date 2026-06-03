Component({
  data: {
    selected: 0,
    list: [
      {
        pagePath: "/pages/home/home",
        text: "首页",
        iconClass: "home"
      },
      {
        pagePath: "/pages/order/order",
        text: "订餐",
        iconClass: "dine"
      },
      {
        pagePath: "/pages/records/records",
        text: "订单",
        iconClass: "order"
      },
      {
        pagePath: "/pages/profile/profile",
        text: "我的",
        iconClass: "profile"
      }
    ]
  },

  methods: {
    switchTab(event) {
      const { path, index } = event.currentTarget.dataset;
      if (Number(index) === this.data.selected) return;
      wx.switchTab({ url: path });
    }
  }
});

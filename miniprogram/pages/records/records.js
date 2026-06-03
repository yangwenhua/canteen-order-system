const { request, toAssetUrl } = require("../../utils/request");
const { dishes } = require("../../utils/mock");

function getDishImage(item, index) {
  if (item && item.image) return toAssetUrl(item.image);
  const matched = dishes.find((dish) => item && (dish.id === item.dishId || dish.name === item.name));
  return matched ? matched.image : dishes[index % dishes.length].image;
}

Page({
  data: {
    records: [],
    filteredRecords: [],
    activeStatus: "all",
    statusTabs: [
      { key: "all", label: "全部" },
      { key: "pending_pickup", label: "待取餐" },
      { key: "completed", label: "已完成" },
      { key: "cancelled", label: "已取消" }
    ],
    loading: false
  },

  onShow() {
    if (typeof this.getTabBar === "function" && this.getTabBar()) {
      this.getTabBar().setData({ selected: 2 });
    }
    this.loadRecords();
  },

  goBack() {
    wx.navigateBack();
  },

  goOrder() {
    wx.switchTab({ url: "/pages/order/order" });
  },

  async loadRecords() {
    const user = wx.getStorageSync("user") || { id: "user-1" };
    this.setData({ loading: true });
    try {
      const orders = await request(`/orders?userId=${user.id}`);
      this.setData({
        records: orders.map((order) => {
          const items = order.items || [];
          const statusKey = order.status === "cancelled" ? "cancelled" : order.status === "completed" ? "completed" : "pending_pickup";
          return {
            id: order.id,
            meal: order.mealType === "breakfast" ? "早餐" : "午餐",
            image: getDishImage(items[0], 0),
            title: items.map((item) => item.name).join("、") || "订餐订单",
            count: items.reduce((sum, item) => sum + Number(item.quantity || 1), 0),
            price: Number(order.totalAmount || 0).toFixed(2),
            statusKey,
            status: statusKey === "cancelled" ? "已取消" : statusKey === "completed" ? "已完成" : "待取餐",
            time: order.createdAt ? order.createdAt.slice(0, 16).replace("T", " ") : ""
          };
        })
      }, () => this.refreshFilteredRecords());
    } catch (error) {
      wx.showToast({ title: "记录加载失败", icon: "none" });
    } finally {
      this.setData({ loading: false });
    }
  },

  selectStatus(event) {
    this.setData({ activeStatus: event.currentTarget.dataset.status }, () => {
      this.refreshFilteredRecords();
    });
  },

  refreshFilteredRecords() {
    const { activeStatus, records } = this.data;
    const filteredRecords = activeStatus === "all"
      ? records
      : records.filter((item) => item.statusKey === activeStatus);
    this.setData({ filteredRecords });
  },

  goDetail(event) {
    const id = event.currentTarget.dataset.id;
    wx.navigateTo({ url: `/pages/order-detail/order-detail?id=${id}` });
  }
});

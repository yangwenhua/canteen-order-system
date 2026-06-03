import { createRouter, createWebHistory } from "vue-router";
import { TOKEN_KEY } from "../api/request";
import AdminLayout from "../layout/AdminLayout.vue";
import LoginView from "../views/LoginView.vue";
import DashboardView from "../views/DashboardView.vue";
import UsersView from "../views/UsersView.vue";
import OrdersView from "../views/OrdersView.vue";
import CategoriesView from "../views/CategoriesView.vue";
import DishesView from "../views/DishesView.vue";
import MenuPublishView from "../views/MenuPublishView.vue";
import ConsumptionsView from "../views/ConsumptionsView.vue";
import SurveysView from "../views/SurveysView.vue";
import SurveyConfigView from "../views/SurveyConfigView.vue";
import FeedbackView from "../views/FeedbackView.vue";
import NoticesView from "../views/NoticesView.vue";

export const menuGroups = [
  {
    title: "基础管理",
    items: [{ path: "/users", label: "人员管理" }]
  },
  {
    title: "预约管理",
    items: [{ path: "/orders", label: "预约订单" }]
  },
  {
    title: "菜谱管理",
    items: [
      { path: "/categories", label: "菜品类别管理" },
      { path: "/dishes", label: "菜品管理" },
      { path: "/menu-publish", label: "发布菜谱" }
    ]
  },
  {
    title: "消费管理",
    items: [{ path: "/consumptions", label: "消费管理" }]
  },
  {
    title: "内容管理",
    items: [
      { path: "/survey-config", label: "问卷配置" },
      { path: "/surveys", label: "问卷查看" },
      { path: "/feedback", label: "意见反馈" },
      { path: "/notices", label: "通知公告" }
    ]
  }
];

const routes = [
  { path: "/login", component: LoginView, meta: { public: true } },
  {
    path: "/",
    component: AdminLayout,
    redirect: "/dashboard",
    children: [
      { path: "dashboard", component: DashboardView, meta: { title: "首页" } },
      { path: "users", component: UsersView, meta: { title: "人员管理" } },
      { path: "orders", component: OrdersView, meta: { title: "预约订单" } },
      { path: "categories", component: CategoriesView, meta: { title: "菜品类别管理" } },
      { path: "dishes", component: DishesView, meta: { title: "菜品管理" } },
      { path: "menu-publish", component: MenuPublishView, meta: { title: "发布菜谱" } },
      { path: "consumptions", component: ConsumptionsView, meta: { title: "消费管理" } },
      { path: "surveys", component: SurveysView, meta: { title: "问卷查看" } },
      { path: "survey-config", component: SurveyConfigView, meta: { title: "问卷配置" } },
      { path: "feedback", component: FeedbackView, meta: { title: "意见反馈" } },
      { path: "notices", component: NoticesView, meta: { title: "通知公告" } }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to) => {
  if (to.meta.public) return true;
  if (!localStorage.getItem(TOKEN_KEY)) return "/login";
  return true;
});

export default router;

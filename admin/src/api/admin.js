import http from "./request";

export function login(data) {
  return http.post("/auth/login", data);
}

export function getSummary(params) {
  return http.get("/reports/summary", { params });
}

export function listUsers(params) {
  return http.get("/admin/users", { params });
}

export function createUser(data) {
  return http.post("/admin/users", data);
}

export function updateUser(id, data) {
  return http.put(`/admin/users/${id}`, data);
}

export function deleteUser(id) {
  return http.delete(`/admin/users/${id}`);
}

export function listDishes(params) {
  return http.get("/admin/dishes", { params });
}

export function listCategories(params) {
  return http.get("/admin/categories", { params });
}

export function createCategory(data) {
  return http.post("/admin/categories", data);
}

export function updateCategory(id, data) {
  return http.put(`/admin/categories/${id}`, data);
}

export function deleteCategory(id) {
  return http.delete(`/admin/categories/${id}`);
}

export function uploadFile(file) {
  const data = new FormData();
  data.append("file", file);
  return http.post("/admin/uploads", data);
}

export function createDish(data) {
  return http.post("/admin/dishes", data);
}

export function updateDish(id, data) {
  return http.put(`/admin/dishes/${id}`, data);
}

export function deleteDish(id) {
  return http.delete(`/admin/dishes/${id}`);
}

export function listOrders(params) {
  return http.get("/admin/orders", { params });
}

export function getOrderDetail(id) {
  return http.get(`/admin/orders/${id}`);
}

export function updateOrderStatus(id, status) {
  return http.post(`/admin/orders/${id}/status`, { status });
}

export function listMenuPublications(params) {
  return http.get("/admin/menu-publications", { params });
}

export function createMenuPublication(data) {
  return http.post("/admin/menu-publications", data);
}

export function updateMenuPublication(id, data) {
  return http.put(`/admin/menu-publications/${id}`, data);
}

export function deleteMenuPublication(id) {
  return http.delete(`/admin/menu-publications/${id}`);
}

export function getMenuWeek(params) {
  return http.get("/admin/menu-week", { params });
}

export function saveMenuWeek(data) {
  return http.post("/admin/menu-week", data);
}

export function listNotices(params) {
  return http.get("/admin/notices", { params });
}

export function createNotice(data) {
  return http.post("/admin/notices", data);
}

export function updateNotice(id, data) {
  return http.put(`/admin/notices/${id}`, data);
}

export function deleteNotice(id) {
  return http.delete(`/admin/notices/${id}`);
}

export function listFeedback(params) {
  return http.get("/admin/feedback", { params });
}

export function updateFeedback(id, data) {
  return http.put(`/admin/feedback/${id}`, data);
}

export function listSurveys(params) {
  return http.get("/admin/surveys", { params });
}

export function listSurveyQuestions(params) {
  return http.get("/admin/survey-questions", { params });
}

export function createSurveyQuestion(data) {
  return http.post("/admin/survey-questions", data);
}

export function updateSurveyQuestion(id, data) {
  return http.put(`/admin/survey-questions/${id}`, data);
}

export function deleteSurveyQuestion(id) {
  return http.delete(`/admin/survey-questions/${id}`);
}

export function listConsumptions(params) {
  return http.get("/admin/consumptions", { params });
}

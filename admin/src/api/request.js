import axios from "axios";
import { ElMessage } from "element-plus";
import router from "../router";

export const TOKEN_KEY = "canteen-admin-token";
export const USER_KEY = "canteen-admin-user";

const http = axios.create({
  baseURL: "/api",
  timeout: 12000
});

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => {
    const body = response.data || {};
    if (body.code === 0) return body.data;
    return Promise.reject(new Error(body.message || "请求失败"));
  },
  (error) => {
    const message = error.response?.data?.message || error.message || "网络请求失败";
    if (error.response?.status === 403) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
      router.replace("/login");
    }
    ElMessage.error(message);
    return Promise.reject(error);
  }
);

export default http;

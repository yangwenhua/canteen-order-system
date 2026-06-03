<script setup>
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { menuGroups } from "../router";
import { TOKEN_KEY, USER_KEY } from "../api/request";

const route = useRoute();
const router = useRouter();
const user = computed(() => {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || "{}");
  } catch {
    return {};
  }
});

function logout() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  router.replace("/login");
}
</script>

<template>
  <el-container class="admin-shell">
    <el-aside width="236px" class="sidebar">
      <div class="brand">
        <div class="brand-mark"></div>
        <div>
          <div class="brand-title">食堂订餐管理后台</div>
          <div class="brand-subtitle">Canteen Admin</div>
        </div>
      </div>
      <el-menu
        :default-active="route.path"
        :default-openeds="menuGroups.map((group) => group.title)"
        router
        class="side-menu"
        background-color="transparent"
        text-color="#667085"
        active-text-color="#2f6df6"
      >
        <el-menu-item index="/dashboard">首页</el-menu-item>
        <el-sub-menu v-for="group in menuGroups" :key="group.title" :index="group.title">
          <template #title>{{ group.title }}</template>
          <el-menu-item v-for="item in group.items" :key="item.path" :index="item.path">
            {{ item.label }}
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>管理后台</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title || "首页" }}</el-breadcrumb-item>
          </el-breadcrumb>
          <h1>{{ route.meta.title || "首页" }}</h1>
        </div>
        <div class="user-area">
          <div class="search-pill">搜索 / 快捷操作</div>
          <div class="user-card">
            <span class="avatar">A</span>
            <span>{{ user.name || "后台管理员" }}</span>
          </div>
          <el-button text type="primary" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-shell {
  min-height: 100vh;
  background:
    radial-gradient(circle at 20% 0%, rgba(47, 109, 246, 0.18), transparent 24%),
    radial-gradient(circle at 90% 5%, rgba(18, 199, 139, 0.14), transparent 22%),
    #eef4ff;
}

.sidebar {
  margin: 18px 0 18px 18px;
  border-radius: 26px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(255, 255, 255, 0.9);
  color: #1f2937;
  box-shadow: 0 22px 60px rgba(70, 92, 140, 0.13);
  overflow: hidden;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 72px;
  padding: 0 22px;
  border-bottom: 1px solid #eef2f7;
}

.brand-mark {
  width: 38px;
  height: 38px;
  border-radius: 14px;
  background: linear-gradient(135deg, #2f6df6, #22d39a);
  box-shadow: 0 12px 26px rgba(47, 109, 246, 0.24);
}

.brand-title {
  font-weight: 700;
  font-size: 17px;
}

.brand-subtitle {
  margin-top: 3px;
  color: #98a2b3;
  font-size: 12px;
}

.side-menu {
  border-right: none;
  padding: 12px;
}

.side-menu :deep(.el-menu-item),
.side-menu :deep(.el-sub-menu__title) {
  height: 44px;
  margin: 5px 0;
  border-radius: 14px;
  font-weight: 700;
}

.side-menu :deep(.el-menu-item.is-active) {
  background: #eaf1ff;
  color: #2f6df6;
}

.side-menu :deep(.el-sub-menu .el-menu-item) {
  min-width: 0;
  padding-left: 44px !important;
}

.topbar {
  height: 92px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 18px 18px 0 18px;
  padding: 0 26px;
  border-radius: 26px;
  background: rgba(255, 255, 255, 0.86);
  border: 1px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 16px 48px rgba(70, 92, 140, 0.1);
}

.topbar h1 {
  margin: 8px 0 0;
  font-size: 26px;
  letter-spacing: 0;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-pill {
  width: 220px;
  padding: 10px 16px;
  border-radius: 999px;
  color: #98a2b3;
  background: #f5f8ff;
  font-size: 13px;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 8px 12px 8px 8px;
  border-radius: 999px;
  background: #f6f9ff;
  font-weight: 700;
}

.avatar {
  width: 28px;
  height: 28px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  color: #fff;
  background: #2f6df6;
}

.main-content {
  padding: 22px 18px 28px;
  background: transparent;
}
</style>

<script setup>
import { computed, reactive, ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { getMenuWeek, listDishes, saveMenuWeek } from "../api/admin";

const weekDays = ["周一", "周二", "周三", "周四", "周五", "周六", "周日"];
const loading = ref(false);
const saving = ref(false);
const activeDay = ref(0);
const dishOptions = ref([]);
const addDialogVisible = ref(false);
const addMealType = ref("breakfast");
const selectedDishIds = ref([]);
const savedSnapshot = ref("");
const week = reactive({
  weekStart: "",
  weekEnd: "",
  days: []
});

const currentDay = computed(() => week.days[activeDay.value] || { breakfast: [], lunch: [] });
const isDirty = computed(() => savedSnapshot.value && savedSnapshot.value !== snapshotDays(week.days));
const weekTitle = computed(() => {
  if (!week.weekStart) return "周食谱定制";
  return `周食谱定制（${week.weekStart} 至 ${week.weekEnd}）`;
});

function formatDate(date) {
  const yyyy = date.getFullYear();
  const mm = String(date.getMonth() + 1).padStart(2, "0");
  const dd = String(date.getDate()).padStart(2, "0");
  return `${yyyy}-${mm}-${dd}`;
}

function parseDate(value) {
  const [year, month, day] = value.split("-").map(Number);
  return new Date(year, month - 1, day);
}

function getMonday(date = new Date()) {
  const target = new Date(date);
  const day = target.getDay() || 7;
  target.setDate(target.getDate() - day + 1);
  return formatDate(target);
}

async function shiftWeek(days) {
  if (!(await confirmUnsavedChanges())) return;
  const next = parseDate(week.weekStart);
  next.setDate(next.getDate() + days);
  loadWeek(formatDate(next));
}

async function goCurrentWeek() {
  if (!(await confirmUnsavedChanges())) return;
  loadWeek(getMonday());
}

function normalizeWeek(data, start) {
  const first = parseDate(start);
  const source = new Map((data.days || []).map((day) => [day.menuDate, day]));
  return Array.from({ length: 7 }, (_, index) => {
    const date = new Date(first);
    date.setDate(date.getDate() + index);
    const menuDate = formatDate(date);
    const day = source.get(menuDate) || {};
    return {
      menuDate,
      breakfast: (day.breakfast || []).map(normalizeItem),
      lunch: (day.lunch || []).map(normalizeItem)
    };
  });
}

function normalizeItem(item) {
  return {
    dishId: item.dishId,
    stock: Number(item.stock || 0),
    dish: item.dish || dishOptions.value.find((dish) => dish.id === item.dishId) || {}
  };
}

function cloneItem(item) {
  return {
    dishId: item.dishId,
    stock: Number(item.stock || 0),
    dish: item.dish ? { ...item.dish } : {}
  };
}

function cloneDays(days) {
  return days.map((day) => ({
    menuDate: day.menuDate,
    breakfast: (day.breakfast || []).map(cloneItem),
    lunch: (day.lunch || []).map(cloneItem)
  }));
}

function emptyWeekDays(start) {
  return normalizeWeek({ days: [] }, start);
}

function snapshotDays(days) {
  return JSON.stringify(
    days.map((day) => ({
      menuDate: day.menuDate,
      breakfast: (day.breakfast || []).map((item) => ({ dishId: item.dishId, stock: Number(item.stock || 0) })),
      lunch: (day.lunch || []).map((item) => ({ dishId: item.dishId, stock: Number(item.stock || 0) }))
    }))
  );
}

function buildWeekPayload() {
  return {
    weekStart: week.weekStart,
    status: "published",
    publisher: "admin",
    days: week.days.map((day) => ({
      menuDate: day.menuDate,
      breakfast: day.breakfast.map((item) => ({ dishId: item.dishId, stock: item.stock })),
      lunch: day.lunch.map((item) => ({ dishId: item.dishId, stock: item.stock }))
    }))
  };
}

async function loadWeek(start = week.weekStart || getMonday()) {
  loading.value = true;
  try {
    const data = await getMenuWeek({ weekStart: start });
    week.weekStart = data.weekStart;
    week.weekEnd = data.weekEnd;
    week.days = normalizeWeek(data, data.weekStart);
    savedSnapshot.value = snapshotDays(week.days);
  } finally {
    loading.value = false;
  }
}

async function loadDishes() {
  const data = await listDishes({ status: "on_sale", page: 1, pageSize: 500 });
  dishOptions.value = data.list;
}

function openAdd(mealType) {
  addMealType.value = mealType;
  selectedDishIds.value = [];
  addDialogVisible.value = true;
}

function availableDishes(mealType) {
  return dishOptions.value.filter((dish) => (dish.mealTypes || "").split(",").includes(mealType));
}

function addDishes() {
  const target = currentDay.value[addMealType.value];
  const existed = new Set(target.map((item) => item.dishId));
  for (const dishId of selectedDishIds.value) {
    if (existed.has(dishId)) continue;
    const dish = dishOptions.value.find((item) => item.id === dishId);
    target.push({ dishId, stock: 150, dish });
  }
  addDialogVisible.value = false;
}

function removeDish(mealType, index) {
  currentDay.value[mealType].splice(index, 1);
}

async function useLastWeek() {
  if (!(await confirmUnsavedChanges())) return;
  const last = parseDate(week.weekStart);
  last.setDate(last.getDate() - 7);
  const data = await getMenuWeek({ weekStart: formatDate(last) });
  const lastDays = normalizeWeek(data, data.weekStart);
  const currentStart = week.weekStart;
  week.days = emptyWeekDays(currentStart).map((day, index) => ({
    ...day,
    breakfast: (lastDays[index]?.breakfast || []).map(cloneItem),
    lunch: (lastDays[index]?.lunch || []).map(cloneItem)
  }));
  ElMessage.success("已选用上周方案");
}

async function saveCurrentWeek(showMessage = true) {
  saving.value = true;
  try {
    await saveMenuWeek(buildWeekPayload());
    savedSnapshot.value = snapshotDays(week.days);
    if (showMessage) ElMessage.success("食谱发布成功");
  } finally {
    saving.value = false;
  }
}

async function confirmUnsavedChanges() {
  if (!isDirty.value) return true;
  try {
    await ElMessageBox.confirm("当前周有未保存的菜谱修改，是否先发布保存后再继续？", "未保存修改", {
      confirmButtonText: "保存并继续",
      cancelButtonText: "放弃修改",
      distinguishCancelAndClose: true,
      type: "warning"
    });
    await saveCurrentWeek(false);
    return true;
  } catch (action) {
    return action === "cancel";
  }
}

async function publishWeek() {
  await saveCurrentWeek(true);
  loadWeek();
}

function exportCsv() {
  const rows = [["日期", "星期", "餐别", "菜品", "库存"]];
  week.days.forEach((day, index) => {
    for (const meal of ["breakfast", "lunch"]) {
      const label = meal === "breakfast" ? "早餐" : "午餐";
      day[meal].forEach((item) => rows.push([day.menuDate, weekDays[index], label, item.dish?.name || item.dishId, item.stock]));
    }
  });
  const csv = rows.map((row) => row.map((cell) => `"${String(cell).replaceAll('"', '""')}"`).join(",")).join("\n");
  const blob = new Blob([`\ufeff${csv}`], { type: "text/csv;charset=utf-8" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = `${week.weekStart}_食谱.csv`;
  link.click();
  URL.revokeObjectURL(url);
}

onMounted(async () => {
  await loadDishes();
  await loadWeek(getMonday());
});
</script>

<template>
  <div class="page-card menu-page">
    <div class="publish-header">
      <div>
        <div class="breadcrumb">菜谱管理 / 发布菜谱</div>
        <div class="week-title">
          {{ weekTitle }}
          <el-button text @click="shiftWeek(-7)">〈 上周</el-button>
          <el-button text @click="goCurrentWeek">本周</el-button>
          <el-button text @click="shiftWeek(7)">下周 〉</el-button>
        </div>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="useLastWeek">选用上周方案</el-button>
        <el-button type="primary" @click="exportCsv">导出</el-button>
        <el-button type="primary" :loading="saving" @click="publishWeek">发布食谱</el-button>
      </div>
    </div>

    <el-tabs v-model="activeDay" class="day-tabs">
      <el-tab-pane v-for="(label, index) in weekDays" :key="label" :label="label" :name="index" />
    </el-tabs>

    <div v-loading="loading" class="meal-grid">
      <section class="meal-panel">
        <div class="meal-title">
          <strong>早餐定制</strong>
          <el-button type="primary" text @click="openAdd('breakfast')">＋ 添加菜品</el-button>
        </div>
        <div class="meal-list">
          <div v-for="(item, index) in currentDay.breakfast" :key="item.dishId" class="meal-item">
            <el-image class="meal-image" :src="item.dish?.image" fit="cover" />
            <div class="meal-info">
              <strong>{{ item.dish?.name || item.dishId }}</strong>
              <div class="stock-row">库存 <el-input-number v-model="item.stock" :min="0" :controls="false" /></div>
            </div>
            <el-button circle text @click="removeDish('breakfast', index)">×</el-button>
          </div>
        </div>
      </section>

      <section class="meal-panel">
        <div class="meal-title">
          <strong>午餐定制</strong>
          <el-button type="primary" text @click="openAdd('lunch')">＋ 添加菜品</el-button>
        </div>
        <div class="meal-list">
          <div v-for="(item, index) in currentDay.lunch" :key="item.dishId" class="meal-item">
            <el-image class="meal-image" :src="item.dish?.image" fit="cover" />
            <div class="meal-info">
              <strong>{{ item.dish?.name || item.dishId }}</strong>
              <div class="stock-row">库存 <el-input-number v-model="item.stock" :min="0" :controls="false" /></div>
            </div>
            <el-button circle text @click="removeDish('lunch', index)">×</el-button>
          </div>
        </div>
      </section>
    </div>

    <el-dialog v-model="addDialogVisible" :title="addMealType === 'breakfast' ? '添加早餐菜品' : '添加午餐菜品'" width="620px">
      <el-select v-model="selectedDishIds" multiple filterable placeholder="选择菜品" style="width: 100%">
        <el-option
          v-for="dish in availableDishes(addMealType)"
          :key="dish.id"
          :label="`${dish.name} / ${dish.category} / ￥${Number(dish.price).toFixed(2)}`"
          :value="dish.id"
        />
      </el-select>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="addDishes">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.menu-page {
  min-height: 720px;
}

.publish-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 24px;
  margin-bottom: 18px;
  padding: 4px 2px 0;
}

.breadcrumb {
  color: #98a2b3;
  margin-bottom: 12px;
  font-weight: 700;
}

.week-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 22px;
  font-weight: 900;
  color: #1f2937;
}

.header-actions {
  display: flex;
  gap: 12px;
  padding-top: 30px;
}

.day-tabs {
  width: 620px;
  margin-bottom: 20px;
  padding: 8px 16px 0;
  border-radius: 18px;
  background: #f6f9ff;
}

.day-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.day-tabs :deep(.el-tabs__item) {
  font-weight: 800;
  color: #667085;
}

.day-tabs :deep(.el-tabs__item.is-active) {
  color: #2f6df6;
}

.meal-grid {
  display: grid;
  grid-template-columns: minmax(360px, 1fr) minmax(360px, 1fr);
  gap: 24px;
  max-width: 1200px;
}

.meal-panel {
  border: 1px solid #edf2ff;
  border-radius: 24px;
  min-height: 458px;
  background: #fff;
  overflow: hidden;
  box-shadow: 0 16px 44px rgba(70, 92, 140, 0.08);
}

.meal-title {
  height: 64px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #f4f8ff, #f9fbff);
  font-size: 17px;
}

.meal-list {
  padding: 16px;
  display: grid;
  gap: 14px;
}

.meal-item {
  min-height: 96px;
  border: 1px solid #edf0f5;
  border-radius: 18px;
  padding: 14px;
  display: grid;
  grid-template-columns: 68px 1fr 36px;
  gap: 14px;
  align-items: center;
  background: #fff;
  transition: 0.2s ease;
}

.meal-item:hover {
  border-color: #cfe0ff;
  box-shadow: 0 14px 32px rgba(47, 109, 246, 0.1);
}

.meal-image {
  width: 64px;
  height: 64px;
  border-radius: 14px;
  background: #eef3fb;
}

.meal-info {
  display: grid;
  gap: 10px;
}

.stock-row {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #667085;
  font-weight: 700;
}

.stock-row :deep(.el-input-number) {
  width: 88px;
}
</style>

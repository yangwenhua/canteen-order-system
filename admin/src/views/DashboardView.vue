<script setup>
import { onMounted, ref } from "vue";
import { getSummary, listDishes, listFeedback, listOrders } from "../api/admin";

const summary = ref({});
const stats = ref([
  { label: "订单数", value: 0, hint: "今日累计订单", accent: "blue" },
  { label: "营收", value: "￥0.00", hint: "订单消费金额", accent: "green" },
  { label: "待处理反馈", value: 0, hint: "需要尽快处理", accent: "orange" },
  { label: "上架菜品", value: 0, hint: "当前可售菜品", accent: "purple" }
]);

async function load() {
  const [summaryData, dishesData, feedbackData, ordersData] = await Promise.all([
    getSummary(),
    listDishes({ status: "on_sale" }),
    listFeedback({ status: "pending", pageSize: 1 }),
    listOrders({ pageSize: 1 })
  ]);
  summary.value = summaryData;
  stats.value = [
    { label: "订单数", value: summaryData.orderCount || 0, hint: "今日累计订单", accent: "blue" },
    { label: "营收", value: `￥${Number(summaryData.revenue || 0).toFixed(2)}`, hint: "订单消费金额", accent: "green" },
    { label: "待处理反馈", value: feedbackData.total || 0, hint: "需要尽快处理", accent: "orange" },
    { label: "上架菜品", value: dishesData.total || dishesData.list?.length || 0, hint: "当前可售菜品", accent: "purple" }
  ];
  if (ordersData.total && !summaryData.orderCount) {
    stats.value[0].value = ordersData.total;
  }
}

onMounted(load);
</script>

<template>
  <div class="dashboard-page">
    <div class="stats-grid">
      <div v-for="item in stats" :key="item.label" class="stat-card" :class="`stat-${item.accent}`">
        <div class="stat-icon">{{ item.label.slice(0, 1) }}</div>
        <div class="stat-label">{{ item.label }}</div>
        <div class="stat-value">{{ item.value }}</div>
        <div class="stat-hint">{{ item.hint }}</div>
      </div>
    </div>
    <div class="overview-grid">
      <div class="page-card overview-card">
        <div class="section-head">
          <div>
            <h2>运营概览</h2>
            <p>按当前订单和消费数据自动汇总</p>
          </div>
          <el-tag type="success" effect="light">{{ summary.risk || "normal" }}</el-tag>
        </div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="风险状态">{{ summary.risk || "normal" }}</el-descriptions-item>
          <el-descriptions-item label="目标达成率">{{ Number(summary.targetAchievementRate || 0) }}</el-descriptions-item>
          <el-descriptions-item label="餐别占比">{{ summary.mealTypeShare || {} }}</el-descriptions-item>
          <el-descriptions-item label="品类占比">{{ summary.categoryShare || {} }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <div class="page-card todo-card">
        <div class="section-head">
          <div>
            <h2>今日待办</h2>
            <p>关键任务快速查看</p>
          </div>
        </div>
        <div class="todo-row"><span>✓</span><div><strong>检查菜谱发布</strong><p>确认早餐、午餐库存配置</p></div></div>
        <div class="todo-row"><span>!</span><div><strong>处理员工反馈</strong><p>未处理反馈会在这里聚合</p></div></div>
        <div class="todo-row"><span>取</span><div><strong>跟进待取餐订单</strong><p>餐前关注取餐码核销状态</p></div></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
  margin-bottom: 22px;
}

.stat-card {
  position: relative;
  padding: 22px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.94);
  border: 1px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 18px 50px rgba(70, 92, 140, 0.12);
  overflow: hidden;
}

.stat-card::after {
  content: "";
  position: absolute;
  inset: auto -30px -44px auto;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  opacity: 0.12;
  background: #2f6df6;
}

.stat-icon {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 15px;
  margin-bottom: 18px;
  color: #fff;
  background: #2f6df6;
  font-weight: 900;
  box-shadow: 0 12px 24px rgba(47, 109, 246, 0.22);
}

.stat-label {
  color: #667085;
  font-weight: 700;
}

.stat-value {
  margin-top: 8px;
  font-size: 30px;
  font-weight: 800;
}

.stat-hint {
  margin-top: 8px;
  color: #98a2b3;
  font-size: 13px;
}

.stat-green .stat-icon,
.stat-green::after {
  background: #12c78b;
}

.stat-orange .stat-icon,
.stat-orange::after {
  background: #ffb020;
}

.stat-purple .stat-icon,
.stat-purple::after {
  background: #7c5cff;
}

.overview-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 360px;
  gap: 22px;
}

.section-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

h2 {
  margin: 0;
  font-size: 20px;
}

p {
  margin: 6px 0 0;
  color: #98a2b3;
}

.todo-card {
  display: grid;
  gap: 14px;
}

.todo-row {
  display: grid;
  grid-template-columns: 44px 1fr;
  gap: 12px;
  align-items: center;
  padding: 14px;
  border-radius: 18px;
  background: #f7faff;
  border: 1px solid #edf2ff;
}

.todo-row > span {
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: 15px;
  color: #2f6df6;
  background: #eaf1ff;
  font-weight: 900;
}

.todo-row p {
  font-size: 13px;
}
</style>

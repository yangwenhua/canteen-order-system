<script setup>
import { reactive, ref, onMounted } from "vue";
import { listSurveys } from "../api/admin";

const loading = ref(false);
const detailVisible = ref(false);
const currentSurvey = ref(null);
const tableData = ref([]);
const total = ref(0);
const query = reactive({ page: 1, pageSize: 10 });

async function load() {
  loading.value = true;
  try {
    const data = await listSurveys(query);
    tableData.value = data.list;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
}

function parseAnswers(value) {
  if (!value) return {};
  try {
    return JSON.parse(value);
  } catch {
    return {};
  }
}

function openDetail(row) {
  currentSurvey.value = { ...row, answers: parseAnswers(row.answersJson) };
  detailVisible.value = true;
}

onMounted(load);
</script>

<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left"><el-button type="primary" @click="load">刷新</el-button></div>
    </div>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="userId" label="用户" width="120" />
      <el-table-column prop="answersJson" label="问卷答案" min-width="480" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="120" />
      <el-table-column prop="createdAt" label="提交时间" width="180" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button size="small" @click="openDetail(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" class="pagination" @current-change="load" />

    <el-drawer v-model="detailVisible" title="问卷详情" size="480px">
      <template v-if="currentSurvey">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户">{{ currentSurvey.userId }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ currentSurvey.status }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ currentSurvey.createdAt }}</el-descriptions-item>
        </el-descriptions>
        <el-table :data="Object.entries(currentSurvey.answers).map(([key, value]) => ({ key, value }))" border class="detail-table">
          <el-table-column prop="key" label="字段" width="140" />
          <el-table-column label="答案">
            <template #default="{ row }">{{ Array.isArray(row.value) ? row.value.join("、") : row.value }}</template>
          </el-table-column>
        </el-table>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped>
.pagination {
  margin-top: 18px;
  justify-content: flex-end;
}

.detail-table {
  margin-top: 18px;
}
</style>

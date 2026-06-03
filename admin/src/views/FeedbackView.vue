<script setup>
import { reactive, ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { listFeedback, updateFeedback } from "../api/admin";

const loading = ref(false);
const tableData = ref([]);
const total = ref(0);
const query = reactive({ q: "", status: "", page: 1, pageSize: 10 });

async function load() {
  loading.value = true;
  try {
    const data = await listFeedback(query);
    tableData.value = data.list;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
}

async function process(row) {
  await updateFeedback(row.id, { status: "processed", reply: "已处理" });
  ElMessage.success("已处理");
  load();
}

onMounted(load);
</script>

<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.q" placeholder="反馈内容" clearable style="width: 240px" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option label="待处理" value="pending" />
          <el-option label="已处理" value="processed" />
        </el-select>
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
    </div>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="userId" label="用户" width="110" />
      <el-table-column prop="content" label="反馈内容" min-width="320" />
      <el-table-column prop="contact" label="联系方式" width="160" />
      <el-table-column prop="status" label="状态" width="120" />
      <el-table-column prop="createdAt" label="提交时间" width="180" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }"><el-button size="small" type="primary" @click="process(row)">处理</el-button></template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" class="pagination" @current-change="load" />
  </div>
</template>

<style scoped>
.pagination {
  margin-top: 18px;
  justify-content: flex-end;
}
</style>

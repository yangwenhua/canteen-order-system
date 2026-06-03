<script setup>
import { reactive, ref, onMounted } from "vue";
import { listConsumptions } from "../api/admin";

const loading = ref(false);
const tableData = ref([]);
const total = ref(0);
const query = reactive({ userId: "", page: 1, pageSize: 10 });

async function load() {
  loading.value = true;
  try {
    const data = await listConsumptions(query);
    tableData.value = data.list;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
}

onMounted(load);
</script>

<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.userId" placeholder="用户ID" clearable style="width: 220px" />
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
    </div>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="title" label="消费类型" min-width="160" />
      <el-table-column prop="userId" label="用户" width="120" />
      <el-table-column prop="orderId" label="订单号" min-width="240" />
      <el-table-column prop="amount" label="金额" width="110" />
      <el-table-column prop="status" label="状态" width="110" />
      <el-table-column prop="occurredAt" label="时间" width="180" />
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

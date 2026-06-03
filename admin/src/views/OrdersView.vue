<script setup>
import { reactive, ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { getOrderDetail, listOrders, updateOrderStatus } from "../api/admin";

const loading = ref(false);
const tableData = ref([]);
const total = ref(0);
const detailVisible = ref(false);
const currentOrder = ref(null);
const query = reactive({ userId: "", status: "", mealType: "", pickupDate: "", page: 1, pageSize: 10 });

const mealMap = { breakfast: "早餐", lunch: "午餐" };
const statusMap = {
  pending_pickup: { text: "待取餐", type: "warning" },
  picked_up: { text: "已取餐", type: "primary" },
  completed: { text: "已完成", type: "success" },
  cancelled: { text: "已取消", type: "info" }
};

async function load() {
  loading.value = true;
  try {
    const data = await listOrders(query);
    tableData.value = data.list;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
}

async function changeStatus(row, status) {
  const target = statusMap[status]?.text || status;
  await ElMessageBox.confirm(`确认将订单 ${row.pickupCode} 标记为“${target}”？`, "状态确认", { type: "warning" });
  await updateOrderStatus(row.id, status);
  ElMessage.success("状态已更新");
  load();
}

async function openDetail(row) {
  currentOrder.value = await getOrderDetail(row.id);
  detailVisible.value = true;
}

function resetQuery() {
  Object.assign(query, { userId: "", status: "", mealType: "", pickupDate: "", page: 1, pageSize: query.pageSize });
  load();
}

onMounted(load);
</script>

<template>
  <div class="page-card orders-page">
    <div class="page-head">
      <div>
        <h2>预约订单</h2>
        <p>查看员工预订记录，并处理取餐、完成、取消状态</p>
      </div>
      <el-tag type="primary" effect="light">实时订单</el-tag>
    </div>
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.userId" placeholder="用户ID" clearable style="width: 200px" />
        <el-select v-model="query.mealType" placeholder="餐别" clearable style="width: 130px">
          <el-option label="早餐" value="breakfast" />
          <el-option label="午餐" value="lunch" />
        </el-select>
        <el-select v-model="query.status" placeholder="订单状态" clearable style="width: 160px">
          <el-option label="待取餐" value="pending_pickup" />
          <el-option label="已取餐" value="picked_up" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-date-picker v-model="query.pickupDate" value-format="YYYY-MM-DD" placeholder="取餐日期" style="width: 170px" />
        <el-button type="primary" @click="load">搜索</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>
    </div>
    <el-table v-loading="loading" :data="tableData">
      <el-table-column prop="pickupCode" label="取餐码" width="140" />
      <el-table-column prop="userId" label="用户" width="110" />
      <el-table-column label="餐别" width="90">
        <template #default="{ row }">{{ mealMap[row.mealType] || row.mealType }}</template>
      </el-table-column>
      <el-table-column prop="pickupDate" label="取餐日期" width="120" />
      <el-table-column label="金额" width="110">
        <template #default="{ row }">￥{{ Number(row.totalAmount).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]?.type || 'info'">{{ statusMap[row.status]?.text || row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="菜品" min-width="260">
        <template #default="{ row }">{{ row.items?.map((item) => `${item.name} x${item.quantity}`).join("、") }}</template>
      </el-table-column>
      <el-table-column label="操作" width="310" fixed="right">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button size="small" @click="openDetail(row)">详情</el-button>
            <el-button size="small" :disabled="row.status !== 'pending_pickup'" @click="changeStatus(row, 'picked_up')">已取餐</el-button>
            <el-button size="small" type="success" :disabled="!['pending_pickup', 'picked_up'].includes(row.status)" @click="changeStatus(row, 'completed')">完成</el-button>
            <el-button size="small" type="danger" :disabled="row.status !== 'pending_pickup'" @click="changeStatus(row, 'cancelled')">取消</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" class="pagination" @current-change="load" />

    <el-drawer v-model="detailVisible" title="订单详情" size="520px">
      <template v-if="currentOrder">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="订单号">{{ currentOrder.id }}</el-descriptions-item>
          <el-descriptions-item label="取餐码">{{ currentOrder.pickupCode }}</el-descriptions-item>
          <el-descriptions-item label="用户">{{ currentOrder.userId }}</el-descriptions-item>
          <el-descriptions-item label="餐别">{{ mealMap[currentOrder.mealType] }}</el-descriptions-item>
          <el-descriptions-item label="取餐日期">{{ currentOrder.pickupDate }}</el-descriptions-item>
          <el-descriptions-item label="取餐地点">{{ currentOrder.pickupLocation }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusMap[currentOrder.status]?.type || 'info'">{{ statusMap[currentOrder.status]?.text || currentOrder.status }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="金额">￥{{ Number(currentOrder.totalAmount).toFixed(2) }}</el-descriptions-item>
        </el-descriptions>
        <el-table :data="currentOrder.items" border class="detail-table">
          <el-table-column label="菜品">
            <template #default="{ row }">
              <div class="dish-cell">
                <el-image class="dish-thumb" :src="row.image" fit="cover" />
                <span>{{ row.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="90">
            <template #default="{ row }">￥{{ Number(row.price).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="72" />
          <el-table-column label="小计" width="100">
            <template #default="{ row }">￥{{ Number(row.subtotal).toFixed(2) }}</template>
          </el-table-column>
        </el-table>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped>
.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 20px;
}

.page-head h2 {
  margin: 0;
  font-size: 22px;
}

.page-head p {
  margin: 7px 0 0;
  color: #98a2b3;
}

.pagination {
  margin-top: 18px;
  justify-content: flex-end;
}

.orders-page :deep(.toolbar) {
  padding: 16px;
  border-radius: 18px;
  background: #f7faff;
  border: 1px solid #edf2ff;
}

.detail-table {
  margin-top: 18px;
}

.dish-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.dish-thumb {
  width: 52px;
  height: 38px;
  border-radius: 10px;
  background: #f3f6fb;
}
</style>

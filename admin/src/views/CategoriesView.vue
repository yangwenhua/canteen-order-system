<script setup>
import { reactive, ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { createCategory, deleteCategory, listCategories, updateCategory } from "../api/admin";

const loading = ref(false);
const dialogVisible = ref(false);
const editingId = ref("");
const tableData = ref([]);
const total = ref(0);
const query = reactive({ q: "", page: 1, pageSize: 10 });
const form = reactive({ name: "", creator: "admin", displayInDaily: true, sortOrder: 0 });

async function load() {
  loading.value = true;
  try {
    const data = await listCategories(query);
    tableData.value = data.list;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
}

function openCreate() {
  editingId.value = "";
  Object.assign(form, { name: "", creator: "admin", displayInDaily: true, sortOrder: 0 });
  dialogVisible.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  Object.assign(form, row);
  dialogVisible.value = true;
}

async function submit() {
  if (!form.name.trim()) {
    ElMessage.warning("请填写类别名称");
    return;
  }
  if (editingId.value) await updateCategory(editingId.value, form);
  else await createCategory(form);
  ElMessage.success("保存成功");
  dialogVisible.value = false;
  load();
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除类别 ${row.name}？`, "提示", { type: "warning" });
  await deleteCategory(row.id);
  ElMessage.success("删除成功");
  load();
}

async function toggleDaily(row) {
  await updateCategory(row.id, { ...row, displayInDaily: !row.displayInDaily });
  ElMessage.success("已更新展示状态");
  load();
}

onMounted(load);
</script>

<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.q" placeholder="类型名称" clearable style="width: 220px" @keyup.enter="load" />
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
      <el-button type="primary" @click="openCreate">新增</el-button>
    </div>

    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column type="index" label="序号" width="90" />
      <el-table-column prop="name" label="类别名称" min-width="180" />
      <el-table-column prop="creator" label="添加人" width="140" />
      <el-table-column prop="createdAt" label="添加时间" width="190" />
      <el-table-column label="是否展示在每日菜单" width="200">
        <template #default="{ row }">
          <el-switch :model-value="row.displayInDaily" @change="toggleDaily(row)" />
        </template>
      </el-table-column>
      <el-table-column label="操作栏" width="160">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" class="pagination" @current-change="load" />

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑类别' : '新增类别'" width="520px">
      <el-form label-width="130px">
        <el-form-item label="类别名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="添加人"><el-input v-model="form.creator" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
        <el-form-item label="每日菜单展示"><el-switch v-model="form.displayInDaily" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination {
  margin-top: 18px;
  justify-content: flex-end;
}
</style>

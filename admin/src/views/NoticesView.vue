<script setup>
import { reactive, ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { createNotice, deleteNotice, listNotices, updateNotice } from "../api/admin";

const loading = ref(false);
const dialogVisible = ref(false);
const editingId = ref("");
const tableData = ref([]);
const total = ref(0);
const query = reactive({ q: "", status: "", page: 1, pageSize: 10 });
const form = reactive({ title: "", type: "公告", content: "", publisher: "admin", publishedAt: "", status: "published", image: "" });

async function load() {
  loading.value = true;
  try {
    const data = await listNotices(query);
    tableData.value = data.list;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
}

function openCreate() {
  editingId.value = "";
  Object.assign(form, { title: "", type: "公告", content: "", publisher: "admin", publishedAt: new Date().toISOString().slice(0, 10), status: "published", image: "" });
  dialogVisible.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  Object.assign(form, row);
  dialogVisible.value = true;
}

async function submit() {
  if (editingId.value) await updateNotice(editingId.value, form);
  else await createNotice(form);
  ElMessage.success("保存成功");
  dialogVisible.value = false;
  load();
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除公告 ${row.title}？`, "提示", { type: "warning" });
  await deleteNotice(row.id);
  ElMessage.success("删除成功");
  load();
}

onMounted(load);
</script>

<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.q" placeholder="类型名称/标题" clearable style="width: 240px" @keyup.enter="load" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option label="已发布" value="published" />
          <el-option label="草稿" value="draft" />
        </el-select>
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
      <el-button type="primary" @click="openCreate">发布公告</el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column type="index" label="序号" width="70" />
      <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
      <el-table-column prop="type" label="类型" width="100" />
      <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
      <el-table-column prop="publisher" label="发布人" width="100" />
      <el-table-column prop="publishedAt" label="添加时间" width="130" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" class="pagination" @current-change="load" />

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑公告' : '发布公告'" width="640px">
      <el-form label-width="90px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="类型"><el-select v-model="form.type"><el-option label="公告" value="公告" /><el-option label="菜谱" value="菜谱" /></el-select></el-form-item>
        <el-form-item label="发布人"><el-input v-model="form.publisher" /></el-form-item>
        <el-form-item label="日期"><el-date-picker v-model="form.publishedAt" value-format="YYYY-MM-DD" type="date" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="状态"><el-select v-model="form.status"><el-option label="已发布" value="published" /><el-option label="草稿" value="draft" /></el-select></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="submit">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination {
  margin-top: 18px;
  justify-content: flex-end;
}
</style>

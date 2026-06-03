<script setup>
import { reactive, ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { createDish, deleteDish, listCategories, listDishes, updateDish, uploadFile } from "../api/admin";

const categories = ref([]);
const loading = ref(false);
const dialogVisible = ref(false);
const editingId = ref("");
const tableData = ref([]);
const total = ref(0);
const query = reactive({ q: "", category: "", mealType: "", status: "", page: 1, pageSize: 10 });
const form = reactive({
  category: "精选套餐",
  name: "",
  description: "",
  image: "/assets/order/dish-package.png",
  price: 0,
  mealTypes: ["breakfast", "lunch"],
  status: "on_sale"
});

async function load() {
  loading.value = true;
  try {
    const data = await listDishes(query);
    tableData.value = data.list;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
}

async function loadCategories() {
  const data = await listCategories({ page: 1, pageSize: 200 });
  categories.value = data.list.map((item) => item.name);
}

function openCreate() {
  editingId.value = "";
  Object.assign(form, { category: "精选套餐", name: "", description: "", image: "/assets/order/dish-package.png", price: 0, mealTypes: ["breakfast", "lunch"], status: "on_sale" });
  dialogVisible.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  Object.assign(form, row, { mealTypes: row.mealTypes ? row.mealTypes.split(",") : ["breakfast", "lunch"] });
  dialogVisible.value = true;
}

async function submit() {
  if (!form.name.trim()) {
    ElMessage.warning("请填写菜品名称");
    return;
  }
  if (!form.mealTypes.length) {
    ElMessage.warning("请至少选择一个餐别");
    return;
  }
  if (editingId.value) await updateDish(editingId.value, form);
  else await createDish(form);
  ElMessage.success("保存成功");
  dialogVisible.value = false;
  load();
}

async function uploadImage({ file }) {
  const data = await uploadFile(file);
  form.image = data.url;
  ElMessage.success("图片上传成功");
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除菜品 ${row.name}？`, "提示", { type: "warning" });
  await deleteDish(row.id);
  ElMessage.success("删除成功");
  load();
}

async function toggleStatus(row) {
  await updateDish(row.id, { ...row, mealTypes: row.mealTypes?.split(",") || [], status: row.status === "on_sale" ? "off_sale" : "on_sale" });
  ElMessage.success(row.status === "on_sale" ? "已下架" : "已上架");
  load();
}

onMounted(() => {
  load();
  loadCategories();
});
</script>

<template>
  <div class="page-card dishes-page">
    <div class="page-head">
      <div>
        <h2>菜品管理</h2>
        <p>维护菜品分类、餐别、价格、图片和上下架状态</p>
      </div>
      <el-button type="primary" @click="openCreate">新增菜品</el-button>
    </div>
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.q" placeholder="菜品名称" clearable style="width: 220px" @keyup.enter="load" />
        <el-select v-model="query.category" placeholder="分类" clearable style="width: 150px">
          <el-option v-for="item in categories" :key="item" :label="item" :value="item" />
        </el-select>
        <el-select v-model="query.mealType" placeholder="餐别" clearable style="width: 120px">
          <el-option label="早餐" value="breakfast" />
          <el-option label="午餐" value="lunch" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option label="上架" value="on_sale" />
          <el-option label="下架" value="off_sale" />
        </el-select>
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
    </div>
    <el-table v-loading="loading" :data="tableData">
      <el-table-column label="图片" width="92">
        <template #default="{ row }">
          <el-image class="dish-thumb" :src="row.image" fit="cover" :preview-src-list="[row.image]" preview-teleported />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="菜品名称" min-width="140" />
      <el-table-column prop="category" label="分类" width="120" />
      <el-table-column label="价格" width="110">
        <template #default="{ row }">￥{{ Number(row.price).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="餐别" width="160">
        <template #default="{ row }">
          <el-tag v-if="row.mealTypes?.includes('breakfast')" size="small">早餐</el-tag>
          <el-tag v-if="row.mealTypes?.includes('lunch')" size="small" type="success">午餐</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'on_sale' ? 'success' : 'info'">{{ row.status === "on_sale" ? "上架" : "下架" }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
      <el-table-column label="操作" width="230">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 'on_sale' ? 'warning' : 'success'" @click="toggleStatus(row)">
              {{ row.status === "on_sale" ? "下架" : "上架" }}
            </el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" layout="total, prev, pager, next" class="pagination" @current-change="load" />

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑菜品' : '新增菜品'" width="620px">
      <el-form label-width="90px">
        <el-form-item label="菜品名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="分类"><el-select v-model="form.category"><el-option v-for="item in categories" :key="item" :label="item" :value="item" /></el-select></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="餐别"><el-checkbox-group v-model="form.mealTypes"><el-checkbox label="breakfast">早餐</el-checkbox><el-checkbox label="lunch">午餐</el-checkbox></el-checkbox-group></el-form-item>
        <el-form-item label="图片">
          <div class="image-uploader">
            <el-image v-if="form.image" class="dish-preview" :src="form.image" fit="cover" />
            <el-upload :show-file-list="false" accept="image/*" :http-request="uploadImage">
              <el-button>上传图片</el-button>
            </el-upload>
            <el-input v-model="form.image" placeholder="图片地址" />
          </div>
        </el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="状态"><el-select v-model="form.status"><el-option label="上架" value="on_sale" /><el-option label="下架" value="off_sale" /></el-select></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="submit">保存</el-button></template>
    </el-dialog>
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

.dishes-page :deep(.toolbar) {
  padding: 16px;
  border-radius: 18px;
  background: #f7faff;
  border: 1px solid #edf2ff;
}

.pagination {
  margin-top: 18px;
  justify-content: flex-end;
}

.dish-thumb {
  width: 64px;
  height: 46px;
  border-radius: 12px;
  background: #f3f6fb;
}

.image-uploader {
  display: grid;
  grid-template-columns: 96px 96px 1fr;
  gap: 12px;
  align-items: center;
  width: 100%;
}

.dish-preview {
  width: 88px;
  height: 64px;
  border-radius: 12px;
  background: #f3f6fb;
}
</style>

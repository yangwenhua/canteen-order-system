<script setup>
import { reactive, ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { createSurveyQuestion, deleteSurveyQuestion, listSurveyQuestions, updateSurveyQuestion } from "../api/admin";

const loading = ref(false);
const dialogVisible = ref(false);
const editingId = ref("");
const tableData = ref([]);
const total = ref(0);
const query = reactive({ status: "", page: 1, pageSize: 10 });
const form = reactive({
  title: "",
  type: "radio",
  optionText: "满意\n一般\n不满意",
  requiredFlag: true,
  sortOrder: 0,
  status: "enabled"
});

const typeMap = { radio: "单选", checkbox: "多选", textarea: "文本" };

async function load() {
  loading.value = true;
  try {
    const data = await listSurveyQuestions(query);
    tableData.value = data.list;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
}

function parseOptions(value) {
  if (!value) return [];
  try {
    return JSON.parse(value);
  } catch {
    return [];
  }
}

function buildPayload() {
  return {
    title: form.title,
    type: form.type,
    options: form.type === "textarea" ? [] : form.optionText.split("\n").map((item) => item.trim()).filter(Boolean),
    requiredFlag: form.requiredFlag,
    sortOrder: form.sortOrder,
    status: form.status
  };
}

function openCreate() {
  editingId.value = "";
  Object.assign(form, { title: "", type: "radio", optionText: "满意\n一般\n不满意", requiredFlag: true, sortOrder: 0, status: "enabled" });
  dialogVisible.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  Object.assign(form, {
    title: row.title,
    type: row.type,
    optionText: parseOptions(row.optionsJson).join("\n"),
    requiredFlag: row.requiredFlag,
    sortOrder: row.sortOrder,
    status: row.status
  });
  dialogVisible.value = true;
}

async function submit() {
  const payload = buildPayload();
  if (!payload.title.trim()) {
    ElMessage.warning("请填写题目标题");
    return;
  }
  if (payload.type !== "textarea" && !payload.options.length) {
    ElMessage.warning("请填写题目选项");
    return;
  }
  if (editingId.value) await updateSurveyQuestion(editingId.value, payload);
  else await createSurveyQuestion(payload);
  ElMessage.success("保存成功");
  dialogVisible.value = false;
  load();
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除题目“${row.title}”？`, "提示", { type: "warning" });
  await deleteSurveyQuestion(row.id);
  ElMessage.success("删除成功");
  load();
}

onMounted(load);
</script>

<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option label="启用" value="enabled" />
          <el-option label="停用" value="disabled" />
        </el-select>
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
      <el-button type="primary" @click="openCreate">新增题目</el-button>
    </div>

    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column prop="title" label="题目" min-width="260" show-overflow-tooltip />
      <el-table-column label="题型" width="90">
        <template #default="{ row }">{{ typeMap[row.type] || row.type }}</template>
      </el-table-column>
      <el-table-column label="选项" min-width="260" show-overflow-tooltip>
        <template #default="{ row }">{{ parseOptions(row.optionsJson).join("、") || "-" }}</template>
      </el-table-column>
      <el-table-column label="必填" width="80">
        <template #default="{ row }">{{ row.requiredFlag ? "是" : "否" }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 'enabled' ? 'success' : 'info'">{{ row.status === "enabled" ? "启用" : "停用" }}</el-tag>
        </template>
      </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑题目' : '新增题目'" width="620px">
      <el-form label-width="90px">
        <el-form-item label="题目标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="题型">
          <el-radio-group v-model="form.type">
            <el-radio-button label="radio">单选</el-radio-button>
            <el-radio-button label="checkbox">多选</el-radio-button>
            <el-radio-button label="textarea">文本</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type !== 'textarea'" label="选项">
          <el-input v-model="form.optionText" type="textarea" :rows="4" placeholder="每行一个选项" />
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
        <el-form-item label="是否必填"><el-switch v-model="form.requiredFlag" active-text="必填" inactive-text="选填" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="启用" value="enabled" />
            <el-option label="停用" value="disabled" />
          </el-select>
        </el-form-item>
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

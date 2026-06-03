<script setup>
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { login } from "../api/admin";
import { TOKEN_KEY, USER_KEY } from "../api/request";

const router = useRouter();
const loading = ref(false);
const form = reactive({
  phone: "13900000000",
  code: "123456"
});

async function submit() {
  loading.value = true;
  try {
    const result = await login(form);
    localStorage.setItem(TOKEN_KEY, result.token);
    localStorage.setItem(USER_KEY, JSON.stringify(result.user));
    ElMessage.success("登录成功");
    router.replace("/dashboard");
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-panel">
      <div class="title">食堂订餐管理后台</div>
      <div class="subtitle">请输入管理员账号登录</div>
      <el-form :model="form" label-position="top" class="login-form">
        <el-form-item label="手机号">
          <el-input v-model="form.phone" size="large" />
        </el-form-item>
        <el-form-item label="验证码">
          <el-input v-model="form.code" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" class="login-button" @click="submit">
          登录
        </el-button>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #eef4ff 0%, #f7fbff 52%, #f5f7fb 100%);
}

.login-panel {
  width: 420px;
  padding: 42px;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 20px 60px rgba(34, 64, 120, 0.12);
}

.title {
  font-size: 28px;
  font-weight: 800;
}

.subtitle {
  margin-top: 8px;
  color: #8c8f99;
}

.login-form {
  margin-top: 30px;
}

.login-button {
  width: 100%;
  margin-top: 8px;
}
</style>

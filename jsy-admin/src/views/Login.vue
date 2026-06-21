<template>
  <div class="login-page">
    <div class="login-card">
      <h1>淘宝宝管理后台</h1>
      <el-form :model="form" ref="formRef" :rules="rules" @submit.prevent="login">
        <el-form-item prop="account"><el-input v-model="form.account" placeholder="账号" size="large" /></el-form-item>
        <el-form-item prop="password"><el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password /></el-form-item>
        <el-form-item><el-button type="primary" size="large" @click="login" :loading="loading" style="width:100%">登 录</el-button></el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'

const router = useRouter()
const loading = ref(false)
const form = reactive({ account: '', password: '' })
const rules = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function login() {
  loading.value = true
  try {
    const res = await api.post('/admin/login', form)
    if (res.code === 200) {
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('realName', res.data.realName)
      router.push('/')
      ElMessage.success('登录成功')
    } else {
      ElMessage.error(res.message)
    }
  } finally { loading.value = false }
}
</script>

<style scoped>
.login-page { min-height:100vh; display:flex; align-items:center; justify-content:center; background:linear-gradient(135deg,#667eea,#764ba2); }
.login-card { width:400px; background:#fff; border-radius:16px; padding:40px; box-shadow:0 20px 60px rgba(0,0,0,0.3); }
.login-card h1 { text-align:center; margin-bottom:30px; font-size:22px; color:#333; }
</style>

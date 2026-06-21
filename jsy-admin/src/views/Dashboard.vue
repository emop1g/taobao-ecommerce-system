<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6"><el-card><div class="stat-label">今日订单</div><div class="stat-value">0</div></el-card></el-col>
      <el-col :span="6"><el-card><div class="stat-label">今日销售额</div><div class="stat-value">¥0.00</div></el-card></el-col>
      <el-col :span="6"><el-card><div class="stat-label">在售商品</div><div class="stat-value">{{ stats.products }}</div></el-card></el-col>
      <el-col :span="6"><el-card><div class="stat-label">注册用户</div><div class="stat-value">{{ stats.users }}</div></el-card></el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import api from '../api'
const stats = reactive({ products: 0, users: 0 })
onMounted(async () => {
  const [pRes, uRes] = await Promise.all([
    api.get('/admin/product/list?limit=1'),
    api.get('/h5/user/list?limit=1')
  ])
  if (pRes.code === 200) stats.products = pRes.total || 0
  if (uRes.code === 200) stats.users = uRes.total || 0
})
</script>

<style scoped>
.stat-label { font-size:13px; color:#999; margin-bottom:8px; }
.stat-value { font-size:28px; font-weight:700; color:#333; }
</style>

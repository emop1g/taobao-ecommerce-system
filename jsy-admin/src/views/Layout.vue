<template>
  <div class="layout">
    <el-container>
      <el-aside width="220px">
        <div class="logo">淘宝宝</div>
        <el-menu :default-active="$route.path" router background-color="#1e1e2d" text-color="#a2a3b7" active-text-color="#fff">
          <el-menu-item index="/"><el-icon><DataAnalysis /></el-icon> 控制台</el-menu-item>
          <el-menu-item index="/products"><el-icon><Goods /></el-icon> 商品管理</el-menu-item>
          <el-menu-item index="/orders"><el-icon><List /></el-icon> 订单管理</el-menu-item>
          <el-menu-item index="/users"><el-icon><Avatar /></el-icon> 用户管理</el-menu-item>
          <el-menu-item index="/admins"><el-icon><User /></el-icon> 管理员</el-menu-item>
          <el-menu-item index="/marketing"><el-icon><PriceTag /></el-icon> 营销活动</el-menu-item>
          <el-menu-item index="/content"><el-icon><Document /></el-icon> 内容管理</el-menu-item>
          <el-menu-item index="/settings"><el-icon><Setting /></el-icon> 系统设置</el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header><span>欢迎，{{ realName }}</span><el-button text @click="logout">退出登录</el-button></el-header>
        <el-main><router-view /></el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
const realName = localStorage.getItem('realName') || '管理员'
function logout() { localStorage.clear(); router.push('/login') }
</script>

<style scoped>
.layout { height:100vh; }
.el-aside { background:#1e1e2d; overflow:hidden; }
.logo { color:#fff; text-align:center; padding:20px; font-size:18px; font-weight:bold; border-bottom:1px solid #2a2a3d; }
.el-header { background:#fff; border-bottom:1px solid #e8e8e8; display:flex; align-items:center; justify-content:space-between; }
.el-main { background:#f0f2f5; }
</style>

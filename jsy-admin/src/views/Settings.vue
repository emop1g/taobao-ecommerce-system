<template>
  <div>
    <el-card><template #header><span>商城基础设置</span></template>
      <el-form label-width="120px">
        <el-form-item label="网站名称"><el-input v-model="s.siteName" /></el-form-item>
        <el-form-item label="客服电话"><el-input v-model="s.servicePhone" /></el-form-item>
        <el-form-item label="SEO标题"><el-input v-model="s.seoTitle" /></el-form-item>
        <el-form-item label="版权信息"><el-input v-model="s.copyright" /></el-form-item>
        <el-form-item><el-button type="primary" @click="saveConfig">保存</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top:16px"><template #header><span>文件存储</span></template>
      <el-form label-width="120px">
        <el-form-item label="存储方式"><el-select v-model="s.storageType"><el-option label="本地存储" value="local" /><el-option label="阿里云OSS" value="oss" /><el-option label="腾讯云COS" value="cos" /></el-select></el-form-item>
        <el-form-item label="最大上传(MB)"><el-input-number v-model="s.maxUpload" :min="1" :max="100" /></el-form-item>
        <el-form-item><el-button type="primary" @click="saveConfig">保存</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top:16px"><template #header><span>系统信息</span></template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="系统版本">v1.0.0</el-descriptions-item>
        <el-descriptions-item label="后端框架">Spring Boot 3.2</el-descriptions-item>
        <el-descriptions-item label="前端框架">Vue 3 + Element Plus</el-descriptions-item>
        <el-descriptions-item label="数据库">MySQL 8.0</el-descriptions-item>
        <el-descriptions-item label="数据库表">84张</el-descriptions-item>
        <el-descriptions-item label="ORM">MyBatis-Plus 3.5</el-descriptions-item>
        <el-descriptions-item label="认证方式">JWT + Spring Security</el-descriptions-item>
        <el-descriptions-item label="API文档">Knife4j</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'
const s = reactive({ siteName:'淘宝宝品质商城', servicePhone:'400-888-0000', seoTitle:'淘宝宝', copyright:'©2024 淘宝宝', storageType:'local', maxUpload:5 })
onMounted(async () => { const r = await api.get('/admin/config'); if (r.code === 200 && r.data) Object.assign(s, r.data) })
async function saveConfig() { const r = await api.put('/admin/config', { siteName:s.siteName, servicePhone:s.servicePhone, seoTitle:s.seoTitle, copyright:s.copyright, storageType:s.storageType, maxUpload:String(s.maxUpload) }); if (r.code === 200) ElMessage.success(r.message) }
</script>

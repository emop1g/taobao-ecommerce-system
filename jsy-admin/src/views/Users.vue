<template>
  <div>
    <el-card>
      <template #header><span>用户管理</span></template>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="uid" label="ID" width="60" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="sex" label="性别" width="60"><template #default="{row}">{{ {0:'未知',1:'男',2:'女'}[row.sex]||'未知' }}</template></el-table-column>
        <el-table-column label="余额" width="100"><template #default="{row}">¥{{ row.nowMoney||0 }}</template></el-table-column>
        <el-table-column label="积分" width="80"><template #default="{row}">{{ row.integral||0 }}</template></el-table-column>
        <el-table-column label="状态" width="80"><template #default="{row}"><el-tag :type="row.status===1?'success':'danger'">{{ row.status===1?'正常':'禁用' }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160" />
      </el-table>
      <el-pagination v-model:current-page="page" :total="total" :page-size="10" layout="total,prev,pager,next" @current-change="load" style="margin-top:16px;justify-content:flex-end" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
const list=ref([]),loading=ref(false),page=ref(1),total=ref(0)
onMounted(load)
function load(){ loading.value=true; api.get('/h5/user/list',{params:{page:page.value}}).then(r=>{if(r.code===200){list.value=r.data;total.value=r.total}}).finally(()=>loading.value=false) }
</script>

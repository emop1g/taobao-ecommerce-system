<template>
  <div>
    <el-card>
      <template #header><div class="card-header"><span>管理员管理</span><el-button type="primary" @click="openDialog()">新增管理员</el-button></div></template>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="account" label="账号" />
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="roles" label="角色" />
        <el-table-column label="状态" width="80"><template #default="{row}"><el-tag :type="row.status===1?'success':'danger'">{{ row.status===1?'正常':'禁用' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{row}">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" :type="row.status===1?'warning':'success'" @click="toggle(row.id)">{{ row.status===1?'禁用':'启用' }}</el-button>
            <el-button size="small" type="danger" @click="del(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="page" :total="total" :page-size="10" layout="total,prev,pager,next" @current-change="load" style="margin-top:16px;justify-content:flex-end" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑管理员':'新增管理员'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="账号"><el-input v-model="form.account" /></el-form-item>
        <el-form-item :label="isEdit?'密码(留空不修改)':'密码'"><el-input v-model="form.pwd" type="password" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="角色"><el-input v-model="form.roles" placeholder="角色ID逗号分隔" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref,reactive,onMounted } from 'vue'
import { ElMessage,ElMessageBox } from 'element-plus'
import api from '../api'
const list=ref([]),loading=ref(false),page=ref(1),total=ref(0),dialogVisible=ref(false),isEdit=ref(false)
const form=reactive({id:null,account:'',pwd:'',realName:'',phone:'',roles:'1',status:1})
onMounted(load)
function load(){loading.value=true;api.get('/admin/list',{params:{page:page.value}}).then(r=>{if(r.code===200){list.value=r.data;total.value=r.total}}).finally(()=>loading.value=false)}
function openDialog(row){isEdit.value=!!row;Object.assign(form,row||{id:null,account:'',pwd:'',realName:'',phone:'',roles:'1',status:1});dialogVisible.value=true}
async function save(){const method=isEdit.value?'put':'post';const data={...form};if(!isEdit.value)delete data.id;const r=method==='put'?await api.put('/admin',data):await api.post('/admin',data);if(r.code===200){ElMessage.success(r.message);dialogVisible.value=false;load()}}
async function toggle(id){const r=await api.put('/admin/toggle/'+id);ElMessage.success(r.message);load()}
function del(id){ElMessageBox.confirm('确定删除？','提示',{type:'warning'}).then(async()=>{const r=await api.delete('/admin/'+id);ElMessage.success(r.message);load()})}
</script>

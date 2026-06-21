<template>
  <div>
    <el-card>
      <template #header><div class="card-header"><span>商品管理</span><el-button type="primary" @click="openDialog()">新增商品</el-button></div></template>
      <el-row :gutter="10" style="margin-bottom:12px">
        <el-col :span="6"><el-input v-model="keyword" placeholder="搜索商品名称" clearable @clear="load" /></el-col>
        <el-col :span="4"><el-select v-model="filterCateId" placeholder="按分类筛选" clearable @change="load"><el-option v-for="c in categories" :key="c.id" :label="c.cateName" :value="c.id" /></el-select></el-col>
        <el-col :span="4"><el-button @click="load">搜索</el-button></el-col>
      </el-row>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="storeName" label="商品名称" min-width="160" show-overflow-tooltip />
        <el-table-column label="分类" width="80"><template #default="{row}">{{ cateMap[row.cateId] || row.cateId }}</template></el-table-column>
        <el-table-column label="售价" width="100"><template #default="{row}">¥{{ row.price }}</template></el-table-column>
        <el-table-column prop="stock" label="库存" width="70" />
        <el-table-column prop="sort" label="排序" width="60" />
        <el-table-column label="标签" width="100"><template #default="{row}"><span v-if="row.isHot" style="color:#e65100;font-size:12px">🔥热卖</span><span v-if="row.isNew" style="color:#6c5ce7;font-size:12px;margin-left:4px">🆕新品</span></template></el-table-column>
        <el-table-column label="状态" width="70"><template #default="{row}"><el-tag :type="row.isShow===1?'success':'danger'" size="small">{{ row.isShow===1?'上架':'下架' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{row}">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" :type="row.isShow===1?'warning':'success'" @click="toggle(row)">{{ row.isShow===1?'下架':'上架' }}</el-button>
            <el-button size="small" type="danger" @click="del(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="page" :total="total" :page-size="10" layout="total,prev,pager,next" @current-change="load" style="margin-top:16px;justify-content:flex-end" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑商品':'新增商品'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="商品名称"><el-input v-model="form.storeName" /></el-form-item>
        <el-form-item label="所属分类"><el-select v-model="form.cateId" placeholder="请选择分类"><el-option v-for="c in categories" :key="c.id" :label="c.cateName" :value="c.id" /></el-select></el-form-item>
        <el-form-item label="商品简介"><el-input v-model="form.storeInfo" /></el-form-item>
        <el-form-item label="主图URL"><el-input v-model="form.image" /></el-form-item>
        <el-row><el-col :span="12"><el-form-item label="售价"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="原价"><el-input-number v-model="form.otPrice" :min="0" :precision="2" /></el-form-item></el-col></el-row>
        <el-row><el-col :span="8"><el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item></el-col>
        <el-col :span="8"><el-form-item label="排序值"><el-input-number v-model="form.sort" :min="0" /></el-form-item></el-col>
        <el-col :span="8"><el-form-item label="赠送积分"><el-input-number v-model="form.giveIntegral" :min="0" /></el-form-item></el-col></el-row>
        <el-row><el-col :span="12"><el-form-item label="热门"><el-switch v-model="form.isHot" :active-value="1" :inactive-value="0" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="新品"><el-switch v-model="form.isNew" :active-value="1" :inactive-value="0" /></el-form-item></el-col></el-row>
        <el-form-item label="上架状态"><el-switch v-model="form.isShow" :active-value="1" :inactive-value="0" active-text="上架" /></el-form-item>
        <el-alert title="排序规则" type="info" :closable="false" show-icon style="margin-top:8px">
          <template #default><span style="font-size:12px">数值越大越靠前。首页按 热门→新品→销量→排序值 综合推荐</span></template>
        </el-alert>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

const list = ref([]), loading = ref(false), page = ref(1), total = ref(0), keyword = ref(''), filterCateId = ref(null)
const categories = ref([]), cateMap = ref({})
const dialogVisible = ref(false), isEdit = ref(false)
const form = reactive({ id:null, storeName:'', storeInfo:'', image:'', cateId:1, price:0, otPrice:0, stock:0, sort:0, giveIntegral:0, isShow:1, isHot:0, isNew:0 })

const builtinCates = [{id:2,cateName:'时尚女装'},{id:3,cateName:'数码家电'},{id:4,cateName:'美妆护肤'},{id:5,cateName:'食品生鲜'},{id:6,cateName:'母婴用品'},{id:7,cateName:'家居生活'}]

onMounted(() => { categories.value = builtinCates; builtinCates.forEach(c => cateMap.value[c.id] = c.cateName); load() })

function load() {
  loading.value = true
  const params = { page: page.value, keyword: keyword.value }
  if (filterCateId.value) params.cateId = filterCateId.value
  api.get('/admin/product/list', { params }).then(r => { if (r.code === 200) { list.value = r.data; total.value = r.total } }).finally(() => loading.value = false)
}

function openDialog(row) {
  isEdit.value = !!row
  Object.assign(form, row || { id:null, storeName:'', storeInfo:'', image:'', cateId:1, price:0, otPrice:0, stock:0, sort:0, giveIntegral:0, isShow:1, isHot:0, isNew:0 })
  dialogVisible.value = true
}

async function save() {
  const data = { ...form }
  if (!isEdit.value) { data.id = undefined }
  const r = isEdit.value ? await api.put('/admin/product', data) : await api.post('/admin/product', data)
  if (r.code === 200) { ElMessage.success(r.message); dialogVisible.value = false; load() }
}

async function toggle(row) { await api.put('/admin/product/toggle/' + row.id); load() }
function del(id) { ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => { await api.delete('/admin/product/' + id); ElMessage.success('已删除'); load() }) }
</script>

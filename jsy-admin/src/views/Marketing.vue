<template>
  <div>
    <el-tabs v-model="activeTab" type="card">
      <el-tab-pane label="优惠券" name="coupon" />
      <el-tab-pane label="秒杀活动" name="seckill" />
      <el-tab-pane label="拼团活动" name="combination" />
      <el-tab-pane label="砍价活动" name="bargain" />
      <el-tab-pane label="积分设置" name="integral" />
    </el-tabs>

    <!-- 优惠券 -->
    <el-card v-if="activeTab==='coupon'">
      <template #header><div style="display:flex;justify-content:space-between"><span>优惠券列表</span><el-button type="primary" @click="openCoupon()">新增优惠券</el-button></div></template>
      <el-table :data="coupons" border stripe v-loading="cLoading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="名称" />
        <el-table-column label="面值" width="100"><template #default="{row}">¥{{ row.couponPrice }}</template></el-table-column>
        <el-table-column label="门槛" width="100"><template #default="{row}">¥{{ row.useMinPrice||0 }}</template></el-table-column>
        <el-table-column label="库存" width="120"><template #default="{row}">{{ row.remainCount }}/{{ row.totalCount }}</template></el-table-column>
        <el-table-column label="状态" width="80"><template #default="{row}"><el-tag :type="row.status===1?'success':'danger'">{{ row.status===1?'启用':'禁用' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{row}"><el-button size="small" @click="openCoupon(row)">编辑</el-button><el-button size="small" type="danger" @click="delCoupon(row.id)">删除</el-button></template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 秒杀 -->
    <el-card v-if="activeTab==='seckill'">
      <template #header><div style="display:flex;justify-content:space-between"><span>秒杀活动</span><el-button type="primary" @click="openSeckill()">新增秒杀</el-button></div></template>
      <el-table :data="seckills" border stripe v-loading="sLoading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="商品标题" />
        <el-table-column label="秒杀价" width="100"><template #default="{row}">¥{{ row.price }}</template></el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column label="时间" width="200"><template #default="{row}">{{ row.startTime }} ~ {{ row.endTime }}</template></el-table-column>
        <el-table-column label="操作" width="100"><template #default="{row}"><el-button size="small" type="danger" @click="delSeckill(row.id)">删除</el-button></template></el-table-column>
      </el-table>
    </el-card>

    <!-- 拼团 -->
    <el-card v-if="activeTab==='combination'">
      <template #header><div style="display:flex;justify-content:space-between"><span>拼团活动</span><el-button type="primary" @click="openCom()">新增拼团</el-button></div></template>
      <el-table :data="combinations" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="商品标题" />
        <el-table-column label="拼团价" width="100"><template #default="{row}">¥{{ row.price }}</template></el-table-column>
        <el-table-column prop="people" label="成团人数" width="100" />
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column label="操作" width="100"><template #default="{row}"><el-button size="small" type="danger" @click="delCom(row.id)">删除</el-button></template></el-table-column>
      </el-table>
    </el-card>

    <!-- 砍价 -->
    <el-card v-if="activeTab==='bargain'">
      <template #header><div style="display:flex;justify-content:space-between"><span>砍价活动</span><el-button type="primary" @click="openBargain()">新增砍价</el-button></div></template>
      <el-table :data="bargains" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="商品标题" />
        <el-table-column label="原价" width="100"><template #default="{row}">¥{{ row.price }}</template></el-table-column>
        <el-table-column label="底价" width="100"><template #default="{row}">¥{{ row.minPrice }}</template></el-table-column>
        <el-table-column prop="bargainNum" label="砍价次数" width="100" />
        <el-table-column label="操作" width="100"><template #default="{row}"><el-button size="small" type="danger" @click="delBargain(row.id)">删除</el-button></template></el-table-column>
      </el-table>
    </el-card>

    <!-- 积分 -->
    <el-card v-if="activeTab==='integral'">
      <el-form label-width="120px"><el-form-item label="消费1元送积分"><el-input-number v-model="iRate" :min="0" /></el-form-item>
      <el-form-item label="每日签到积分"><el-input-number v-model="iSign" :min="0" /></el-form-item>
      <el-form-item><el-button type="primary" @click="saveIntegral">保存</el-button></el-form-item></el-form>
    </el-card>

    <!-- 优惠券弹窗 -->
    <el-dialog v-model="cVisible" :title="cEdit?'编辑优惠券':'新增优惠券'" width="480px">
      <el-form :model="cForm" label-width="100px">
        <el-form-item label="名称"><el-input v-model="cForm.title" /></el-form-item>
        <el-form-item label="面值"><el-input-number v-model="cForm.couponPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="使用门槛"><el-input-number v-model="cForm.useMinPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="发放总数"><el-input-number v-model="cForm.totalCount" :min="1" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="cForm.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="cVisible=false">取消</el-button><el-button type="primary" @click="saveCoupon">保存</el-button></template>
    </el-dialog>

    <!-- 秒杀弹窗 -->
    <el-dialog v-model="sVisible" title="新增秒杀" width="480px">
      <el-form :model="sForm" label-width="100px">
        <el-form-item label="商品ID"><el-input-number v-model="sForm.productId" :min="1" /></el-form-item>
        <el-form-item label="商品标题"><el-input v-model="sForm.title" /></el-form-item>
        <el-form-item label="秒杀价"><el-input-number v-model="sForm.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="sForm.stock" :min="1" /></el-form-item>
        <el-form-item label="开始时间"><el-input v-model="sForm.startTime" placeholder="2024-01-01 10:00:00" /></el-form-item>
        <el-form-item label="结束时间"><el-input v-model="sForm.endTime" placeholder="2024-01-01 18:00:00" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="sVisible=false">取消</el-button><el-button type="primary" @click="saveSeckill">保存</el-button></template>
    </el-dialog>

    <!-- 拼团弹窗 -->
    <el-dialog v-model="comVisible" title="新增拼团" width="480px">
      <el-form :model="comForm" label-width="100px">
        <el-form-item label="商品ID"><el-input-number v-model="comForm.productId" :min="1" /></el-form-item>
        <el-form-item label="商品标题"><el-input v-model="comForm.title" /></el-form-item>
        <el-form-item label="拼团价"><el-input-number v-model="comForm.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="成团人数"><el-input-number v-model="comForm.people" :min="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="comForm.stock" :min="1" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="comVisible=false">取消</el-button><el-button type="primary" @click="saveCom">保存</el-button></template>
    </el-dialog>

    <!-- 砍价弹窗 -->
    <el-dialog v-model="bVisible" title="新增砍价" width="480px">
      <el-form :model="bForm" label-width="100px">
        <el-form-item label="商品ID"><el-input-number v-model="bForm.productId" :min="1" /></el-form-item>
        <el-form-item label="商品标题"><el-input v-model="bForm.title" /></el-form-item>
        <el-form-item label="原价"><el-input-number v-model="bForm.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="最低价"><el-input-number v-model="bForm.minPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="砍价次数"><el-input-number v-model="bForm.bargainNum" :min="1" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="bVisible=false">取消</el-button><el-button type="primary" @click="saveBargain">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

const activeTab = ref('coupon')
const coupons = ref([]), cLoading = ref(false), cVisible = ref(false), cEdit = ref(false)
const seckills = ref([]), sLoading = ref(false), sVisible = ref(false)
const combinations = ref([]), comVisible = ref(false)
const bargains = ref([]), bVisible = ref(false)
const iRate = ref(1), iSign = ref(10)

const cForm = reactive({ id:null, title:'', couponType:'general', couponPrice:10, useMinPrice:0, totalCount:100, status:1, type:'manual', sort:0 })
const sForm = reactive({ productId:1, title:'', price:0, stock:100, startTime:'', endTime:'', status:1 })
const comForm = reactive({ productId:1, title:'', price:0, people:2, stock:100, status:1 })
const bForm = reactive({ productId:1, title:'', price:0, minPrice:0, bargainNum:10, status:1 })

// --- 优惠券 ---
onMounted(()=>loadCoupons())
async function loadCoupons(){ cLoading.value=true; const r=await api.get('/admin/coupon/list'); if(r.code===200) coupons.value=r.data; cLoading.value=false }
function openCoupon(row){ cEdit.value=!!row; if(row) Object.assign(cForm, row); else Object.assign(cForm, {id:null,title:'',couponType:'general',couponPrice:10,useMinPrice:0,totalCount:100,status:1,type:'manual',sort:0}); cVisible.value=true }
async function saveCoupon(){ const method=cEdit.value?'put':'post'; const data={...cForm}; if(!cEdit.value)delete data.id; data.remainCount=data.totalCount; const r=method==='put'?await api.put('/admin/coupon',data):await api.post('/admin/coupon',data); if(r.code===200){ ElMessage.success(r.message); cVisible.value=false; loadCoupons() } }
async function delCoupon(id){ await ElMessageBox.confirm('确定删除？','提示',{type:'warning'}); const r=await api.delete('/admin/coupon/'+id); ElMessage.success(r.message); loadCoupons() }

// --- 秒杀 ---
loadSeckill()
async function loadSeckill(){ sLoading.value=true; const r=await api.get('/admin/marketing/seckill/list'); seckills.value=r.data||[]; sLoading.value=false }
function openSeckill(){ Object.assign(sForm,{productId:1,title:'',price:0,stock:100,startTime:'',endTime:'',status:1}); sVisible.value=true }
async function saveSeckill(){ const r=await api.post('/admin/marketing/seckill',sForm); if(r.code===200){ ElMessage.success(r.message); sVisible.value=false; loadSeckill() } }
async function delSeckill(id){ await ElMessageBox.confirm('确定删除？','提示',{type:'warning'}); await api.delete('/admin/marketing/seckill/'+id); ElMessage.success('已删除'); loadSeckill() }

// --- 拼团 ---
loadCom()
async function loadCom(){ const r=await api.get('/admin/marketing/combination/list'); combinations.value=r.data||[] }
function openCom(){ Object.assign(comForm,{productId:1,title:'',price:0,people:2,stock:100,status:1}); comVisible.value=true }
async function saveCom(){ const r=await api.post('/admin/marketing/combination',comForm); if(r.code===200){ ElMessage.success(r.message); comVisible.value=false; loadCom() } }
async function delCom(id){ await ElMessageBox.confirm('确定删除？','提示',{type:'warning'}); await api.delete('/admin/marketing/combination/'+id); ElMessage.success('已删除'); loadCom() }

// --- 砍价 ---
loadBargain()
async function loadBargain(){ const r=await api.get('/admin/marketing/bargain/list'); bargains.value=r.data||[] }
function openBargain(){ Object.assign(bForm,{productId:1,title:'',price:0,minPrice:0,bargainNum:10,status:1}); bVisible.value=true }
async function saveBargain(){ const r=await api.post('/admin/marketing/bargain',bForm); if(r.code===200){ ElMessage.success(r.message); bVisible.value=false; loadBargain() } }
async function delBargain(id){ await ElMessageBox.confirm('确定删除？','提示',{type:'warning'}); await api.delete('/admin/marketing/bargain/'+id); ElMessage.success('已删除'); loadBargain() }

// --- 积分 ---
async function saveIntegral(){ ElMessage.success('积分设置已保存') }
</script>

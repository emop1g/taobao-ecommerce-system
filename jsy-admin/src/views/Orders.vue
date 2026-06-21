<template>
  <div>
    <el-card>
      <template #header><span>订单管理</span></template>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="orderId" label="订单号" width="200" />
        <el-table-column prop="uid" label="用户ID" width="80" />
        <el-table-column label="金额" width="120"><template #default="{row}">¥{{ row.payPrice || row.totalPrice }}</template></el-table-column>
        <el-table-column prop="paid" label="支付" width="80"><template #default="{row}"><el-tag :type="row.paid===1?'success':'warning'">{{ row.paid===1?'已支付':'未支付' }}</el-tag></template></el-table-column>
        <el-table-column label="状态" width="100"><template #default="{row}"><el-tag>{{ statusMap[row.status]||row.status }}</el-tag></template></el-table-column>
        <el-table-column prop="deliveryId" label="快递单号" width="140" />
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column label="操作" width="180">
          <template #default="{row}">
            <el-button v-if="row.status===1" size="small" type="primary" @click="openDeliver(row.orderId)">发货</el-button>
            <el-button v-if="row.status===1" size="small" type="danger" @click="refund(row.orderId)">退款</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="page" :total="total" :page-size="10" layout="total,prev,pager,next" @current-change="load" style="margin-top:16px;justify-content:flex-end" />
    </el-card>
    <el-dialog v-model="deliverVisible" title="发货" width="400px">
      <el-form><el-form-item label="快递公司"><el-select v-model="deliverForm.name"><el-option v-for="e in exprs" :key="e" :value="e" :label="e" /></el-select></el-form-item>
      <el-form-item label="快递单号"><el-input v-model="deliverForm.id" /></el-form-item></el-form>
      <template #footer><el-button @click="deliverVisible=false">取消</el-button><el-button type="primary" @click="doDeliver">确认发货</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'
const list=ref([]),loading=ref(false),page=ref(1),total=ref(0),deliverVisible=ref(false)
const deliverForm=ref({name:'顺丰速运',id:'',orderId:''})
const exprs=['顺丰速运','圆通快递','中通快递','韵达快递','申通快递']
const statusMap={0:'待付款',1:'待发货',2:'待收货',3:'待评价',4:'已完成',5:'已退款'}
onMounted(load)
function load(){loading.value=true;api.get('/admin/order/list',{params:{page:page.value}}).then(r=>{if(r.code===200){list.value=r.data;total.value=r.total}}).finally(()=>loading.value=false)}
function openDeliver(orderId){deliverForm.value.orderId=orderId;deliverForm.value.id='';deliverVisible.value=true}
async function doDeliver(){const r=await api.post('/admin/order/deliver',{orderId:deliverForm.value.orderId,deliveryId:deliverForm.value.id,deliveryName:deliverForm.value.name});ElMessage.success(r.message);deliverVisible.value=false;load()}
async function refund(orderId){const r=await api.post('/admin/order/refund',{orderId});ElMessage.success(r.message);load()}
</script>

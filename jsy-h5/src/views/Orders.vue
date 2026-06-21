<template>
  <div class="page">
    <van-nav-bar title="我的订单" fixed placeholder>
      <template #left><van-icon name="arrow-left" size="20" @click="$router.back()" /><van-icon name="wap-home-o" size="20" style="margin-left:14px" @click="$router.push('/')" /></template>
    </van-nav-bar>
    <van-tabs v-model:active="activeTab" @change="load">
      <van-tab title="全部" name="" />
      <van-tab title="待付款" name="0" />
      <van-tab title="待发货" name="1" />
      <van-tab title="待收货" name="2" />
      <van-tab title="已完成" name="4" />
    </van-tabs>
    <van-empty v-if="!orders.length && !loading" description="暂无订单"><van-button type="danger" to="/">去逛逛</van-button></van-empty>

    <div v-for="o in orders" :key="o.orderId" class="order-card">
      <div class="o-header"><span>订单号：{{ o.orderId }}</span><span :style="{color:statusColor[o.status]}">{{ statusMap[o.status] }}</span></div>
      <div class="o-body">
        <div class="o-row"><span class="o-label">收货人</span><span class="o-val">{{ o.realName }} {{ o.userPhone }}</span></div>
        <div class="o-row"><span class="o-label">地址</span><span class="o-val">{{ o.userAddress }}</span></div>
        <div class="o-row"><span class="o-label">金额</span><span class="o-val o-price">¥{{ (o.payPrice||o.totalPrice||0).toFixed(2) }}</span></div>
        <div class="o-row"><span class="o-label">时间</span><span class="o-val">{{ (o.createTime||'').substring(0,16) }}</span></div>
        <div class="o-row" v-if="o.deliveryId"><span class="o-label">快递</span><span class="o-val">{{ o.deliveryName }} {{ o.deliveryId }}</span></div>
      </div>
      <div class="o-actions">
        <van-button v-if="o.status==0" type="danger" size="small" round @click="payOrder(o)">去支付</van-button>
        <van-button v-if="o.status==2" type="primary" size="small" round @click="confirmOrder(o)">确认收货</van-button>
        <span v-if="o.status==1" style="color:#999;font-size:12px">等待卖家发货</span>
        <span v-if="o.status==4" style="color:#27ae60;font-size:12px">交易完成</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { showToast } from 'vant'
import api from '../api'
const orders = ref([]), loading = ref(false), activeTab = ref('')
const uid = parseInt(localStorage.getItem('uid')) || 1
const statusMap = { 0:'待付款', 1:'待发货', 2:'待收货', 3:'待评价', 4:'已完成', 5:'已退款' }
const statusColor = { 0:'#f39c12', 1:'#3498db', 2:'#2ecc71', 3:'#9b59b6', 4:'#27ae60', 5:'#e74c3c' }

onMounted(() => load())
async function load() {
  loading.value = true
  const r = await api.get('/h5/order/my/' + uid)
  if (r.code === 200) {
    let list = r.data || []
    if (activeTab.value !== '') list = list.filter(o => o.status == activeTab.value)
    list.sort((a,b) => (b.id||0) - (a.id||0))
    orders.value = list
  }
  loading.value = false
}

async function payOrder(o) {
  const r = await api.post('/h5/order/pay', { orderId: o.orderId })
  if (r.code === 200) { showToast('支付成功！等待卖家发货'); load() }
  else showToast(r.message)
}

async function confirmOrder(o) {
  const r = await api.post('/h5/order/confirm', { orderId: o.orderId })
  if (r.code === 200) { showToast('已确认收货'); load() }
  else showToast(r.message)
}
</script>

<style scoped>
.page { background: #f5f6fa; min-height: 100vh; padding-bottom: 20px; }
.order-card { background: #fff; margin: 10px 12px; border-radius: 12px; overflow: hidden; }
.o-header { display: flex; justify-content: space-between; padding: 12px 14px; font-size: 13px; border-bottom: 1px solid #f5f5f5; background: #fafafa; }
.o-body { padding: 8px 14px; }
.o-row { display: flex; gap: 10px; padding: 4px 0; font-size: 13px; }
.o-label { color: #999; min-width: 50px; }
.o-val { color: #333; flex: 1; }
.o-price { color: #ee5a24; font-weight: 700; font-size: 15px; }
.o-actions { padding: 8px 14px 14px; display: flex; gap: 10px; justify-content: flex-end; border-top: 1px solid #f5f5f5; }
</style>

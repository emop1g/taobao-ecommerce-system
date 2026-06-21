<template>
  <view class="page">
    <view class="tabs-wrap">
      <scroll-view scroll-x class="tabs">
        <text v-for="t in tabs" :key="t.value" class="tab" :class="{ active: activeTab === t.value }" @tap="switchTab(t.value)">{{ t.label }}</text>
      </scroll-view>
    </view>

    <view v-if="!orders.length && !loading" class="empty-wrap">
      <text class="empty-icon">📋</text>
      <text class="empty-text">暂无订单</text>
      <button class="empty-btn" @tap="goHome">去逛逛</button>
    </view>

    <view v-for="o in orders" :key="o.orderId" class="order-card">
      <view class="o-header">
        <text class="o-order-id">订单号：{{ o.orderId }}</text>
        <text :style="{ color: statusColor[o.status] }" class="o-status">{{ statusMap[o.status] }}</text>
      </view>
      <view class="o-body">
        <view class="o-row">
          <text class="o-label">收货人</text>
          <text class="o-val">{{ o.realName }} {{ o.userPhone }}</text>
        </view>
        <view class="o-row">
          <text class="o-label">地址</text>
          <text class="o-val">{{ o.userAddress }}</text>
        </view>
        <view class="o-row">
          <text class="o-label">金额</text>
          <text class="o-val o-price">¥{{ (o.payPrice || o.totalPrice || 0).toFixed(2) }}</text>
        </view>
        <view class="o-row">
          <text class="o-label">时间</text>
          <text class="o-val">{{ (o.createTime || '').substring(0, 16) }}</text>
        </view>
        <view class="o-row" v-if="o.deliveryId">
          <text class="o-label">快递</text>
          <text class="o-val">{{ o.deliveryName }} {{ o.deliveryId }}</text>
        </view>
      </view>
      <view class="o-actions">
        <!-- #ifdef MP-WEIXIN -->
        <button v-if="o.status == 0" class="btn btn-danger" size="mini" @tap="payOrder(o)">去支付</button>
        <!-- #endif -->
        <!-- #ifndef MP-WEIXIN -->
        <button v-if="o.status == 0" class="btn btn-danger" size="mini" @tap="payOrder(o)">去支付</button>
        <!-- #endif -->
        <button v-if="o.status == 2" class="btn btn-primary" size="mini" @tap="confirmOrder(o)">确认收货</button>
        <text v-if="o.status == 1" class="o-tip">等待卖家发货</text>
        <text v-if="o.status == 4" class="o-tip done">交易完成</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getOrders, payOrder as payOrderAPI, confirmReceive, prepayOrder } from '@/api/index'

const orders = ref([])
const loading = ref(false)
const activeTab = ref('')
const tabs = [
  { label: '全部', value: '' },
  { label: '待付款', value: '0' },
  { label: '待发货', value: '1' },
  { label: '待收货', value: '2' },
  { label: '已完成', value: '4' }
]
const statusMap = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '待评价', 4: '已完成', 5: '已退款' }
const statusColor = { 0: '#f39c12', 1: '#3498db', 2: '#2ecc71', 3: '#9b59b6', 4: '#27ae60', 5: '#e74c3c' }

function getUid() {
  return parseInt(uni.getStorageSync('uid')) || 1
}

onLoad(() => load())

async function load() {
  loading.value = true
  try {
    const r = await getOrders(getUid())
    if (r.code === 200) {
      let list = r.data || []
      if (activeTab.value !== '') list = list.filter(o => o.status == activeTab.value)
      list.sort((a, b) => (b.id || 0) - (a.id || 0))
      orders.value = list
    }
  } catch (e) {}
  loading.value = false
}

function switchTab(tab) {
  activeTab.value = tab
  load()
}

async function payOrder(o) {
  // #ifdef MP-WEIXIN
  try {
    // 先获取预支付信息
    const pr = await prepayOrder({ orderId: o.orderId, payType: 'wechat' })
    if (pr.code === 200 && pr.data && pr.data.payParams) {
      // 调用微信支付
      uni.requestPayment({
        timeStamp: pr.data.payParams.timeStamp,
        nonceStr: pr.data.payParams.nonceStr,
        package: pr.data.payParams.package,
        signType: pr.data.payParams.signType || 'RSA',
        paySign: pr.data.payParams.paySign,
        success() {
          // 支付成功后调用后端确认
          payOrderAPI({ orderId: o.orderId }).then(r => {
            if (r.code === 200) {
              uni.showToast({ title: '支付成功', icon: 'success' })
              load()
            }
          })
        },
        fail(err) {
          if (err.errMsg && err.errMsg.indexOf('cancel') > -1) {
            uni.showToast({ title: '已取消支付', icon: 'none' })
          } else {
            uni.showToast({ title: '支付失败', icon: 'none' })
          }
        }
      })
    } else {
      // 降级为模拟支付
      const r = await payOrderAPI({ orderId: o.orderId })
      if (r.code === 200) {
        uni.showToast({ title: '支付成功！等待卖家发货', icon: 'success' })
        load()
      } else {
        uni.showToast({ title: r.message, icon: 'none' })
      }
    }
  } catch (e) {
    uni.showToast({ title: '支付失败', icon: 'none' })
  }
  // #endif

  // #ifndef MP-WEIXIN
  const r = await payOrderAPI({ orderId: o.orderId })
  if (r.code === 200) {
    uni.showToast({ title: '支付成功！等待卖家发货', icon: 'success' })
    load()
  } else {
    uni.showToast({ title: r.message, icon: 'none' })
  }
  // #endif
}

async function confirmOrder(o) {
  try {
    const r = await confirmReceive({ orderId: o.orderId })
    if (r.code === 200) {
      uni.showToast({ title: '已确认收货', icon: 'success' })
      load()
    } else {
      uni.showToast({ title: r.message, icon: 'none' })
    }
  } catch (e) {}
}

function goHome() {
  uni.switchTab({ url: '/pages/home/home' })
}
</script>

<style scoped>
.page { background: #f5f6fa; min-height: 100vh; padding-bottom: 40rpx; }
.tabs-wrap { background: #fff; }
.tabs { display: flex; white-space: nowrap; padding: 16rpx 24rpx; }
.tab { display: inline-block; padding: 16rpx 36rpx; font-size: 28rpx; color: #666; flex-shrink: 0; }
.tab.active { color: #ee5a24; font-weight: 600; border-bottom: 4rpx solid #ee5a24; }

.empty-wrap { text-align: center; padding: 200rpx 0; }
.empty-icon { font-size: 120rpx; display: block; }
.empty-text { font-size: 28rpx; color: #999; margin-top: 20rpx; display: block; }
.empty-btn { margin-top: 40rpx; background: #ee5a24; color: #fff; border: none; border-radius: 40rpx; padding: 20rpx 60rpx; font-size: 28rpx; }

.order-card { background: #fff; margin: 20rpx 24rpx; border-radius: 24rpx; overflow: hidden; }
.o-header { display: flex; justify-content: space-between; padding: 24rpx 28rpx; font-size: 26rpx; border-bottom: 1rpx solid #f5f5f5; background: #fafafa; }
.o-status { font-weight: 600; }
.o-body { padding: 16rpx 28rpx; }
.o-row { display: flex; gap: 20rpx; padding: 8rpx 0; font-size: 26rpx; }
.o-label { color: #999; min-width: 100rpx; }
.o-val { color: #333; flex: 1; }
.o-price { color: #ee5a24; font-weight: 700; font-size: 30rpx; }
.o-tip { font-size: 24rpx; color: #999; }
.o-tip.done { color: #27ae60; }

.o-actions { padding: 16rpx 28rpx 28rpx; display: flex; gap: 20rpx; justify-content: flex-end; border-top: 1rpx solid #f5f5f5; }
.btn { color: #fff; border: none; border-radius: 32rpx; font-size: 24rpx; padding: 12rpx 32rpx; }
.btn-danger { background: #ee5a24; }
.btn-primary { background: #3498db; }
</style>

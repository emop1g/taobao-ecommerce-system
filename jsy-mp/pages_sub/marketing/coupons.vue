<template>
  <view class="page">
    <view class="tabs-wrap">
      <view class="tab-item" :class="{ active: activeTab === 0 }" @tap="activeTab = 0">
        <text>领券中心</text>
      </view>
      <view class="tab-item" :class="{ active: activeTab === 1 }" @tap="activeTab = 1">
        <text>我的优惠券</text>
      </view>
    </view>

    <!-- 领券中心 -->
    <view v-if="activeTab === 0">
      <view v-if="!avail.length" class="empty-text">暂无可领优惠券</view>
      <view v-for="c in avail" :key="c.id" class="coupon-card">
        <view class="c-left">
          <text class="c-sym">¥</text>
          <text class="c-amt">{{ c.couponPrice }}</text>
        </view>
        <view class="c-mid">
          <text class="c-title">{{ c.title || '优惠券' }}</text>
          <text class="c-cond">满{{ c.useMinPrice || 0 }}元可用</text>
          <text class="c-stock">剩余 {{ c.remainCount || 0 }} 张</text>
        </view>
        <button class="receive-btn" size="mini" @tap="receive(c.id)">领取</button>
      </view>
    </view>

    <!-- 我的优惠券 -->
    <view v-if="activeTab === 1">
      <view v-if="!mine.length" class="empty-text">暂无优惠券</view>
      <view v-for="m in mine" :key="m.id" class="coupon-card" :class="{ used: m.status !== 0 }">
        <view class="c-left">
          <text class="c-sym">¥</text>
          <text class="c-amt">{{ m.couponPrice }}</text>
        </view>
        <view class="c-mid">
          <text class="c-title">{{ m.title || '优惠券' }}</text>
          <text class="c-cond">满{{ m.useMinPrice || 0 }}元可用</text>
          <text class="c-status">{{ { 0: '未使用', 1: '已使用', 2: '已过期' }[m.status] }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getAvailableCoupons, getMyCoupons, receiveCoupon } from '@/api/index'

const activeTab = ref(0)
const avail = ref([])
const mine = ref([])

function getUid() {
  return parseInt(uni.getStorageSync('uid')) || 1
}

onShow(() => load())

async function load() {
  try {
    const uid = getUid()
    const [a, m] = await Promise.all([
      getAvailableCoupons(uid),
      getMyCoupons(uid)
    ])
    if (a.code === 200) avail.value = a.data || []
    if (m.code === 200) mine.value = m.data || []
  } catch (e) {}
}

async function receive(couponId) {
  try {
    const r = await receiveCoupon({ uid: getUid(), couponId })
    uni.showToast({ title: r.message || '领取结果', icon: r.code === 200 ? 'success' : 'none' })
    if (r.code === 200) load()
  } catch (e) {}
}
</script>

<style scoped>
.page { background: #f5f6fa; min-height: 100vh; }
.tabs-wrap { display: flex; background: #fff; border-bottom: 1rpx solid #f0f0f0; }
.tab-item { flex: 1; text-align: center; padding: 24rpx 0; font-size: 28rpx; color: #666; }
.tab-item.active { color: #ee5a24; font-weight: 600; border-bottom: 4rpx solid #ee5a24; }

.coupon-card { display: flex; align-items: center; gap: 24rpx; margin: 20rpx 24rpx; background: #fff; border-radius: 20rpx; padding: 32rpx; border: 2rpx solid #ffe0e0; }
.coupon-card.used { opacity: 0.5; border-color: #eee; }
.c-left { text-align: center; min-width: 120rpx; color: #ee5a24; }
.c-sym { font-size: 28rpx; }
.c-amt { font-size: 56rpx; font-weight: 800; display: block; }
.c-mid { flex: 1; }
.c-title { font-size: 28rpx; font-weight: 600; color: #333; display: block; }
.c-cond { font-size: 24rpx; color: #999; margin-top: 4rpx; display: block; }
.c-stock { font-size: 22rpx; color: #ee5a24; margin-top: 4rpx; display: block; }
.c-status { font-size: 24rpx; color: #999; margin-top: 4rpx; display: block; }

.receive-btn { background: #ee5a24; color: #fff; border: none; border-radius: 32rpx; font-size: 24rpx; padding: 10rpx 32rpx; flex-shrink: 0; }
.empty-text { text-align: center; padding: 120rpx 0; font-size: 28rpx; color: #999; }
</style>

<template>
  <view class="page">
    <view class="top-card">
      <text class="big">{{ totalPoints || 0 }}</text>
      <text class="label">可用积分</text>
    </view>

    <view class="rules">
      <text class="r-title">💡 积分攻略</text>
      <text class="r-item">· 每日签到可得积分（5分起，连续签到递增）</text>
      <text class="r-item">· 购物消费1元 = 1积分</text>
      <text class="r-item">· 积分可兑换优惠券和商品</text>
    </view>

    <view class="record-group">
      <view class="record-title"><text>积分明细</text></view>
      <view v-for="r in records" :key="r.id" class="record-item">
        <view class="rec-left">
          <text class="rec-title">{{ r.title || '积分变动' }}</text>
          <text class="rec-time">{{ r.signTime || r.createTime || '' }}</text>
        </view>
        <text class="rec-value">+{{ r.number || r.points || 0 }}</text>
      </view>
      <view v-if="!records.length" class="empty-text">暂无积分记录</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getPoints } from '@/api/index'

const totalPoints = ref(0)
const records = ref([])

function getUid() {
  return parseInt(uni.getStorageSync('uid')) || 1
}

onShow(async () => {
  try {
    const r = await getPoints(getUid())
    if (r.code === 200) {
      totalPoints.value = r.data.totalPoints || 0
      records.value = r.data.records || []
    }
  } catch (e) {}
})
</script>

<style scoped>
.page { background: #f5f6fa; min-height: 100vh; }
.top-card { background: linear-gradient(135deg, #f39c12, #fdcb6e); padding: 60rpx 40rpx; color: #fff; text-align: center; margin-bottom: 24rpx; }
.big { font-size: 84rpx; font-weight: 800; display: block; }
.label { font-size: 28rpx; opacity: 0.85; margin-top: 8rpx; display: block; }

.rules { background: #fff; margin: 0 24rpx 24rpx; border-radius: 24rpx; padding: 32rpx; }
.r-title { font-size: 30rpx; font-weight: 600; margin-bottom: 16rpx; display: block; }
.r-item { font-size: 26rpx; color: #666; line-height: 2; display: block; }

.record-group { margin: 0 24rpx 40rpx; background: #fff; border-radius: 24rpx; overflow: hidden; }
.record-title { font-size: 30rpx; font-weight: 600; padding: 28rpx 32rpx; border-bottom: 1rpx solid #f5f5f5; }
.record-item { display: flex; justify-content: space-between; align-items: center; padding: 24rpx 32rpx; border-bottom: 1rpx solid #f5f5f5; }
.rec-title { font-size: 28rpx; color: #333; display: block; }
.rec-time { font-size: 22rpx; color: #999; margin-top: 4rpx; display: block; }
.rec-value { font-size: 30rpx; color: #ee5a24; font-weight: 600; }
.empty-text { text-align: center; padding: 60rpx 0; font-size: 26rpx; color: #999; }
</style>

<template>
  <view class="sign-page">
    <view class="top-card">
      <text class="big-points">{{ totalPoints || 0 }}</text>
      <text class="pts-label">我的积分</text>
      <text class="streak">已连续签到 <text class="streak-num">{{ streak }}</text> 天</text>
    </view>

    <button class="sign-btn" :disabled="todaySigned" :loading="signing" @tap="doSign">
      {{ todaySigned ? '今日已签到 ✓' : '签到领积分' }}
    </button>

    <view class="rules">
      <text class="r-title">📋 签到规则</text>
      <text class="r-item">· 每日签到可得 5 积分</text>
      <text class="r-item">· 连续签到每天额外 +3 积分</text>
      <text class="r-item">· 连续签到 7 天额外 +5 积分</text>
      <text class="r-item">· 签到中断则重新计算</text>
    </view>

    <text class="cal-title">📅 最近签到记录</text>
    <view class="cal-grid">
      <view v-for="d in 30" :key="d" class="cal-day" :class="{ signed: signedDays.has(d) }">
        <text class="cal-num">{{ d }}</text>
        <text class="cal-icon">{{ signedDays.has(d) ? '✓' : '' }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getSignHistory, doSign as doSignAPI, getPoints } from '@/api/index'

const totalPoints = ref(0)
const streak = ref(0)
const todaySigned = ref(false)
const signing = ref(false)
const signedDays = ref(new Set())

function getUid() {
  return parseInt(uni.getStorageSync('uid')) || 1
}

onShow(() => load())

async function load() {
  try {
    const uid = getUid()
    const r = await getSignHistory(uid)
    if (r.code === 200) {
      streak.value = r.data.streak || 0
      todaySigned.value = r.data.todaySigned || false
      signedDays.value = new Set()
      if (r.data.records) {
        r.data.records.forEach(s => {
          if (s.signTime) {
            const day = new Date(s.signTime.replace(/-/g, '/')).getDate()
            signedDays.value.add(day)
          }
        })
      }
    }
    const pr = await getPoints(uid)
    if (pr.code === 200) totalPoints.value = pr.data.totalPoints || 0
  } catch (e) {}
}

async function doSign() {
  signing.value = true
  try {
    const r = await doSignAPI(getUid())
    if (r.code === 200) {
      uni.showToast({ title: '签到成功! +' + r.data.points + '积分', icon: 'success' })
      load()
    } else {
      uni.showToast({ title: r.message, icon: 'none' })
    }
  } catch (e) {}
  signing.value = false
}
</script>

<style scoped>
.sign-page { background: #f5f6fa; min-height: 100vh; padding-bottom: 40rpx; }
.top-card { background: linear-gradient(135deg, #ee5a24, #ff6b6b); padding: 60rpx 40rpx; color: #fff; text-align: center; margin-bottom: 32rpx; }
.big-points { font-size: 84rpx; font-weight: 800; display: block; }
.pts-label { font-size: 28rpx; opacity: 0.85; margin: 8rpx 0; display: block; }
.streak { font-size: 26rpx; margin-top: 16rpx; display: block; }
.streak-num { font-weight: 700; }

.sign-btn { display: block; width: 630rpx; margin: 0 auto; background: linear-gradient(135deg, #ff6b6b, #ee5a24); color: #fff; border: none; border-radius: 44rpx; padding: 24rpx 0; font-size: 32rpx; font-weight: 600; }
.sign-btn[disabled] { background: #ccc; }

.rules { background: #fff; margin: 24rpx; border-radius: 24rpx; padding: 32rpx; }
.r-title { font-size: 30rpx; font-weight: 600; margin-bottom: 16rpx; display: block; }
.r-item { font-size: 26rpx; color: #666; line-height: 2; display: block; }

.cal-title { font-size: 30rpx; font-weight: 600; padding: 24rpx; margin-top: 16rpx; display: block; }
.cal-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 8rpx; padding: 0 24rpx; }
.cal-day { text-align: center; padding: 16rpx 0; border-radius: 16rpx; background: #fff; font-size: 24rpx; }
.cal-day.signed { background: #ee5a24; color: #fff; }
.cal-num { font-weight: 600; display: block; }
.cal-icon { font-size: 20rpx; display: block; }
</style>

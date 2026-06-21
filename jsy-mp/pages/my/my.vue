<template>
  <view class="my">
    <view class="user-bg">
      <view class="user-info" @tap="goLogin">
        <image v-if="user.avatar" :src="user.avatar" class="avatar" mode="aspectFill" />
        <view v-else class="avatar-fb"><text>👤</text></view>
        <view v-if="user.nickname">
          <text class="u-name">{{ user.nickname }}</text>
          <text class="u-phone">{{ user.phone || '' }}</text>
        </view>
        <view v-else>
          <text class="u-name">点击登录</text>
          <text class="u-phone">登录享受更多权益</text>
        </view>
      </view>
    </view>

    <view class="asset-row">
      <view class="asset-item">
        <text class="asset-val">¥{{ user.nowMoney || '0.00' }}</text>
        <text class="asset-label">余额</text>
      </view>
      <view class="asset-item">
        <text class="asset-val">{{ user.integral || 0 }}</text>
        <text class="asset-label">积分</text>
      </view>
      <view class="asset-item">
        <text class="asset-val">0</text>
        <text class="asset-label">优惠券</text>
      </view>
    </view>

    <view class="menu-group">
      <view class="menu-item" @tap="goOrders">
        <text class="menu-icon">📋</text>
        <text class="menu-name">我的订单</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @tap="goAddress">
        <text class="menu-icon">📍</text>
        <text class="menu-name">收货地址</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @tap="goCoupons">
        <text class="menu-icon">🎫</text>
        <text class="menu-name">我的优惠券</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @tap="goPoints">
        <text class="menu-icon">💰</text>
        <text class="menu-name">积分中心</text>
        <text class="menu-arrow">›</text>
      </view>
    </view>

    <view class="menu-group" style="margin-top: 16rpx;">
      <view class="menu-item" @tap="goSign">
        <text class="menu-icon">📅</text>
        <text class="menu-name">每日签到</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item">
        <text class="menu-icon">ℹ️</text>
        <text class="menu-name">关于淘宝宝</text>
        <text class="menu-value">v1.0.0</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { reactive } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getUserInfo } from '../../api/index'

const user = reactive({ nickname: '', phone: '', nowMoney: 0, integral: 0, avatar: '' })

onShow(async () => {
  const uid = parseInt(uni.getStorageSync('uid')) || 1
  try {
    const r = await getUserInfo(uid)
    if (r.code === 200) Object.assign(user, r.data)
  } catch (e) {}
})

function goLogin() {
  if (!user.nickname) {
    uni.navigateTo({ url: '/pages/login/login' })
  }
}

function goOrders() { uni.navigateTo({ url: '/pages_sub/order/orders' }) }
function goAddress() { uni.navigateTo({ url: '/pages_sub/order/address' }) }
function goCoupons() { uni.navigateTo({ url: '/pages_sub/marketing/coupons' }) }
function goPoints() { uni.navigateTo({ url: '/pages_sub/marketing/points' }) }
function goSign() { uni.navigateTo({ url: '/pages_sub/marketing/sign' }) }
</script>

<style scoped>
.my { background: #f5f6fa; min-height: 100vh; padding-bottom: 40rpx; }
.user-bg { background: linear-gradient(135deg, #ee5a24 0%, #ff6b6b 60%, #ff9a76 100%); padding: 60rpx 40rpx 80rpx; }
.user-info { display: flex; align-items: center; gap: 28rpx; }
.avatar { width: 136rpx; height: 136rpx; border-radius: 50%; border: 4rpx solid rgba(255,255,255,0.5); }
.avatar-fb { width: 136rpx; height: 136rpx; background: rgba(255,255,255,0.3); border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 60rpx; }
.u-name { color: #fff; font-size: 36rpx; font-weight: 600; display: block; }
.u-phone { color: rgba(255,255,255,0.85); font-size: 26rpx; margin-top: 4rpx; display: block; }
.asset-row { background: #fff; margin: -32rpx 24rpx 20rpx; border-radius: 24rpx; display: flex; box-shadow: 0 8rpx 24rpx rgba(0,0,0,0.06); position: relative; z-index: 2; }
.asset-item { flex: 1; text-align: center; padding: 32rpx 0; border-right: 1rpx solid #f5f5f5; }
.asset-item:last-child { border: none; }
.asset-val { font-size: 40rpx; font-weight: 700; color: #ee5a24; display: block; }
.asset-label { font-size: 24rpx; color: #999; margin-top: 4rpx; display: block; }
.menu-group { margin: 0 24rpx; background: #fff; border-radius: 24rpx; overflow: hidden; }
.menu-item { display: flex; align-items: center; padding: 32rpx; border-bottom: 1rpx solid #f5f5f5; }
.menu-item:last-child { border-bottom: none; }
.menu-icon { font-size: 36rpx; margin-right: 20rpx; }
.menu-name { flex: 1; font-size: 30rpx; color: #333; }
.menu-arrow { font-size: 32rpx; color: #ccc; }
.menu-value { font-size: 24rpx; color: #999; }
</style>

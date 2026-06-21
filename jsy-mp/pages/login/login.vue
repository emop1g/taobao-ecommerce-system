<template>
  <view class="login-page">
    <view class="logo-area">
      <text class="logo-icon">🛍️</text>
      <text class="logo-name">淘宝宝品质商城</text>
      <text class="logo-sub">品质生活，从这里开始</text>
    </view>

    <!-- H5 登录方式 (手机号登录) -->
    <!-- #ifndef MP-WEIXIN -->
    <view class="form">
      <view class="form-title"><text>手机号登录/注册</text></view>
      <view class="input-row">
        <text class="input-label">📱</text>
        <input v-model="phone" class="input" type="number" maxlength="11" placeholder="请输入11位手机号" />
      </view>
      <button class="login-btn" :disabled="phone.length !== 11" :loading="loading" @tap="quickLogin">
        一键登录 / 注册
      </button>
    </view>
    <!-- #endif -->

    <!-- 微信小程序登录 -->
    <!-- #ifdef MP-WEIXIN -->
    <view class="wx-area">
      <button class="wx-login-btn" open-type="getPhoneNumber" @getphonenumber="wxGetPhoneNumber">
        <text class="wx-icon">💬</text>
        <text>微信手机号一键登录</text>
      </button>
      <view class="wx-tip">
        <text>点击上方按钮授权登录，即表示同意</text>
        <text class="link">《用户协议》</text>
        <text>和</text>
        <text class="link">《隐私政策》</text>
      </view>
    </view>
    <!-- #endif -->
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { loginAPI, wxLoginAPI } from '../../api/index'

const phone = ref('')
const loading = ref(false)

// H5 手机号登录
async function quickLogin() {
  if (phone.value.length !== 11) return
  loading.value = true
  try {
    const r = await loginAPI({ phone: phone.value })
    if (r.code === 200) {
      uni.setStorageSync('uid', r.data.uid)
      if (r.data.token) uni.setStorageSync('token', r.data.token)
      uni.showToast({ title: '登录成功', icon: 'success' })
      setTimeout(() => {
        uni.switchTab({ url: '/pages/my/my' })
      }, 800)
    } else {
      uni.showToast({ title: r.message || '登录失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: '网络错误', icon: 'none' })
  } finally {
    loading.value = false
  }
}

// 微信小程序登录
// #ifdef MP-WEIXIN
async function wxGetPhoneNumber(e) {
  if (!e.detail.code && !e.detail.encryptedData) {
    uni.showToast({ title: '请授权手机号', icon: 'none' })
    return
  }

  loading.value = true
  try {
    // 先获取微信登录 code
    const loginRes = await uni.login()
    if (!loginRes.code) {
      uni.showToast({ title: '微信登录失败', icon: 'none' })
      return
    }

    // 后端接口：用 wxLogin 方法注册/登录
    const r = await wxLoginAPI({
      code: loginRes.code,
      encryptedData: e.detail.encryptedData,
      iv: e.detail.iv
    })
    if (r.code === 200) {
      uni.setStorageSync('uid', r.data.uid)
      if (r.data.token) uni.setStorageSync('token', r.data.token)
      if (r.data.userInfo) uni.setStorageSync('userInfo', JSON.stringify(r.data.userInfo))
      uni.showToast({ title: '登录成功', icon: 'success' })
      setTimeout(() => {
        uni.switchTab({ url: '/pages/my/my' })
      }, 800)
    } else {
      uni.showToast({ title: r.message || '登录失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: '网络错误', icon: 'none' })
  } finally {
    loading.value = false
  }
}
// #endif
</script>

<style scoped>
.login-page { min-height: 100vh; background: linear-gradient(180deg, #ee5a24 0%, #ff6b6b 60%, #f5f6fa 60%); display: flex; flex-direction: column; align-items: center; }
.logo-area { text-align: center; padding-top: 160rpx; padding-bottom: 60rpx; }
.logo-icon { font-size: 120rpx; display: block; }
.logo-name { font-size: 40rpx; font-weight: 800; color: #fff; display: block; margin-top: 20rpx; }
.logo-sub { font-size: 26rpx; color: rgba(255,255,255,0.85); display: block; margin-top: 8rpx; }
.form { width: 630rpx; background: #fff; border-radius: 24rpx; padding: 48rpx 40rpx; box-shadow: 0 8rpx 40rpx rgba(0,0,0,0.08); margin: 20rpx; }
.form-title { font-size: 32rpx; font-weight: 600; color: #333; margin-bottom: 32rpx; text-align: center; }
.input-row { display: flex; align-items: center; border: 2rpx solid #eee; border-radius: 16rpx; padding: 20rpx 24rpx; margin-bottom: 32rpx; }
.input-label { font-size: 36rpx; margin-right: 16rpx; }
.input { flex: 1; font-size: 30rpx; }
.login-btn { width: 100%; background: linear-gradient(135deg, #ff6b6b, #ee5a24); color: #fff; border: none; border-radius: 44rpx; padding: 24rpx 0; font-size: 32rpx; font-weight: 600; }
.login-btn[disabled] { background: #ccc; }

.wx-area { text-align: center; margin-top: 60rpx; width: 630rpx; }
.wx-login-btn { background: #07c160; color: #fff; border: none; border-radius: 44rpx; padding: 24rpx 0; font-size: 32rpx; font-weight: 600; display: flex; align-items: center; justify-content: center; gap: 12rpx; }
.wx-icon { font-size: 36rpx; }
.wx-tip { font-size: 22rpx; color: rgba(255,255,255,0.7); margin-top: 24rpx; line-height: 1.6; }
.wx-tip .link { color: #fff; }
</style>

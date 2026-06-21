<template>
  <view class="detail" v-if="p">
    <image :src="p.image" class="hero-img" mode="aspectFill" />

    <view class="price-card">
      <view class="p-row">
        <text class="p-sym">¥</text>
        <text class="p-num">{{ p.price }}</text>
        <text class="p-ot">¥{{ p.otPrice || p.price }}</text>
        <text v-if="p.isPostage" class="tag-free">包邮</text>
      </view>
      <text class="p-name">{{ p.storeName }}</text>
      <text class="p-sub">{{ p.storeInfo || '品质保证，正品授权' }}</text>
      <view class="p-meta">
        <text>库存{{ p.stock }}件</text><text>·</text><text>已售{{ (p.sales || 0) + (p.ficti || 0) }}件</text>
      </view>
    </view>

    <view class="shop-row"><text class="shop-icon">🏪</text> 淘宝宝官方旗舰店 <text class="shop-tag">品牌</text></view>

    <view class="desc-card">
      <view class="d-title"><text>商品详情</text></view>
      <text class="d-content">{{ p.storeInfo || '正品保障，售后无忧。' }}</text>
    </view>

    <!-- 分享按钮 -->
    <!-- #ifdef MP-WEIXIN -->
    <view class="share-btn" @tap="onShare">
      <text>📤 分享给好友</text>
    </view>
    <!-- #endif -->

    <view class="bottom-bar">
      <view class="b-cart" @tap="goCart">
        <text class="b-cart-icon">🛒</text>
        <text class="b-cart-label">购物车</text>
      </view>
      <button class="b-add" @tap="addCart">加入购物车</button>
      <button class="b-buy" @tap="buyNow">立即购买</button>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getProductDetail, addToCart } from '../../api/index'

const p = ref(null)
let productId = null

onLoad((options) => {
  productId = options.id
  loadDetail()
})

async function loadDetail() {
  try {
    const r = await getProductDetail(productId)
    if (r.code === 200) p.value = r.data
  } catch (e) {}
}

function getUid() {
  return parseInt(uni.getStorageSync('uid')) || 1
}

async function addCart() {
  const uid = getUid()
  try {
    await addToCart({ uid, productId: parseInt(productId), cartNum: 1 })
    uni.showToast({ title: '已加入购物车', icon: 'success' })
  } catch (e) {
    uni.showToast({ title: '加入失败', icon: 'none' })
  }
}

function buyNow() {
  const name = encodeURIComponent(p.value.storeName)
  const image = encodeURIComponent(p.value.image || '')
  uni.navigateTo({
    url: '/pages_sub/order/checkout?buyNow=' + productId + '&qty=1&name=' + name + '&price=' + p.value.price + '&image=' + image
  })
}

function goCart() {
  uni.switchTab({ url: '/pages/cart/cart' })
}

// #ifdef MP-WEIXIN
function onShare() {}
// #endif
</script>

<style scoped>
.detail { background: #f5f6fa; min-height: 100vh; padding-bottom: 120rpx; }
.hero-img { width: 100%; height: 750rpx; display: block; background: #f0f0f0; }
.price-card { background: #fff; margin: 24rpx; border-radius: 24rpx; padding: 32rpx; }
.p-row { display: flex; align-items: baseline; gap: 8rpx; margin-bottom: 16rpx; }
.p-sym { color: #ee5a24; font-size: 32rpx; font-weight: 700; }
.p-num { color: #ee5a24; font-size: 56rpx; font-weight: 800; }
.p-ot { color: #bbb; font-size: 26rpx; text-decoration: line-through; margin-left: 16rpx; }
.tag-free { font-size: 22rpx; color: #ee5a24; background: #fff5f5; padding: 4rpx 16rpx; border-radius: 20rpx; border: 1rpx solid #ffe0e0; margin-left: 12rpx; }
.p-name { font-size: 32rpx; font-weight: 600; color: #222; line-height: 1.5; display: block; }
.p-sub { font-size: 24rpx; color: #999; margin-top: 8rpx; display: block; }
.p-meta { margin-top: 20rpx; font-size: 24rpx; color: #999; display: flex; gap: 12rpx; align-items: center; }
.shop-row { background: #fff; margin: 0 24rpx; border-radius: 24rpx; padding: 28rpx 32rpx; display: flex; align-items: center; gap: 12rpx; font-size: 28rpx; }
.shop-icon { font-size: 36rpx; }
.shop-tag { font-size: 20rpx; background: #ee5a24; color: #fff; padding: 2rpx 12rpx; border-radius: 16rpx; }
.desc-card { background: #fff; margin: 24rpx; border-radius: 24rpx; padding: 32rpx; }
.d-title { font-size: 30rpx; font-weight: 600; color: #222; margin-bottom: 16rpx; border-left: 6rpx solid #ee5a24; padding-left: 16rpx; }
.d-content { font-size: 26rpx; color: #666; line-height: 1.8; display: block; }
.share-btn { margin: 0 24rpx; background: #fff; border-radius: 24rpx; padding: 24rpx; text-align: center; font-size: 28rpx; color: #ee5a24; }

.bottom-bar { position: fixed; bottom: 0; left: 0; right: 0; background: #fff; display: flex; align-items: center; padding: 16rpx 24rpx; padding-bottom: calc(16rpx + env(safe-area-inset-bottom)); box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.06); z-index: 100; }
.b-cart { display: flex; flex-direction: column; align-items: center; padding: 0 24rpx; }
.b-cart-icon { font-size: 36rpx; }
.b-cart-label { font-size: 20rpx; color: #666; }
.b-add { flex: 1; background: linear-gradient(135deg, #f39c12, #e67e22); color: #fff; border: none; border-radius: 40rpx; font-size: 28rpx; padding: 20rpx 0; margin-left: 16rpx; }
.b-buy { flex: 1; background: linear-gradient(135deg, #ff6b6b, #ee5a24); color: #fff; border: none; border-radius: 40rpx; font-size: 28rpx; padding: 20rpx 0; margin-left: 16rpx; }
</style>

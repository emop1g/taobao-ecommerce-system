<template>
  <view class="cart-page">
    <view v-if="!items.length" class="empty-wrap">
      <text class="empty-icon">🛒</text>
      <text class="empty-text">购物车是空的</text>
      <button class="empty-btn" @tap="goHome">去逛逛</button>
    </view>

    <template v-else>
      <view class="cart-toolbar">
        <text class="tb-btn" @tap="toggleAll">{{ allChecked ? '取消全选' : '全选' }}</text>
        <text class="tb-btn tb-del" @tap="batchDel">删除选中</text>
      </view>

      <scroll-view scroll-y class="cart-list">
        <view v-for="item in items" :key="item.id" class="cart-row">
          <view class="check-box" :class="{ checked: item.checked }" @tap="item.checked = !item.checked"></view>
          <image :src="item.image" class="cart-img" mode="aspectFill" />
          <view class="cart-mid">
            <text class="cart-name">{{ item.storeName }}</text>
            <text class="cart-price">¥{{ item.price }}</text>
          </view>
          <view class="cart-qty">
            <view class="qty-btn" :class="{ disabled: item.cartNum <= 1 }" @tap="changeQty(item, -1)">
              <text>−</text>
            </view>
            <text class="qty-num">{{ item.cartNum }}</text>
            <view class="qty-btn" @tap="changeQty(item, 1)">
              <text>+</text>
            </view>
          </view>
          <text class="cart-del" @tap="del(item)">✕</text>
        </view>
      </scroll-view>

      <view class="bottom-bar">
        <view class="bb-left" @tap="toggleAll">
          <view class="check-box" :class="{ checked: allChecked }"></view>
          <text>全选</text>
        </view>
        <text class="bb-del-btn" @tap="batchDel" v-if="items.some(i => i.checked)">批量删除</text>
        <view class="bb-mid">
          <text>合计 </text>
          <text class="bb-price">¥{{ totalPrice.toFixed(2) }}</text>
        </view>
        <button class="bb-btn" :disabled="totalPrice === 0" @tap="checkout">批量结算</button>
      </view>
    </template>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getCartList, updateCartNum, removeCartItem } from '../../api/index'

const items = ref([])

const allChecked = computed(() => items.value.length > 0 && items.value.every(i => i.checked))
const totalPrice = computed(() => items.value.filter(i => i.checked).reduce((s, i) => s + (i.price || 0) * (i.cartNum || 1), 0))

function getUid() {
  return parseInt(uni.getStorageSync('uid')) || 1
}

onShow(() => load())

async function load() {
  try {
    const uid = getUid()
    const r = await getCartList(uid)
    if (r.code === 200) items.value = (r.data || []).map(i => ({ ...i, checked: !!i.checked }))
  } catch (e) {}
}

function toggleAll() {
  const v = !allChecked.value
  items.value.forEach(i => i.checked = v)
}

async function changeQty(item, d) {
  const n = (item.cartNum || 1) + d
  if (n < 1) return
  item.cartNum = n
  try {
    await updateCartNum(item.id, { cartNum: n })
  } catch (e) {}
}

async function del(item) {
  try {
    await removeCartItem(item.id)
    items.value = items.value.filter(i => i.id !== item.id)
    uni.showToast({ title: '已移除', icon: 'success' })
  } catch (e) {}
}

async function batchDel() {
  const checked = items.value.filter(i => i.checked)
  if (!checked.length) {
    uni.showToast({ title: '请先选择商品', icon: 'none' })
    return
  }
  for (const item of checked) {
    try { await removeCartItem(item.id) } catch (e) {}
  }
  uni.showToast({ title: '已删除' + checked.length + '件', icon: 'success' })
  items.value = items.value.filter(i => !i.checked)
}

function checkout() {
  const ids = items.value.filter(i => i.checked).map(i => i.id).join(',')
  if (!ids) {
    uni.showToast({ title: '请选择商品', icon: 'none' })
    return
  }
  uni.navigateTo({ url: '/pages_sub/order/checkout?ids=' + ids })
}

function goHome() {
  uni.switchTab({ url: '/pages/home/home' })
}
</script>

<style scoped>
.cart-page { background: #f5f6fa; min-height: 100vh; padding-bottom: 120rpx; }
.empty-wrap { text-align: center; padding: 200rpx 0; }
.empty-icon { font-size: 120rpx; display: block; }
.empty-text { font-size: 28rpx; color: #999; margin-top: 20rpx; display: block; }
.empty-btn { margin-top: 40rpx; background: #ee5a24; color: #fff; border: none; border-radius: 40rpx; padding: 20rpx 60rpx; font-size: 28rpx; }
.cart-toolbar { display: flex; justify-content: space-between; padding: 20rpx 32rpx; background: #fff; border-bottom: 1rpx solid #f0f0f0; }
.tb-btn { font-size: 26rpx; color: #ee5a24; padding: 8rpx 24rpx; border-radius: 28rpx; border: 1rpx solid #ee5a24; }
.tb-btn.tb-del { background: #ee5a24; color: #fff; }
.cart-list { max-height: calc(100vh - 300rpx); }
.cart-row { background: #fff; margin: 8rpx 0; padding: 24rpx 28rpx; display: flex; align-items: center; gap: 20rpx; }
.check-box { width: 40rpx; height: 40rpx; border: 3rpx solid #ddd; border-radius: 50%; flex-shrink: 0; }
.check-box.checked { background: #ee5a24; border-color: #ee5a24; }
.check-box.checked::after { content: '✓'; color: #fff; font-size: 24rpx; text-align: center; line-height: 40rpx; display: block; }
.cart-img { width: 144rpx; height: 144rpx; border-radius: 16rpx; flex-shrink: 0; background: #f0f0f0; }
.cart-mid { flex: 1; min-width: 0; }
.cart-name { font-size: 28rpx; color: #333; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; font-weight: 500; display: block; }
.cart-price { color: #ee5a24; font-size: 32rpx; font-weight: 700; margin-top: 8rpx; display: block; }
.cart-qty { display: flex; align-items: center; gap: 8rpx; flex-shrink: 0; }
.qty-btn { width: 52rpx; height: 52rpx; border: 1rpx solid #ddd; background: #fff; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 32rpx; }
.qty-btn.disabled { opacity: 0.3; }
.qty-num { font-size: 28rpx; min-width: 48rpx; text-align: center; }
.cart-del { color: #ccc; font-size: 32rpx; padding: 8rpx; flex-shrink: 0; }

.bottom-bar { position: fixed; bottom: 0; left: 0; right: 0; background: #fff; padding: 20rpx 32rpx; display: flex; align-items: center; gap: 16rpx; box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.06); z-index: 100; padding-bottom: calc(20rpx + env(safe-area-inset-bottom)); }
.bb-left { display: flex; align-items: center; gap: 12rpx; font-size: 26rpx; }
.bb-mid { flex: 1; text-align: right; font-size: 26rpx; color: #333; }
.bb-price { color: #ee5a24; font-size: 36rpx; font-weight: 800; }
.bb-btn { background: #ee5a24; color: #fff; border: none; border-radius: 40rpx; font-size: 28rpx; padding: 16rpx 48rpx; margin-left: 16rpx; flex-shrink: 0; }
.bb-btn[disabled] { background: #ccc; }
.bb-del-btn { font-size: 24rpx; color: #ee5a24; white-space: nowrap; }
</style>

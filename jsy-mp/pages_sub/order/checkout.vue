<template>
  <view class="page">
    <view class="addr-group">
      <view class="addr-label"><text>收货地址</text></view>
      <view class="addr-input-wrap">
        <textarea v-model="address" class="addr-input" placeholder="请输入收货地址（省/市/区/详细地址）" :maxlength="200" />
      </view>
    </view>

    <view v-if="isBuyNow" class="item-row">
      <image v-if="buyItem.image" :src="buyItem.image" class="item-img" mode="aspectFill" />
      <view v-else class="item-img-fb"><text>📦</text></view>
      <view class="item-info">
        <text class="item-name">{{ buyItem.name }}</text>
        <text class="item-price">¥{{ buyItem.price }} × {{ buyItem.qty }}</text>
      </view>
    </view>

    <view v-else v-for="item in cartItems" :key="item.id" class="item-row">
      <image :src="item.image" class="item-img" mode="aspectFill" />
      <view class="item-info">
        <text class="item-name">{{ item.storeName }}</text>
        <text class="item-price">¥{{ item.price }} × {{ item.cartNum }}</text>
      </view>
    </view>

    <view class="coupon-section" v-if="coupons.length">
      <view class="coupon-title"><text>🎫 选择优惠券</text></view>
      <view v-for="c in coupons" :key="c.id" class="coupon-row" :class="{ selected: selectedCoupon === c.id }" @tap="selectCoupon(c)">
        <view class="c-left">
          <text class="c-sym">¥</text>
          <text class="c-amt">{{ c.couponPrice }}</text>
        </view>
        <view class="c-mid">
          <text class="c-ctitle">{{ c.title }}</text>
          <text class="c-cond">满{{ c.useMinPrice || 0 }}元可用</text>
        </view>
        <text v-if="selectedCoupon === c.id" class="c-check">✓</text>
      </view>
      <view class="coupon-row" :class="{ selected: selectedCoupon === 0 }" @tap="selectCoupon(null)" v-if="selectedCoupon">
        <text class="c-uncheck">不使用优惠券</text>
      </view>
    </view>

    <view class="total">
      <text v-if="discount > 0" class="total-discount">优惠券抵扣 -¥{{ discount }}</text>
      <view class="total-row">
        <text>应付: </text>
        <text class="total-price">¥{{ finalPrice.toFixed(2) }}</text>
      </view>
    </view>

    <button class="submit-btn" :loading="submitting" @tap="submit">提交订单</button>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getCartList, createOrder, addToCart, getMyCoupons } from '@/api/index'

const address = ref('北京市朝阳区某路100号')
const submitting = ref(false)
const isBuyNow = ref(false)
const buyItem = ref({ id: '', name: '', price: 0, qty: 1, image: '' })
const cartItems = ref([])
const coupons = ref([])
const selectedCoupon = ref(null)
let routeQuery = {}

onLoad((options) => {
  routeQuery = options
  init()
})

async function init() {
  const uid = getUid()

  if (routeQuery.buyNow) {
    isBuyNow.value = true
    buyItem.value = {
      id: routeQuery.buyNow,
      name: decodeURIComponent(routeQuery.name || '商品'),
      price: parseFloat(routeQuery.price) || 0,
      qty: parseInt(routeQuery.qty) || 1,
      image: decodeURIComponent(routeQuery.image || '')
    }
  } else {
    const ids = routeQuery.ids || ''
    try {
      const r = await getCartList(uid)
      if (r.code === 200) cartItems.value = (r.data || []).filter(i => ids.split(',').includes(String(i.id)))
    } catch (e) {}
  }

  try {
    const cr = await getMyCoupons(uid)
    if (cr.code === 200) coupons.value = (cr.data || []).filter(c => c.status === 0)
  } catch (e) {}
}

function getUid() {
  return parseInt(uni.getStorageSync('uid')) || 1
}

const rawTotal = computed(() => {
  if (isBuyNow.value) return buyItem.value.price * buyItem.value.qty
  return cartItems.value.reduce((s, i) => s + (i.price || 0) * (i.cartNum || 1), 0)
})

const selectedCouponData = computed(() => coupons.value.find(c => c.id === selectedCoupon.value))
const discount = computed(() => {
  if (!selectedCouponData.value) return 0
  if (rawTotal.value >= (selectedCouponData.value.useMinPrice || 0)) return selectedCouponData.value.couponPrice || 0
  return 0
})
const finalPrice = computed(() => rawTotal.value - discount.value)

function selectCoupon(c) {
  selectedCoupon.value = c ? c.id : null
}

async function submit() {
  submitting.value = true
  const uid = getUid()
  try {
    let result
    if (isBuyNow.value) {
      await addToCart({ uid, productId: parseInt(buyItem.value.id), cartNum: buyItem.value.qty })
      const cl = await getCartList(uid)
      if (cl.code === 200 && cl.data && cl.data.length > 0) {
        const lastItem = cl.data[cl.data.length - 1]
        result = await createOrder({ uid, cartIds: String(lastItem.id), address: address.value, couponId: selectedCoupon.value || 0 })
      }
    } else {
      result = await createOrder({ uid, cartIds: routeQuery.ids || '', address: address.value, couponId: selectedCoupon.value || 0 })
    }

    if (result && result.code === 200) {
      uni.showToast({ title: '下单成功！', icon: 'success' })
      setTimeout(() => {
        uni.redirectTo({ url: '/pages_sub/order/orders' })
      }, 800)
    } else {
      uni.showToast({ title: result?.message || '下单失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: '下单失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.page { background: #f5f6fa; min-height: 100vh; padding-bottom: 40rpx; }
.addr-group { background: #fff; margin: 20rpx 24rpx; border-radius: 24rpx; padding: 28rpx; }
.addr-label { font-size: 30rpx; font-weight: 600; margin-bottom: 16rpx; }
.addr-input-wrap { border: 1rpx solid #eee; border-radius: 16rpx; padding: 16rpx; }
.addr-input { width: 100%; height: 120rpx; font-size: 26rpx; box-sizing: border-box; }

.item-row { display: flex; align-items: center; gap: 24rpx; padding: 28rpx 32rpx; background: #fff; margin: 12rpx 24rpx; border-radius: 16rpx; }
.item-img { width: 144rpx; height: 144rpx; border-radius: 16rpx; background: #f0f0f0; }
.item-img-fb { width: 144rpx; height: 144rpx; border-radius: 16rpx; background: #f0f0f0; display: flex; align-items: center; justify-content: center; font-size: 60rpx; }
.item-info { flex: 1; }
.item-name { font-size: 28rpx; color: #333; font-weight: 500; display: block; }
.item-price { color: #ee5a24; font-size: 30rpx; font-weight: 600; margin-top: 8rpx; display: block; }

.coupon-section { background: #fff; margin: 16rpx 24rpx; border-radius: 24rpx; padding: 24rpx 32rpx; }
.coupon-title { font-size: 28rpx; font-weight: 600; margin-bottom: 16rpx; }
.coupon-row { display: flex; align-items: center; gap: 20rpx; padding: 20rpx; margin: 12rpx 0; border: 2rpx solid #eee; border-radius: 16rpx; }
.coupon-row.selected { border-color: #ee5a24; background: #fff5f5; }
.c-left { color: #ee5a24; min-width: 100rpx; text-align: center; }
.c-sym { font-size: 24rpx; }
.c-amt { font-size: 44rpx; font-weight: 800; display: block; }
.c-mid { flex: 1; }
.c-ctitle { font-size: 26rpx; font-weight: 600; display: block; }
.c-cond { font-size: 22rpx; color: #999; display: block; }
.c-check { font-size: 36rpx; color: #ee5a24; }
.c-uncheck { text-align: center; flex: 1; font-size: 26rpx; color: #999; }

.total { padding: 40rpx; text-align: center; }
.total-discount { font-size: 24rpx; color: #999; display: block; margin-bottom: 8rpx; }
.total-row { font-size: 32rpx; }
.total-price { color: #ee5a24; font-size: 44rpx; font-weight: 800; }

.submit-btn { display: block; width: 630rpx; margin: 20rpx auto; background: linear-gradient(135deg, #ff6b6b, #ee5a24); color: #fff; border: none; border-radius: 44rpx; padding: 24rpx 0; font-size: 32rpx; font-weight: 600; }
</style>

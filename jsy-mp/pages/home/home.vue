<template>
  <view class="home">
    <view class="top-bar">
      <text class="logo">淘宝宝</text>
      <view class="search-box" @tap="onSearchTap">
        <text class="search-icon">🔍</text>
        <text class="search-placeholder">搜商品</text>
      </view>
    </view>

    <swiper class="banner-wrap" :autoplay="true" :interval="3000" :circular="true" indicator-color="#fff" indicator-active-color="#ee5a24">
      <swiper-item v-for="b in banners" :key="b.t">
        <view class="banner" :style="{background: b.bg}">
          <view><view class="b-t">{{ b.t }}</view><view class="b-s">{{ b.s }}</view></view>
          <text class="b-i">{{ b.i }}</text>
        </view>
      </swiper-item>
    </swiper>

    <view class="cate-nav">
      <view v-for="c in cates" :key="c.name" class="cate-item" @tap="goCategory(c)">
        <view class="cate-icon" :style="{background: c.bg}"><text>{{ c.icon }}</text></view>
        <text class="cate-name">{{ c.name }}</text>
      </view>
    </view>

    <view class="section">
      <view class="s-title"><view class="s-bar"></view><text>为你推荐</text></view>
      <view class="goods-grid">
        <view v-for="p in products" :key="p.id" class="g-card" @tap="goDetail(p.id)">
          <image :src="p.image" class="g-img" mode="aspectFill" lazy-load />
          <view class="g-info">
            <text class="g-name">{{ p.storeName }}</text>
            <text class="g-price">¥{{ p.price }}</text>
          </view>
        </view>
      </view>
    </view>
    <view style="height:60px"></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getRecommend } from '../../api/index'

const products = ref([])
const banners = [
  { t: '品质生活', s: '正品保障 · 假一赔十', i: '🛍️', bg: 'linear-gradient(135deg,#ff6b6b,#ee5a24)' },
  { t: '新人专享', s: '注册即享全场9折', i: '🎁', bg: 'linear-gradient(135deg,#a29bfe,#6c5ce7)' },
  { t: '限时秒杀', s: '每天10点准时开抢', i: '⚡', bg: 'linear-gradient(135deg,#fdcb6e,#e17055)' }
]
const cates = [
  { name: '热门', icon: '🔥', bg: '#fff0f0', special: 'hot' },
  { name: '女装', icon: '👗', bg: '#fff0f5', cateId: 2 },
  { name: '数码', icon: '📱', bg: '#f0f4ff', cateId: 3 },
  { name: '美妆', icon: '💄', bg: '#fdf0f5', cateId: 4 },
  { name: '食品', icon: '🍜', bg: '#fff8f0', cateId: 5 },
  { name: '母婴', icon: '👶', bg: '#f0fff8', cateId: 6 },
  { name: '家居', icon: '🏠', bg: '#f8f5f0', cateId: 7 }
]

onShow(async () => {
  try {
    const r = await getRecommend()
    if (r.code === 200) products.value = r.data || []
  } catch (e) {}
})

function goDetail(id) {
  uni.navigateTo({ url: '/pages/detail/detail?id=' + id })
}

function goCategory(c) {
  if (c.special === 'hot') {
    uni.navigateTo({ url: '/pages/category/category?hot=1&cateName=' + c.name })
  } else {
    uni.navigateTo({ url: '/pages/category/category?cateId=' + c.cateId + '&cateName=' + c.name })
  }
}

function onSearchTap() {
  uni.navigateTo({ url: '/pages/category/category?search=1' })
}
</script>

<style scoped>
.home { background: #f5f6fa; min-height: 100vh; }
.top-bar { background: #fff; display: flex; align-items: center; padding: 16rpx 16rpx 16rpx 28rpx; position: sticky; top: 0; z-index: 100; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.04); }
.top-bar .logo { font-size: 36rpx; font-weight: 800; color: #ee5a24; white-space: nowrap; margin-right: 20rpx; }
.search-box { flex: 1; display: flex; align-items: center; background: #f5f5f5; border-radius: 32rpx; padding: 12rpx 20rpx; }
.search-icon { font-size: 24rpx; margin-right: 8rpx; }
.search-placeholder { font-size: 24rpx; color: #999; }
.banner-wrap { margin: 20rpx 24rpx; border-radius: 24rpx; overflow: hidden; height: 260rpx; }
.banner { height: 260rpx; display: flex; align-items: center; justify-content: space-between; padding: 0 48rpx; color: #fff; }
.b-t { font-size: 42rpx; font-weight: 700; } .b-s { font-size: 26rpx; opacity: 0.9; margin-top: 8rpx; } .b-i { font-size: 96rpx; }
.cate-nav { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20rpx; padding: 28rpx 24rpx; background: #fff; margin: 20rpx 24rpx; border-radius: 24rpx; }
.cate-item { text-align: center; }
.cate-icon { width: 88rpx; height: 88rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 44rpx; margin: 0 auto 10rpx; }
.cate-name { font-size: 24rpx; color: #555; }
.section { padding: 0 24rpx; margin-top: 12rpx; }
.s-title { font-size: 34rpx; font-weight: 700; color: #222; padding: 28rpx 8rpx 20rpx; display: flex; align-items: center; gap: 12rpx; }
.s-bar { width: 8rpx; height: 36rpx; background: #ee5a24; border-radius: 4rpx; }
.goods-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20rpx; }
.g-card { background: #fff; border-radius: 24rpx; overflow: hidden; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.04); }
.g-card:active { transform: scale(0.97); }
.g-img { width: 100%; height: 360rpx; display: block; background: #f0f0f0; }
.g-info { padding: 20rpx 24rpx 24rpx; }
.g-name { font-size: 26rpx; color: #333; font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; display: block; }
.g-price { color: #ee5a24; font-size: 36rpx; font-weight: 800; margin-top: 8rpx; display: block; }
</style>

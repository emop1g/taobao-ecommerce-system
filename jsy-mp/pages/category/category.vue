<template>
  <view class="cate-page">
    <view class="search-row">
      <view class="search-box" @tap="focusSearch">
        <text class="search-icon">🔍</text>
        <text class="search-placeholder">搜索商品</text>
      </view>
      <text class="search-btn" @tap="doSearch">搜索</text>
    </view>

    <scroll-view scroll-x class="cate-tabs">
      <text v-for="(c, i) in tabs" :key="i" class="cate-tab" :class="{ active: activeCate === c.id }" @tap="switchCate(c.id)">{{ c.name }}</text>
    </scroll-view>

    <view class="goods-grid">
      <view v-for="p in products" :key="p.id" class="g-card" @tap="goDetail(p.id)">
        <image :src="p.image" class="g-img" mode="aspectFill" lazy-load />
        <view class="g-info">
          <text class="g-name">{{ p.storeName }}</text>
          <text class="g-price">¥{{ p.price }}</text>
        </view>
      </view>
    </view>

    <view v-if="!products.length && !loading" class="empty-wrap">
      <text class="empty-text">该分类暂无商品</text>
    </view>
    <view style="height:60px"></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getProductList } from '../../api/index'

const products = ref([])
const keyword = ref('')
const initialHot = ref(false)
const activeCate = ref(0)
const loading = ref(false)

const tabs = [
  { id: 0, name: '全部' }, { id: 1, name: '热门' }, { id: 2, name: '女装' },
  { id: 3, name: '数码' }, { id: 4, name: '美妆' }, { id: 5, name: '食品' },
  { id: 6, name: '母婴' }, { id: 7, name: '家居' }
]

onLoad((options) => {
  if (options.keyword) keyword.value = options.keyword
  if (options.cateId) {
    activeCate.value = parseInt(options.cateId)
  } else if (options.hot === '1') {
    activeCate.value = 1
    initialHot.value = true
  }
  load()
})

function switchCate(id) {
  activeCate.value = id
  if (id === 1) initialHot.value = true
  else if (id > 1) initialHot.value = false
  load()
}

async function load() {
  loading.value = true
  const p = { limit: 50 }
  if (keyword.value) p.keyword = keyword.value
  if (initialHot.value || (activeCate.value === 1 && !keyword.value)) {
    p.hot = 1
  } else if (activeCate.value > 0) {
    p.cateId = activeCate.value
  }
  try {
    const r = await getProductList(p)
    if (r.code === 200) products.value = r.data || []
  } catch (e) {}
  loading.value = false
}

function goDetail(id) {
  uni.navigateTo({ url: '/pages/detail/detail?id=' + id })
}

function focusSearch() {}
function doSearch() {}
</script>

<style scoped>
.cate-page { background: #f5f6fa; min-height: 100vh; }
.search-row { display: flex; align-items: center; padding: 16rpx 24rpx; background: #fff; gap: 16rpx; }
.search-box { flex: 1; display: flex; align-items: center; background: #f5f5f5; border-radius: 32rpx; padding: 12rpx 20rpx; }
.search-icon { font-size: 24rpx; margin-right: 8rpx; }
.search-placeholder { font-size: 24rpx; color: #999; }
.search-btn { font-size: 28rpx; color: #ee5a24; white-space: nowrap; }
.cate-tabs { display: flex; white-space: nowrap; padding: 20rpx 24rpx; background: #fff; border-bottom: 1rpx solid #f0f0f0; }
.cate-tab { display: inline-block; padding: 12rpx 32rpx; border-radius: 32rpx; font-size: 26rpx; background: #f5f5f5; color: #666; margin-right: 16rpx; flex-shrink: 0; }
.cate-tab.active { background: #ee5a24; color: #fff; }
.goods-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20rpx; padding: 20rpx 24rpx; }
.g-card { background: #fff; border-radius: 24rpx; overflow: hidden; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.04); }
.g-card:active { transform: scale(0.97); }
.g-img { width: 100%; height: 360rpx; display: block; background: #f0f0f0; }
.g-info { padding: 20rpx 24rpx 24rpx; }
.g-name { font-size: 26rpx; color: #333; font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; display: block; }
.g-price { color: #ee5a24; font-size: 36rpx; font-weight: 800; margin-top: 8rpx; display: block; }
.empty-wrap { text-align: center; padding: 120rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
</style>

<template>
  <div class="detail" v-if="p">
    <van-nav-bar title="商品详情" fixed placeholder>
      <template #left><van-icon name="arrow-left" size="20" @click="$router.back()" /><van-icon name="wap-home-o" size="20" style="margin-left:14px" @click="$router.push('/')" /></template>
    </van-nav-bar>
    <img :src="p.image" class="hero-img" :alt="p.storeName" referrerpolicy="no-referrer" />
    <div class="price-card">
      <div class="p-row"><span class="p-sym">¥</span><span class="p-num">{{ p.price }}</span><span class="p-ot">¥{{ p.otPrice||p.price }}</span><span v-if="p.isPostage" class="tag-free">包邮</span></div>
      <div class="p-name">{{ p.storeName }}</div>
      <div class="p-sub">{{ p.storeInfo || '品质保证，正品授权' }}</div>
      <div class="p-meta"><span>库存{{ p.stock }}件</span><i>·</i><span>已售{{ (p.sales||0)+(p.ficti||0) }}件</span></div>
    </div>
    <div class="shop-row"><span style="font-size:18px">🏪</span> 淘宝宝官方旗舰店 <span class="shop-tag">品牌</span></div>
    <div class="desc-card"><div class="d-title">商品详情</div><div class="d-content">{{ p.storeInfo || '正品保障，售后无忧。' }}</div></div>
    <van-action-bar safe-area-inset-bottom>
      <van-action-bar-icon icon="cart-o" text="购物车" @click="$router.push('/cart')" />
      <van-action-bar-button type="warning" text="加入购物车" @click="addCart" />
      <van-action-bar-button type="danger" text="立即购买" @click="buyNow" />
    </van-action-bar>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import api from '../api'
const route = useRoute(), router = useRouter(), p = ref(null)
onMounted(async () => { const r = await api.get('/h5/product/' + route.params.id); if (r.code === 200) p.value = r.data })
async function addCart() { const uid = parseInt(localStorage.getItem('uid')) || 1; await api.post('/h5/cart/add', { uid, productId: p.value.id, cartNum: 1 }); showToast('已加入购物车') }
function buyNow() { router.push('/checkout?buyNow=' + p.value.id + '&qty=1&name=' + encodeURIComponent(p.value.storeName) + '&price=' + p.value.price + '&image=' + encodeURIComponent(p.value.image||'')) }
</script>

<style scoped>
.detail { background:#f5f6fa; min-height:100vh; padding-bottom:60px; }
.hero-img { width:100%; height:375px; object-fit:cover; display:block; background:#f0f0f0; }
.price-card { background:#fff; margin:12px; border-radius:12px; padding:16px; }
.p-row { display:flex; align-items:baseline; gap:4px; margin-bottom:8px; }
.p-sym { color:#ee5a24; font-size:16px; font-weight:700; }
.p-num { color:#ee5a24; font-size:28px; font-weight:800; }
.p-ot { color:#bbb; font-size:13px; text-decoration:line-through; margin-left:8px; }
.tag-free { font-size:11px; color:#ee5a24; background:#fff5f5; padding:2px 8px; border-radius:10px; border:1px solid #ffe0e0; margin-left:6px; }
.p-name { font-size:16px; font-weight:600; color:#222; line-height:1.5; }
.p-sub { font-size:12px; color:#999; margin-top:4px; }
.p-meta { margin-top:10px; font-size:12px; color:#999; display:flex; gap:6px; align-items:center; }
.p-meta i { color:#ddd; font-style:normal; }
.shop-row { background:#fff; margin:0 12px; border-radius:12px; padding:14px 16px; display:flex; align-items:center; gap:6px; font-size:14px; }
.shop-tag { font-size:10px; background:#ee5a24; color:#fff; padding:1px 6px; border-radius:8px; }
.desc-card { background:#fff; margin:12px; border-radius:12px; padding:16px; }
.d-title { font-size:15px; font-weight:600; color:#222; margin-bottom:8px; border-left:3px solid #ee5a24; padding-left:8px; }
.d-content { font-size:13px; color:#666; line-height:1.8; }
</style>

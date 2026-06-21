<template>
  <div class="home">
    <div class="top-bar"><span class="logo">淘宝宝</span><van-search v-model="keyword" shape="round" background="transparent" placeholder="搜商品" @search="onSearch" /></div>
    <van-swipe class="banner-wrap" :autoplay="3000" indicator-color="#fff">
      <van-swipe-item v-for="b in banners" :key="b.t"><div class="banner" :style="{background:b.bg}"><div><div class="b-t">{{ b.t }}</div><div class="b-s">{{ b.s }}</div></div><div class="b-i">{{ b.i }}</div></div></van-swipe-item>
    </van-swipe>
    <div class="cate-nav">
      <div v-for="c in cates" :key="c.name" class="cate-item" @click="$router.push(c.special ? '/category?hot=1&cateName='+c.name : '/category?cateId='+c.cateId+'&cateName='+c.name)"><div class="cate-icon" :style="{background:c.bg}">{{ c.icon }}</div><div class="cate-name">{{ c.name }}</div></div>
    </div>
    <div class="section"><div class="s-title"><i></i>为你推荐</div>
    <div class="goods-grid">
      <div v-for="p in products" :key="p.id" class="g-card" @click="$router.push('/detail/'+p.id)">
        <img :src="p.image" class="g-img" :alt="p.storeName" referrerpolicy="no-referrer" loading="lazy" />
        <div class="g-info"><div class="g-name">{{ p.storeName }}</div><div class="g-price">¥{{ p.price }}</div></div>
      </div>
    </div></div>
    <div style="height:60px"></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'
const router = useRouter(), products = ref([]), keyword = ref('')
const banners = [
  { t:'品质生活', s:'正品保障 · 假一赔十', i:'🛍️', bg:'linear-gradient(135deg,#ff6b6b,#ee5a24)' },
  { t:'新人专享', s:'注册即享全场9折', i:'🎁', bg:'linear-gradient(135deg,#a29bfe,#6c5ce7)' },
  { t:'限时秒杀', s:'每天10点准时开抢', i:'⚡', bg:'linear-gradient(135deg,#fdcb6e,#e17055)' },
]
const cates = [{ name:'热门', icon:'🔥', bg:'#fff0f0', special:'hot' },{ name:'女装', icon:'👗', bg:'#fff0f5', cateId:2 },{ name:'数码', icon:'📱', bg:'#f0f4ff', cateId:3 },{ name:'美妆', icon:'💄', bg:'#fdf0f5', cateId:4 },{ name:'食品', icon:'🍜', bg:'#fff8f0', cateId:5 },{ name:'母婴', icon:'👶', bg:'#f0fff8', cateId:6 },{ name:'家居', icon:'🏠', bg:'#f8f5f0', cateId:7 }]
onMounted(async () => { const r = await api.get('/h5/product/recommend'); if (r.code===200) products.value = r.data || [] })
function onSearch() { if (keyword.value) router.push('/category?keyword='+encodeURIComponent(keyword.value)) }
</script>

<style scoped>
.home { background:#f5f6fa; min-height:100vh; }
.top-bar { background:#fff; display:flex; align-items:center; padding:4px 8px 4px 14px; position:sticky; top:0; z-index:100; box-shadow:0 1px 4px rgba(0,0,0,0.04); }
.top-bar .logo { font-size:18px; font-weight:800; color:#ee5a24; white-space:nowrap; }
.banner-wrap { margin:10px 12px; border-radius:12px; overflow:hidden; }
.banner { height:130px; display:flex; align-items:center; justify-content:space-between; padding:0 24px; color:#fff; }
.b-t { font-size:21px; font-weight:700; } .b-s { font-size:13px; opacity:0.9; margin-top:4px; } .b-i { font-size:48px; }
.cate-nav { display:grid; grid-template-columns:repeat(4,1fr); gap:10px; padding:14px 12px; background:#fff; margin:10px 12px; border-radius:12px; }
.cate-item { text-align:center; cursor:pointer; }
.cate-icon { width:44px; height:44px; border-radius:50%; display:flex; align-items:center; justify-content:center; font-size:22px; margin:0 auto 5px; }
.cate-name { font-size:12px; color:#555; }
.section { padding:0 12px; margin-top:6px; }
.s-title { font-size:17px; font-weight:700; color:#222; padding:14px 4px 10px; display:flex; align-items:center; gap:6px; }
.s-title i { width:4px; height:18px; background:#ee5a24; border-radius:2px; display:inline-block; }
.goods-grid { display:grid; grid-template-columns:1fr 1fr; gap:10px; }
.g-card { background:#fff; border-radius:12px; overflow:hidden; cursor:pointer; box-shadow:0 2px 10px rgba(0,0,0,0.04); transition:transform 0.15s; }
.g-card:active { transform:scale(0.97); }
.g-img { width:100%; height:180px; object-fit:cover; display:block; background:#f0f0f0; }
.g-info { padding:10px 12px 12px; }
.g-name { font-size:13px; color:#333; font-weight:500; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
.g-price { color:#ee5a24; font-size:18px; font-weight:800; margin-top:4px; }
</style>

<template>
  <div class="cate-page">
    <van-search v-model="keyword" shape="round" placeholder="搜索商品" @search="load" show-action @clear="load"><template #action><div @click="load">搜索</div></template></van-search>
    <div class="cate-tabs"><span v-for="(c,i) in tabs" :key="i" class="cate-tab" :class="{active:activeCate===c.id}" @click="switchCate(c.id)">{{ c.name }}</span></div>
    <div class="goods-grid">
      <div v-for="p in products" :key="p.id" class="g-card" @click="$router.push('/detail/'+p.id)">
        <img :src="p.image" class="g-img" :alt="p.storeName" referrerpolicy="no-referrer" loading="lazy" />
        <div class="g-info"><div class="g-name">{{ p.storeName }}</div><div class="g-price">¥{{ p.price }}</div></div>
      </div>
    </div>
    <van-empty v-if="!products.length" description="该分类暂无商品" /><div style="height:60px"></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '../api'
const route = useRoute()
const products = ref([]), keyword = ref(route.query.keyword || '')
const initialHot = ref(route.query.hot === '1')
const activeCate = ref(initialHot.value ? 1 : (parseInt(route.query.cateId) || 0))
const tabs = [{ id:0,name:'全部' },{ id:1,name:'热门' },{ id:2,name:'女装' },{ id:3,name:'数码' },{ id:4,name:'美妆' },{ id:5,name:'食品' },{ id:6,name:'母婴' },{ id:7,name:'家居' }]
function switchCate(id) { activeCate.value = id; initialHot.value = id === 1 && !route.query.cateId; load() }
async function load() { const p = { limit:50 }; if(keyword.value) p.keyword=keyword.value; if(initialHot.value || activeCate.value === 1 && !keyword.value && !route.query.cateId) { p.hot = 1 } else if(activeCate.value > 0) { p.cateId = activeCate.value }; const r = await api.get('/h5/product/list',{params:p}); if(r.code===200) products.value=r.data||[] }
onMounted(load)
</script>

<style scoped>
.cate-page { background:#f5f6fa; min-height:100vh; }
.cate-tabs { display:flex; flex-wrap:wrap; gap:8px; padding:10px 12px; background:#fff; border-bottom:1px solid #f0f0f0; }
.cate-tab { padding:6px 16px; border-radius:16px; font-size:13px; background:#f5f5f5; color:#666; cursor:pointer; }
.cate-tab.active { background:#ee5a24; color:#fff; }
.goods-grid { display:grid; grid-template-columns:1fr 1fr; gap:10px; padding:10px 12px; }
.g-card { background:#fff; border-radius:12px; overflow:hidden; cursor:pointer; box-shadow:0 2px 10px rgba(0,0,0,0.04); }
.g-card:active { transform:scale(0.97); }
.g-img { width:100%; height:180px; object-fit:cover; display:block; background:#f0f0f0; }
.g-info { padding:10px 12px 12px; }
.g-name { font-size:13px; color:#333; font-weight:500; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
.g-price { color:#ee5a24; font-size:18px; font-weight:800; margin-top:4px; }
</style>

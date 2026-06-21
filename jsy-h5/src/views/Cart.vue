<template>
  <div class="cart-page">
    <div class="header">购物车</div>
    <van-empty v-if="!items.length" description="购物车是空的"><van-button round type="danger" to="/">去逛逛</van-button></van-empty>
    <template v-else>
    <div class="cart-toolbar">
      <span class="tb-btn" @click="toggleAll">{{ allChecked ? '取消全选' : '全选' }}</span>
      <span class="tb-btn tb-del" @click="batchDel">删除选中</span>
    </div>
    <div class="cart-list">
      <div v-for="(item,i) in items" :key="item.id" class="cart-row">
        <div class="check-box" :class="{checked:item.checked}" @click="item.checked=!item.checked;onCheck()"></div>
        <img class="cart-img" :src="item.image" :alt="item.storeName" referrerpolicy="no-referrer" />
        <div class="cart-mid">
          <div class="cart-name">{{ item.storeName }}</div>
          <div class="cart-price">¥{{ item.price }}</div>
        </div>
        <div class="cart-qty">
          <button @click="changeQty(item,-1)" :disabled="item.cartNum<=1">−</button>
          <span>{{ item.cartNum }}</span>
          <button @click="changeQty(item,1)">+</button>
        </div>
        <span class="cart-del" @click="del(item)">✕</span>
      </div>
    </div>
    <div v-if="items.length" class="bottom-bar">
      <div class="bb-left" @click="toggleAll">
        <div class="check-box" :class="{checked:allChecked}"></div><span>全选</span>
      </div>
      <button class="bb-del-btn" @click="batchDel" :disabled="!items.some(i=>i.checked)">批量删除</button>
      <div class="bb-mid">合计 <span class="bb-price">¥{{ totalPrice.toFixed(2) }}</span></div>
      <button class="bb-btn" :disabled="totalPrice===0" @click="checkout">批量结算</button>
    </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import api from '../api'
const router = useRouter(), items = ref([])
const colors = ['#ff6b6b,#ee5a24','#6c5ce7,#a29bfe','#00b894,#55efc4','#0984e3,#74b9ff','#e17055,#fab1a0','#fdcb6e,#e17055','#2d3436,#636e72','#e84393,#fd79a8']
function getCateEmoji(i) { return ['🔥','👗','📱','💄','🍜','👶','🏠','🛍️'][i%8] }

const allChecked = computed(() => items.value.length>0 && items.value.every(i=>i.checked))
const totalPrice = computed(() => items.value.filter(i=>i.checked).reduce((s,i)=>s+(i.price||0)*(i.cartNum||1), 0))
const uid = parseInt(localStorage.getItem('uid'))||1

onMounted(load)
async function load(){try{const r=await api.get('/h5/cart/list/'+uid);if(r.code===200)items.value=(r.data||[]).map(i=>({...i,checked:!!i.checked}))}catch(e){}}

function toggleAll(){const v=!allChecked.value;items.value.forEach(i=>i.checked=v)}
function onCheck(){}
async function changeQty(item,d){const n=(item.cartNum||1)+d;if(n<1)return;item.cartNum=n;try{await api.put('/h5/cart/update/'+item.id,{cartNum:n})}catch(e){}}
async function del(item){try{await api.delete('/h5/cart/remove/'+item.id);items.value=items.value.filter(i=>i.id!==item.id);showToast('已移除')}catch(e){}}
async function batchDel(){
  const checked = items.value.filter(i=>i.checked)
  if (!checked.length) { showToast('请先选择商品'); return }
  for (const item of checked) { try { await api.delete('/h5/cart/remove/'+item.id) } catch(e){} }
  showToast('已删除' + checked.length + '件商品')
  items.value = items.value.filter(i => !i.checked)
}
function checkout(){const ids=items.value.filter(i=>i.checked).map(i=>i.id).join(',');if(!ids){showToast('请选择商品');return};router.push('/checkout?ids='+ids)}
</script>

<style scoped>
.cart-page { background:#f5f6fa; min-height:100vh; padding-bottom:120px; }
.header { background:#fff; text-align:center; padding:14px; font-size:17px; font-weight:600; border-bottom:1px solid #eee; position:sticky; top:0; z-index:9; }
.cart-toolbar { display:flex; justify-content:space-between; padding:10px 16px; background:#fff; border-bottom:1px solid #f0f0f0; }
.tb-btn { font-size:13px; color:#ee5a24; cursor:pointer; padding:4px 12px; border-radius:14px; border:1px solid #ee5a24; }
.tb-btn.tb-del { background:#ee5a24; color:#fff; }
.cart-list { padding:0; }
.cart-row { background:#fff; margin:4px 0; padding:12px 14px; display:flex; align-items:center; gap:10px; }
.check-box { width:20px; height:20px; border:2px solid #ddd; border-radius:50%; flex-shrink:0; cursor:pointer; }
.check-box.checked { background:#ee5a24; border-color:#ee5a24; position:relative; }
.check-box.checked::after { content:'✓'; color:#fff; font-size:12px; position:absolute; top:-1px; left:4px; }
.cart-img { width:72px; height:72px; border-radius:8px; flex-shrink:0; display:flex; align-items:center; justify-content:center; }
.cart-emoji { font-size:32px; filter:drop-shadow(0 2px 4px rgba(0,0,0,0.3)); }
.cart-mid { flex:1; min-width:0; }
.cart-name { font-size:14px; color:#333; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; font-weight:500; }
.cart-price { color:#ee5a24; font-size:16px; font-weight:700; margin-top:4px; }
.cart-qty { display:flex; align-items:center; gap:4px; flex-shrink:0; }
.cart-qty button { width:26px; height:26px; border:1px solid #ddd; background:#fff; border-radius:50%; font-size:16px; cursor:pointer; line-height:24px; text-align:center; padding:0; }
.cart-qty button:disabled { color:#ccc; }
.cart-qty span { font-size:14px; min-width:24px; text-align:center; }
.cart-del { color:#ccc; font-size:16px; cursor:pointer; padding:4px; flex-shrink:0; }
.bottom-bar { position:fixed; bottom:60px; left:50%; transform:translateX(-50%); width:100%; max-width:750px; background:#fff; padding:10px 16px; display:flex; align-items:center; gap:10px; box-shadow:0 -2px 10px rgba(0,0,0,0.06); z-index:1000; }
.bb-left { display:flex; align-items:center; gap:6px; font-size:13px; cursor:pointer; }
.bb-mid { flex:1; text-align:right; font-size:13px; color:#333; }
.bb-price { color:#ee5a24; font-size:18px; font-weight:800; }
.bb-del-btn { padding:6px 14px; background:#fff5f5; color:#ee5a24; border:1px solid #ffd0d0; border-radius:16px; font-size:12px; cursor:pointer; }
.bb-del-btn:disabled { opacity:0.4; }
.bb-btn { padding:8px 24px; background:#ee5a24; color:#fff; border:none; border-radius:20px; font-size:14px; cursor:pointer; margin-left:8px; flex-shrink:0; }
.bb-btn:disabled { background:#ccc; }
</style>

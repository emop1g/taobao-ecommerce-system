<template>
  <div>
    <van-nav-bar title="确认订单"><template #left><van-icon name="arrow-left" size="20" @click="$router.back()" /><van-icon name="wap-home-o" size="20" style="margin-left:14px" @click="$router.push('/')" /></template></van-nav-bar>
    <van-cell-group><van-field v-model="address" label="收货地址" placeholder="请输入收货地址" /></van-cell-group>

    <div v-if="isBuyNow" class="item-row"><img :src="buyItem.image" class="item-img" @error="e=>e.target.style.display='none'" /><div class="item-info"><div class="item-name">{{ buyItem.name }}</div><div class="item-price">¥{{ buyItem.price }} × {{ buyItem.qty }}</div></div></div>
    <div v-else v-for="item in cartItems" :key="item.id" class="item-row"><img :src="item.image" class="item-img" /><div class="item-info"><div class="item-name">{{ item.storeName }}</div><div class="item-price">¥{{ item.price }} × {{ item.cartNum }}</div></div></div>

    <!-- 优惠券选择 -->
    <div class="coupon-section" v-if="coupons.length">
      <div class="coupon-title">🎫 选择优惠券</div>
      <div v-for="c in coupons" :key="c.id" class="coupon-row" :class="{selected: selectedCoupon===c.id}" @click="selectCoupon(c)">
        <div class="c-left"><span class="c-sym">¥</span><span class="c-amt">{{ c.couponPrice }}</span></div>
        <div class="c-mid"><div class="c-ctitle">{{ c.title }}</div><div class="c-cond">满{{ c.useMinPrice||0 }}元可用</div></div>
        <van-icon v-if="selectedCoupon===c.id" name="success" color="#ee5a24" size="20" />
      </div>
      <div class="coupon-row" :class="{selected: selectedCoupon===0}" @click="selectCoupon(null)" v-if="selectedCoupon"><div class="c-mid" style="text-align:center;flex:1;color:#999">不使用优惠券</div></div>
    </div>

    <div class="total">
      <div v-if="discount>0" style="font-size:12px;color:#999">优惠券抵扣 -¥{{ discount }}</div>
      <div>应付: <span>¥{{ finalPrice.toFixed(2) }}</span></div>
    </div>
    <van-button type="danger" block round style="margin:20px" :loading="submitting" @click="submit">提交订单</van-button>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import api from '../api'
const route = useRoute(), router = useRouter()
const address = ref('北京市朝阳区某路100号'), submitting = ref(false)
const isBuyNow = ref(!!route.query.buyNow)
const buyItem = ref({ id: '', name: '', price: 0, qty: 1, image: '' })
const cartItems = ref([]), coupons = ref([]), selectedCoupon = ref(null)
const uid = parseInt(localStorage.getItem('uid') || 1)

onMounted(async () => {
  if (isBuyNow.value) {
    buyItem.value = { id: route.query.buyNow, name: route.query.name||'商品', price: parseFloat(route.query.price)||0, qty: parseInt(route.query.qty)||1, image: route.query.image||'' }
  } else {
    const ids = route.query.ids||''
    const r = await api.get('/h5/cart/list/'+uid)
    if (r.code===200) cartItems.value = (r.data||[]).filter(i => ids.split(',').includes(String(i.id)))
  }
  // 加载可用优惠券
  const cr = await api.get('/h5/coupon/my/'+uid)
  if (cr.code===200) coupons.value = (cr.data||[]).filter(c => c.status===0) // 未使用的
})

const rawTotal = computed(() => {
  if (isBuyNow.value) return buyItem.value.price * buyItem.value.qty
  return cartItems.value.reduce((s,i) => s+(i.price||0)*(i.cartNum||1), 0)
})
const selectedCouponData = computed(() => coupons.value.find(c=>c.id===selectedCoupon.value))
const discount = computed(() => {
  if (!selectedCouponData.value) return 0
  if (rawTotal.value >= (selectedCouponData.value.useMinPrice||0)) return selectedCouponData.value.couponPrice||0
  return 0
})
const finalPrice = computed(() => rawTotal.value - discount.value)

function selectCoupon(c) { selectedCoupon.value = c ? c.id : null }

async function submit() {
  submitting.value = true
  try {
    let result
    if (isBuyNow.value) {
      await api.post('/h5/cart/add', { uid, productId: parseInt(buyItem.value.id), cartNum: buyItem.value.qty })
      const cl = await api.get('/h5/cart/list/'+uid)
      if (cl.code===200 && cl.data && cl.data.length>0) {
        const lastItem = cl.data[cl.data.length-1]
        result = await api.post('/h5/order/create', { uid, cartIds: String(lastItem.id), address: address.value, couponId: selectedCoupon.value||0 })
      }
    } else {
      const ids = route.query.ids||''
      result = await api.post('/h5/order/create', { uid, cartIds: ids, address: address.value, couponId: selectedCoupon.value||0 })
    }
    if (result && result.code===200) { showToast('下单成功！'); router.push('/orders') }
    else showToast(result?.message||'下单失败')
  } catch(e) { showToast('下单失败') }
  finally { submitting.value = false }
}
</script>

<style scoped>
.item-row { display:flex; align-items:center; gap:12px; padding:14px 16px; background:#fff; margin:6px 0; }
.item-img { width:72px; height:72px; border-radius:8px; object-fit:cover; background:#f0f0f0; }
.item-info { flex:1; }
.item-name { font-size:14px; color:#333; font-weight:500; }
.item-price { color:#ee5a24; font-size:15px; font-weight:600; margin-top:4px; }
.coupon-section { background:#fff; margin:8px 0; padding:12px 16px; }
.coupon-title { font-size:14px; font-weight:600; margin-bottom:8px; }
.coupon-row { display:flex; align-items:center; gap:10px; padding:10px; margin:6px 0; border:1px solid #eee; border-radius:8px; cursor:pointer; }
.coupon-row.selected { border-color:#ee5a24; background:#fff5f5; }
.c-left { color:#ee5a24; min-width:50px; text-align:center; }
.c-sym { font-size:12px; }
.c-amt { font-size:22px; font-weight:800; }
.c-mid { flex:1; }
.c-ctitle { font-size:13px; font-weight:600; }
.c-cond { font-size:11px; color:#999; }
.total { padding:20px; text-align:center; font-size:16px; line-height:2; }
.total span { color:#ee5a24; font-size:22px; font-weight:800; }
</style>

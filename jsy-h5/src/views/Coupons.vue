<template>
  <div class="page">
    <van-nav-bar title="优惠券" fixed placeholder>
      <template #left><van-icon name="arrow-left" size="20" @click="$router.back()" /><van-icon name="wap-home-o" size="20" style="margin-left:14px" @click="$router.push('/')" /></template>
    </van-nav-bar>
    <van-tabs>
      <van-tab title="领券中心">
        <div v-if="!avail.length" style="text-align:center;padding:40px;color:#999">暂无可领优惠券</div>
        <div v-for="c in avail" :key="c.id" class="coupon-card">
          <div class="c-left"><span class="c-sym">¥</span><span class="c-amt">{{ c.couponPrice }}</span></div>
          <div class="c-mid"><div class="c-title">{{ c.title }}</div><div class="c-cond">满{{ c.useMinPrice || 0 }}元可用</div><div class="c-stock">剩余 {{ c.remainCount }} 张</div></div>
          <van-button size="small" type="danger" @click="receive(c.id)">领取</van-button>
        </div>
      </van-tab>
      <van-tab title="我的优惠券">
        <div v-if="!mine.length" style="text-align:center;padding:40px;color:#999">暂无优惠券</div>
        <div v-for="m in mine" :key="m.id" class="coupon-card" :class="{used: m.status !== 0}">
          <div class="c-left"><span class="c-sym">¥</span><span class="c-amt">{{ m.couponPrice }}</span></div>
          <div class="c-mid"><div class="c-title">满{{ m.useMinPrice || 0 }}元可用</div><div class="c-cond">{{ {0:'未使用',1:'已使用',2:'已过期'}[m.status] }}</div></div>
        </div>
      </van-tab>
    </van-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { showToast } from 'vant'
import api from '../api'
const uid = parseInt(localStorage.getItem('uid')) || 1
const avail = ref([]), mine = ref([])
onMounted(load)
async function load() {
  const [a, m] = await Promise.all([api.get('/h5/coupon/available/' + uid), api.get('/h5/coupon/my/' + uid)])
  if (a.code === 200) avail.value = a.data || []
  if (m.code === 200) mine.value = m.data || []
}
async function receive(couponId) {
  const r = await api.post('/h5/coupon/receive', { uid: parseInt(uid), couponId })
  showToast(r.message); if (r.code === 200) load()
}
</script>

<style scoped>
.page { background: #f5f6fa; min-height: 100vh; }
.coupon-card { display: flex; align-items: center; gap: 12px; margin: 10px 12px; background: #fff; border-radius: 10px; padding: 16px; border: 1px solid #ffe0e0; }
.coupon-card.used { opacity: 0.5; border-color: #eee; }
.c-left { text-align: center; min-width: 60px; color: #ee5a24; }
.c-sym { font-size: 14px; }
.c-amt { font-size: 28px; font-weight: 800; }
.c-mid { flex: 1; }
.c-title { font-size: 14px; font-weight: 600; color: #333; }
.c-cond { font-size: 12px; color: #999; margin-top: 2px; }
.c-stock { font-size: 11px; color: #ee5a24; margin-top: 2px; }
</style>

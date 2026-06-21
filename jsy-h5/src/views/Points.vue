<template>
  <div class="page">
    <van-nav-bar title="积分中心" fixed placeholder>
      <template #left><van-icon name="arrow-left" size="20" @click="$router.back()" /><van-icon name="wap-home-o" size="20" style="margin-left:14px" @click="$router.push('/')" /></template>
    </van-nav-bar>
    <div class="top-card">
      <div class="big">{{ totalPoints || 0 }}</div>
      <div class="label">可用积分</div>
    </div>
    <div class="rules"><div class="r-title">💡 积分攻略</div>
      <div class="r-item">· 每日签到可得积分（5分起，连续签到递增）</div>
      <div class="r-item">· 购物消费1元 = 1积分</div>
      <div class="r-item">· 积分可兑换优惠券和商品</div>
    </div>
    <van-cell-group inset title="积分明细">
      <van-cell v-for="r in records" :key="r.id" :title="r.title" :label="r.signTime || r.createTime" :value="'+'+r.number" />
    </van-cell-group>
    <van-empty v-if="!records.length" description="暂无积分记录" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
const uid = parseInt(localStorage.getItem('uid')) || 1
const totalPoints = ref(0), records = ref([])
onMounted(async () => {
  const r = await api.get('/h5/points/' + uid)
  if (r.code === 200) { totalPoints.value = r.data.totalPoints; records.value = r.data.records || [] }
})
</script>

<style scoped>
.page { background: #f5f6fa; min-height: 100vh; }
.top-card { background: linear-gradient(135deg, #f39c12, #fdcb6e); padding: 30px 20px; color: #fff; text-align: center; margin-bottom: 12px; }
.big { font-size: 42px; font-weight: 800; }
.label { font-size: 14px; opacity: 0.85; margin-top: 4px; }
.rules { background: #fff; margin: 0 12px 12px; border-radius: 12px; padding: 16px; }
.r-title { font-size: 15px; font-weight: 600; margin-bottom: 8px; }
.r-item { font-size: 13px; color: #666; line-height: 2; }
</style>

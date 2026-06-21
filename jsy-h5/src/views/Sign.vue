<template>
  <div class="sign-page">
    <van-nav-bar title="每日签到" fixed placeholder>
      <template #left><van-icon name="arrow-left" size="20" @click="$router.back()" /><van-icon name="wap-home-o" size="20" style="margin-left:14px" @click="$router.push('/')" /></template>
    </van-nav-bar>
    <div class="top-card">
      <div class="big-points">{{ totalPoints || 0 }}</div>
      <div class="pts-label">我的积分</div>
      <div class="streak">已连续签到 <b>{{ streak }}</b> 天</div>
    </div>
    <van-button type="danger" size="large" round block :disabled="todaySigned" :loading="signing" @click="doSign">
      {{ todaySigned ? '今日已签到 ✓' : '签到领积分' }}
    </van-button>
    <div class="rules">
      <div class="r-title">📋 签到规则</div>
      <div class="r-item">· 每日签到可得 5 积分</div>
      <div class="r-item">· 连续签到每天额外 +3 积分</div>
      <div class="r-item">· 连续签到 7 天额外 +5 积分</div>
      <div class="r-item">· 签到中断则重新计算</div>
    </div>
    <div class="cal-title">📅 最近签到记录</div>
    <div class="cal-grid">
      <div v-for="d in 30" :key="d" class="cal-day" :class="{ signed: signedDays.has(d) }">
        <div class="cal-num">{{ d }}</div>
        <div class="cal-icon">{{ signedDays.has(d) ? '✓' : '' }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { showToast } from 'vant'
import api from '../api'
const uid = parseInt(localStorage.getItem('uid')) || 1
const totalPoints = ref(0), streak = ref(0), todaySigned = ref(false), signing = ref(false), signedDays = ref(new Set())
onMounted(load)
async function load() {
  const r = await api.get('/h5/sign/history/' + uid)
  if (r.code === 200) { streak.value = r.data.streak; todaySigned.value = r.data.todaySigned; totalPoints.value = 0
    r.data.records.forEach(s => { const day = new Date(s.signTime).getDate(); signedDays.value.add(day) }) }
  const pr = await api.get('/h5/points/' + uid)
  if (pr.code === 200) totalPoints.value = pr.data.totalPoints
}
async function doSign() {
  signing.value = true
  const r = await api.post('/h5/sign/' + uid)
  if (r.code === 200) { showToast('签到成功! +' + r.data.points + '积分'); load() }
  else showToast(r.message)
  signing.value = false
}
</script>

<style scoped>
.sign-page { background: #f5f6fa; min-height: 100vh; padding-bottom: 20px; }
.top-card { background: linear-gradient(135deg, #ee5a24, #ff6b6b); padding: 30px 20px; color: #fff; text-align: center; margin-bottom: 16px; }
.big-points { font-size: 42px; font-weight: 800; }
.pts-label { font-size: 14px; opacity: 0.85; margin: 4px 0; }
.streak { font-size: 13px; margin-top: 8px; }
.rules { background: #fff; margin: 12px; border-radius: 12px; padding: 16px; }
.r-title { font-size: 15px; font-weight: 600; margin-bottom: 8px; }
.r-item { font-size: 13px; color: #666; line-height: 2; }
.cal-title { font-size: 15px; font-weight: 600; padding: 12px; margin-top: 8px; }
.cal-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 4px; padding: 0 12px; }
.cal-day { text-align: center; padding: 8px 0; border-radius: 8px; background: #fff; font-size: 12px; }
.cal-day.signed { background: #ee5a24; color: #fff; }
.cal-num { font-weight: 600; }
.cal-icon { font-size: 10px; }
</style>

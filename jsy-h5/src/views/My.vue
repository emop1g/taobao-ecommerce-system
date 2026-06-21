<template>
  <div class="my">
    <div class="user-bg">
      <div class="user-info" @click="$router.push('/login')">
        <van-image round width="68" height="68" :src="user.avatar||''">
          <template #error><div class="avatar-fb">👤</div></template>
        </van-image>
        <div v-if="user.nickname"><div class="u-name">{{ user.nickname }}</div><div class="u-phone">{{ user.phone }}</div></div>
        <div v-else><div class="u-name">点击登录</div><div class="u-phone">登录享受更多权益</div></div>
      </div>
    </div>
    <div class="asset-row">
      <div class="asset-item"><div class="asset-val">¥{{ user.nowMoney || '0.00' }}</div><div class="asset-label">余额</div></div>
      <div class="asset-item"><div class="asset-val">{{ user.integral || 0 }}</div><div class="asset-label">积分</div></div>
      <div class="asset-item"><div class="asset-val">0</div><div class="asset-label">优惠券</div></div>
    </div>
    <van-cell-group inset>
      <van-cell title="我的订单" is-link to="/orders" icon="records-o" />
      <van-cell title="收货地址" is-link to="/address" icon="location-o" />
      <van-cell title="我的优惠券" is-link to="/coupons" icon="coupon-o" />
      <van-cell title="积分中心" is-link to="/points" icon="gold-coin-o" />
    </van-cell-group>
    <van-cell-group inset style="margin-top:10px">
      <van-cell title="每日签到" is-link to="/sign" icon="calendar-o" />
      <van-cell title="关于淘宝宝" is-link icon="info-o" value="v1.0.0" />
    </van-cell-group>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import api from '../api'
const user = reactive({ nickname: '', phone: '', nowMoney: 0, integral: 0, avatar: '' })
onMounted(async () => { const uid = parseInt(localStorage.getItem('uid')) || 1; const r = await api.get('/h5/user/info/' + uid); if (r.code === 200) Object.assign(user, r.data) })
</script>

<style scoped>
.my { background: #f5f6fa; min-height: 100vh; }
.user-bg { background: linear-gradient(135deg, #ee5a24 0%, #ff6b6b 60%, #ff9a76 100%); padding: 30px 20px 40px; }
.user-info { display: flex; align-items: center; gap: 14px; cursor: pointer; }
.avatar-fb { width: 68px; height: 68px; background: rgba(255,255,255,0.3); border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 30px; }
.u-name { color: #fff; font-size: 18px; font-weight: 600; }
.u-phone { color: rgba(255,255,255,0.85); font-size: 13px; margin-top: 2px; }
.asset-row { background: #fff; margin: -16px 12px 10px; border-radius: 12px; display: flex; box-shadow: 0 4px 12px rgba(0,0,0,0.06); position: relative; z-index: 2; }
.asset-item { flex: 1; text-align: center; padding: 16px 0; border-right: 1px solid #f5f5f5; }
.asset-item:last-child { border: none; }
.asset-val { font-size: 20px; font-weight: 700; color: #ee5a24; }
.asset-label { font-size: 12px; color: #999; margin-top: 2px; }
</style>

<template>
  <div>
    <van-nav-bar title="登录/注册">
      <template #left><van-icon name="arrow-left" size="20" @click="$router.back()" /><van-icon name="wap-home-o" size="20" style="margin-left:14px" @click="$router.push('/')" /></template>
    </van-nav-bar>
    <div class="form">
      <div class="tip">输入手机号，一键登录/注册</div>
      <van-field v-model="phone" label="手机号" placeholder="请输入11位手机号" maxlength="11" type="tel" />
      <van-button type="danger" block round :loading="loading" :disabled="phone.length!==11" style="margin-top:24px" @click="quickLogin">
        一键登录 / 注册
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import api from '../api'
const router = useRouter(), phone = ref(''), loading = ref(false)

async function quickLogin() {
  if (phone.value.length !== 11) return
  loading.value = true
  try {
    const r = await api.post('/h5/user/login', { phone: phone.value })
    if (r.code === 200) {
      localStorage.setItem('uid', r.data.uid)
      showToast('登录成功')
      router.push('/my')
    } else {
      showToast(r.message)
    }
  } catch (e) {
    showToast('网络错误')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.form { padding: 24px 16px; }
.tip { text-align: center; color: #999; font-size: 13px; margin-bottom: 16px; }
</style>

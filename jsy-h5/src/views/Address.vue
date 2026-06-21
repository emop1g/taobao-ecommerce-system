<template>
  <div>
    <van-nav-bar title="收货地址" fixed placeholder>
      <template #left><van-icon name="arrow-left" size="20" @click="$router.back()" /><van-icon name="wap-home-o" size="20" style="margin-left:14px" @click="$router.push('/')" /></template>
    </van-nav-bar>
    <div class="list">
      <div v-for="a in list" :key="a.id" class="addr-card" @click="selectAndBack(a)">
        <div class="top"><b>{{ a.realName }}</b> <span class="phone">{{ a.phone }}</span><span v-if="a.isDefault===1" class="default-tag">默认</span></div>
        <div class="detail">{{ a.province }}{{ a.city }}{{ a.district }} {{ a.detail }}</div>
        <div class="actions"><span @click.stop="openEdit(a)">编辑</span><span @click.stop="setDefault(a.id)">设为默认</span><span @click.stop="del(a.id)">删除</span></div>
      </div>
      <van-empty v-if="!list.length" description="暂无收货地址" />
    </div>
    <div class="bottom-btn"><van-button type="danger" block round @click="openEdit()">新增收货地址</van-button></div>

    <van-dialog v-model:show="showEdit" title="编辑地址" show-cancel-button @confirm="saveAddr">
      <div class="edit-form">
        <van-field v-model="form.realName" label="姓名" placeholder="收货人姓名" />
        <van-field v-model="form.phone" label="手机号" placeholder="收货人手机号" />
        <van-field v-model="form.province" label="省份" placeholder="省" />
        <van-field v-model="form.city" label="城市" placeholder="市" />
        <van-field v-model="form.district" label="区县" placeholder="区" />
        <van-field v-model="form.detail" label="详细地址" placeholder="街道/门牌号" />
        <van-switch-cell v-model="form.isDefault" title="设为默认地址" />
      </div>
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import api from '../api'
const router = useRouter(), route = useRoute(), uid = parseInt(localStorage.getItem('uid')) || 1
const list = ref([]), showEdit = ref(false), editId = ref(null)
const form = reactive({ uid: parseInt(uid), realName: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })

onMounted(load)
async function load() { const r = await api.get('/h5/address/list/' + uid); if (r.code === 200) list.value = r.data }
function openEdit(addr) {
  if (addr) { Object.assign(form, addr); editId.value = addr.id } else { Object.assign(form, { uid: parseInt(uid), realName: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 }); editId.value = null }
  showEdit.value = true
}
async function saveAddr() {
  if (!form.realName || !form.phone || !form.detail) { showToast('请填写完整'); return }
  const method = editId.value ? 'put' : 'post'
  const url = editId.value ? '/h5/address/' + editId.value : '/h5/address'
  const r = method === 'put' ? await api.put(url, { ...form, id: editId.value }) : await api.post(url, form)
  if (r.code === 200) { showToast('保存成功'); showEdit.value = false; load() }
}
async function setDefault(id) { await api.put('/h5/address/default/' + id); load() }
async function del(id) { await api.delete('/h5/address/' + id); showToast('已删除'); load() }
function selectAndBack(a) { if (route.query.from === 'checkout') { localStorage.setItem('selAddr', JSON.stringify(a)); router.back() } }
</script>

<style scoped>
.list { padding: 10px 12px; background: #f5f6fa; min-height: calc(100vh - 100px); }
.addr-card { background: #fff; border-radius: 10px; padding: 14px; margin-bottom: 10px; cursor: pointer; }
.top { font-size: 15px; margin-bottom: 4px; }
.phone { color: #666; font-size: 13px; margin-left: 12px; }
.default-tag { background: #ee5a24; color: #fff; font-size: 10px; padding: 2px 6px; border-radius: 8px; margin-left: 8px; }
.detail { font-size: 13px; color: #666; line-height: 1.5; }
.actions { margin-top: 8px; display: flex; gap: 16px; font-size: 12px; color: #999; }
.actions span { cursor: pointer; }
.bottom-btn { position: fixed; bottom: 0; left: 50%; transform: translateX(-50%); width: 100%; max-width: 750px; padding: 10px 16px; background: #fff; }
.edit-form { padding: 10px 0; }
</style>

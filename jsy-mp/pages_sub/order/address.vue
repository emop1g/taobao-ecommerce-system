<template>
  <view class="page">
    <view class="list">
      <view v-for="a in addrList" :key="a.id" class="addr-card" @tap="selectAndBack(a)">
        <view class="top">
          <text class="addr-name">{{ a.realName }}</text>
          <text class="addr-phone">{{ a.phone }}</text>
          <text v-if="a.isDefault === 1" class="default-tag">默认</text>
        </view>
        <text class="addr-detail">{{ a.province }}{{ a.city }}{{ a.district }} {{ a.detail }}</text>
        <view class="addr-actions">
          <text @tap.stop="openEdit(a)">编辑</text>
          <text @tap.stop="setDefault(a.id)">设为默认</text>
          <text @tap.stop="del(a.id)">删除</text>
        </view>
      </view>
      <view v-if="!addrList.length" class="empty-wrap">
        <text class="empty-text">暂无收货地址</text>
      </view>
    </view>

    <view class="bottom-btn">
      <button class="add-btn" @tap="openEdit()">新增收货地址</button>
    </view>

    <!-- 编辑弹窗 -->
    <view class="modal" v-if="showEdit" @tap="showEdit = false">
      <view class="modal-content" @tap.stop>
        <view class="modal-title">
          <text>{{ editId ? '编辑地址' : '新增地址' }}</text>
        </view>
        <view class="modal-body">
          <view class="form-item">
            <text class="form-label">姓名</text>
            <input v-model="form.realName" class="form-input" placeholder="收货人姓名" />
          </view>
          <view class="form-item">
            <text class="form-label">手机号</text>
            <input v-model="form.phone" class="form-input" type="number" maxlength="11" placeholder="收货人手机号" />
          </view>
          <view class="form-item">
            <text class="form-label">省份</text>
            <input v-model="form.province" class="form-input" placeholder="省" />
          </view>
          <view class="form-item">
            <text class="form-label">城市</text>
            <input v-model="form.city" class="form-input" placeholder="市" />
          </view>
          <view class="form-item">
            <text class="form-label">区县</text>
            <input v-model="form.district" class="form-input" placeholder="区" />
          </view>
          <view class="form-item">
            <text class="form-label">详细地址</text>
            <textarea v-model="form.detail" class="form-textarea" placeholder="街道/门牌号" />
          </view>
          <view class="form-item">
            <text class="form-label">设为默认</text>
            <switch :checked="form.isDefault == 1" @change="form.isDefault = e.detail.value ? 1 : 0" color="#ee5a24" />
          </view>
        </view>
        <view class="modal-footer">
          <button class="btn-cancel" @tap="showEdit = false">取消</button>
          <button class="btn-save" @tap="saveAddr">保存</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import {
  getAddressList, saveAddress as saveAddrAPI,
  updateAddress as updateAddrAPI, setDefaultAddress, deleteAddress
} from '@/api/index'

const addrList = ref([])
const showEdit = ref(false)
const editId = ref(null)
const form = reactive({ realName: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })

function getUid() {
  return parseInt(uni.getStorageSync('uid')) || 1
}

onShow(() => load())

async function load() {
  try {
    const uid = getUid()
    const r = await getAddressList(uid)
    if (r.code === 200) addrList.value = r.data || []
  } catch (e) {}
}

function openEdit(addr) {
  if (addr) {
    Object.assign(form, { realName: addr.realName || '', phone: addr.phone || '', province: addr.province || '', city: addr.city || '', district: addr.district || '', detail: addr.detail || '', isDefault: addr.isDefault || 0 })
    editId.value = addr.id
  } else {
    Object.assign(form, { realName: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })
    editId.value = null
  }
  showEdit.value = true
}

async function saveAddr() {
  if (!form.realName || !form.phone || !form.detail) {
    uni.showToast({ title: '请填写完整', icon: 'none' })
    return
  }
  const data = { uid: getUid(), ...form }
  try {
    const r = editId.value
      ? await updateAddrAPI(editId.value, { ...data, id: editId.value })
      : await saveAddrAPI(data)
    if (r.code === 200) {
      uni.showToast({ title: '保存成功', icon: 'success' })
      showEdit.value = false
      load()
    }
  } catch (e) {}
}

async function setDefault(id) {
  try {
    await setDefaultAddress(id)
    load()
  } catch (e) { }
}
async function del(id) {
  try {
    await deleteAddress(id)
    uni.showToast({ title: '已删除', icon: 'success' })
    load()
  } catch (e) { }
}
function selectAndBack(a) {
  uni.setStorageSync('selAddr', JSON.stringify(a))
  uni.navigateBack()
}
</script>

<style scoped>
.page { background: #f5f6fa; min-height: 100vh; padding-bottom: 120rpx; }
.list { padding: 20rpx 24rpx; }
.addr-card { background: #fff; border-radius: 20rpx; padding: 28rpx; margin-bottom: 20rpx; }
.top { display: flex; align-items: center; gap: 16rpx; margin-bottom: 12rpx; }
.addr-name { font-size: 30rpx; font-weight: 600; }
.addr-phone { font-size: 26rpx; color: #666; }
.default-tag { background: #ee5a24; color: #fff; font-size: 20rpx; padding: 4rpx 12rpx; border-radius: 16rpx; }
.addr-detail { font-size: 26rpx; color: #666; line-height: 1.5; display: block; }
.addr-actions { margin-top: 16rpx; display: flex; gap: 32rpx; font-size: 24rpx; color: #999; }

.empty-wrap { text-align: center; padding: 160rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }

.bottom-btn { position: fixed; bottom: 0; left: 0; right: 0; background: #fff; padding: 20rpx 32rpx; padding-bottom: calc(20rpx + env(safe-area-inset-bottom)); }
.add-btn { width: 100%; background: #ee5a24; color: #fff; border: none; border-radius: 44rpx; padding: 24rpx 0; font-size: 32rpx; font-weight: 600; }

.modal { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); z-index: 200; display: flex; align-items: center; justify-content: center; padding: 40rpx; }
.modal-content { background: #fff; border-radius: 24rpx; width: 100%; max-height: 80vh; overflow-y: auto; }
.modal-title { text-align: center; font-size: 32rpx; font-weight: 600; padding: 32rpx; border-bottom: 1rpx solid #f0f0f0; }
.modal-body { padding: 20rpx 32rpx; }
.form-item { display: flex; align-items: center; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.form-label { width: 140rpx; font-size: 28rpx; color: #333; }
.form-input { flex: 1; font-size: 26rpx; }
.form-textarea { flex: 1; height: 100rpx; font-size: 26rpx; }
.modal-footer { display: flex; gap: 20rpx; padding: 24rpx 32rpx; border-top: 1rpx solid #f0f0f0; }
.btn-cancel { flex: 1; background: #f5f5f5; color: #666; border: none; border-radius: 40rpx; padding: 20rpx 0; font-size: 28rpx; }
.btn-save { flex: 1; background: #ee5a24; color: #fff; border: none; border-radius: 40rpx; padding: 20rpx 0; font-size: 28rpx; }
</style>

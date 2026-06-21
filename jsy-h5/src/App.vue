<template>
  <router-view />
  <div class="tabbar" v-if="showTabbar">
    <div v-for="t in tabs" :key="t.path" class="tabbar-item" :class="{active: $route.path === t.path}" @click="$router.push(t.path)">
      <span class="tab-icon">{{ t.icon }}</span>
      <span class="tab-label">{{ t.label }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
const route = useRoute()
const showTabbar = computed(() => ['/','/category','/cart','/my'].includes(route.path))
const tabs = [
  { path: '/', icon: '🏠', label: '首页' },
  { path: '/category', icon: '📂', label: '分类' },
  { path: '/cart', icon: '🛒', label: '购物车' },
  { path: '/my', icon: '👤', label: '我的' },
]
</script>

<style>
/* 全局样式 */
body { margin: 0; padding: 0; }
/* 底部导航 */
.tabbar {
  position: fixed; bottom: 0; left: 50%; transform: translateX(-50%);
  width: 100%; max-width: 750px; height: 56px;
  background: #fff; display: flex; justify-content: space-around;
  align-items: center; border-top: 1px solid #eee; z-index: 999;
}
.tabbar-item {
  display: flex; flex-direction: column; align-items: center;
  justify-content: center; flex: 1; height: 100%;
  cursor: pointer; color: #999; font-size: 11px; gap: 3px;
  -webkit-tap-highlight-color: transparent; user-select: none;
}
.tabbar-item.active { color: #ee5a24; }
.tab-icon { font-size: 22px; line-height: 1; }
.tab-label { line-height: 1; }
</style>

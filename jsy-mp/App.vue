<script>
export default {
  globalData: {
    uid: 1,
    userInfo: null,
    token: ''
  },
  onLaunch() {
    const uid = uni.getStorageSync('uid')
    if (uid) this.globalData.uid = parseInt(uid)
    const token = uni.getStorageSync('token')
    if (token) this.globalData.token = token
  },
  onShow() {
    // #ifdef MP-WEIXIN
    // 监听小程序切前台，刷新登录态
    // #endif
  }
}
</script>

<style>
page {
  background: #f5f6fa;
  font-family: -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Helvetica, Segoe UI, Arial, sans-serif;
  font-size: 14px;
  color: #333333;
  line-height: 1.5;
}
view {
  box-sizing: border-box;
}
</style>

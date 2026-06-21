# 淘宝宝品质商城 - 微信小程序端

## 技术栈
- uni-app 3.x (Vue 3 Composition API)
- 微信小程序原生组件
- uni.request (替代 Axios)

## 项目结构
```
jsy-mp/
├── pages/                  # 主包页面 (TabBar页面)
│   ├── home/               # 首页
│   ├── category/           # 分类页
│   ├── cart/               # 购物车
│   ├── login/              # 登录页
│   ├── my/                 # 个人中心
│   └── detail/             # 商品详情
├── pages_sub/              # 分包
│   ├── order/              # 订单分包
│   │   ├── checkout        # 确认订单
│   │   ├── orders          # 订单列表
│   │   └── address         # 收货地址
│   └── marketing/          # 营销分包
│       ├── sign            # 每日签到
│       ├── points          # 积分中心
│       └── coupons         # 优惠券中心
├── api/                    # API 接口层
├── utils/                  # 工具类
├── static/                 # 静态资源
├── pages.json              # 页面路由 & 分包配置
├── manifest.json           # 应用配置
└── App.vue                 # 应用入口
```

## 启动步骤

### 1. 修改后端地址
编辑 `utils/request.js`，将 `BASE_URL` 改为后端实际地址：
```js
const BASE_URL = 'http://你的IP:8080/api'
```

### 2. 配置微信小程序 AppID
编辑 `manifest.json`，将 `mp-weixin.appid` 改为你的小程序 AppID

### 3. 安装依赖
```bash
cd jsy-mp
npm install
```

### 4. 运行
```bash
# 微信小程序
npm run dev:mp-weixin

# H5 (兼容)
npm run dev:h5
```
然后在 HBuilder X 或微信开发者工具中打开 `dist/dev/mp-weixin` 目录

### 5. 后端新增接口
确保后端已部署 `UserControllerExtension.java`，它提供 `/api/h5/user/wxLogin` 接口用于微信小程序登录。

## TabBar 图标
由于 uni-app tabBar 需要图片 icon，请将 `static/icons/` 下的占位图替换为实际图标：
- home.png / home-active.png
- category.png / category-active.png
- cart.png / cart-active.png
- my.png / my-active.png

推荐从 iconfont 下载或使用 80x80 纯色 png 图标。

## 与 H5 端的接口对应关系
| H5 接口 | 小程序调用方式 | 说明 |
|:--|:--|:--|
| localStorage | uni.getStorageSync/setStorageSync | 登录态存储 |
| axios | uni.request | HTTP 请求 |
| vue-router | uni.navigateTo/switchTab | 页面跳转 |
| Vant UI | 原生 uni-app 组件 | UI 组件 |
| #ifdef H5 | #ifdef MP-WEIXIN | 条件编译 |

## 分包说明
- 主包: home, category, cart, my, login, detail (强制 TabBar 页面 + 登录)
- 订单分包: checkout, orders, address
- 营销分包: sign, points, coupons

预加载规则: 进入首页时自动预加载两个分包，减少首次点击等待时间。

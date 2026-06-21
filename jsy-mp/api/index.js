import request from '../utils/request'

export function getUserInfo(uid) {
  return request.get('/h5/user/info/' + uid)
}

export function loginAPI(data) {
  return request.post('/h5/user/login', data)
}

export function wxLoginAPI(data) {
  return request.post('/h5/user/wxLogin', data)
}

export function getRecommend() {
  return request.get('/h5/product/recommend')
}

export function getProductList(params) {
  return request.get('/h5/product/list', params)
}

export function getProductDetail(id) {
  return request.get('/h5/product/' + id)
}

export function getCartList(uid) {
  return request.get('/h5/cart/list/' + uid)
}

export function addToCart(data) {
  return request.post('/h5/cart/add', data)
}

export function updateCartNum(id, data) {
  return request.put('/h5/cart/update/' + id, data)
}

export function removeCartItem(id) {
  return request.delete('/h5/cart/remove/' + id)
}

export function createOrder(data) {
  return request.post('/h5/order/create', data)
}

export function payOrder(data) {
  return request.post('/h5/order/pay', data)
}

export function prepayOrder(data) {
  return request.post('/h5/order/prepay', data)
}

export function confirmReceive(data) {
  return request.post('/h5/order/confirm', data)
}

export function refundOrder(data) {
  return request.post('/h5/order/refund', data)
}

export function getOrders(uid) {
  return request.get('/h5/order/my/' + uid)
}

export function getAddressList(uid) {
  return request.get('/h5/address/list/' + uid)
}

export function saveAddress(data) {
  return request.post('/h5/address', data)
}

export function updateAddress(id, data) {
  return request.put('/h5/address/' + id, data)
}

export function setDefaultAddress(id) {
  return request.put('/h5/address/default/' + id)
}

export function deleteAddress(id) {
  return request.delete('/h5/address/' + id)
}

export function getSignHistory(uid) {
  return request.get('/h5/sign/history/' + uid)
}

export function doSign(uid) {
  return request.post('/h5/sign/' + uid)
}

export function getPoints(uid) {
  return request.get('/h5/points/' + uid)
}

export function getAvailableCoupons(uid) {
  return request.get('/h5/coupon/available/' + uid)
}

export function getMyCoupons(uid) {
  return request.get('/h5/coupon/my/' + uid)
}

export function receiveCoupon(data) {
  return request.post('/h5/coupon/receive', data)
}

export default {
  getUserInfo,
  loginAPI,
  wxLoginAPI,
  getRecommend,
  getProductList,
  getProductDetail,
  getCartList,
  addToCart,
  updateCartNum,
  removeCartItem,
  createOrder,
  payOrder,
  prepayOrder,
  confirmReceive,
  refundOrder,
  getOrders,
  getAddressList,
  saveAddress,
  updateAddress,
  setDefaultAddress,
  deleteAddress,
  getSignHistory,
  doSign,
  getPoints,
  getAvailableCoupons,
  getMyCoupons,
  receiveCoupon
}

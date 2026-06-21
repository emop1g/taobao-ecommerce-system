import axios from 'axios'
import { showToast } from 'vant'

const api = axios.create({ baseURL: '/api' })

api.interceptors.response.use(res => {
  if (res.data.code === 401) showToast('请先登录')
  return res.data
}, err => {
  showToast('网络错误')
  return Promise.reject(err)
})

export default api

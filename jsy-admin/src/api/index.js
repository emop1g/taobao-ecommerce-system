import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({ baseURL: '/api' })

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(res => {
  if (res.data.code === 401) {
    localStorage.removeItem('token')
    window.location.href = '/login'
  }
  return res.data
}, err => {
  ElMessage.error('网络错误')
  return Promise.reject(err)
})

export default api

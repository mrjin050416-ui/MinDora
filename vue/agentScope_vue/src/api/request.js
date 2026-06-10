import axios from 'axios'
import { clearUserSession, getGuestUserId, getToken, redirectToLogin } from '../utils/auth'

const request = axios.create({
  baseURL: 'http://localhost:8091',
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    } else {
      config.headers['X-Guest-Id'] = getGuestUserId()
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    if (response.status === 401 || response.data?.code === '0005') {
      clearUserSession()
      if (window.location.pathname !== '/chat') {
        redirectToLogin()
      }
      return Promise.reject(new Error(response.data?.info || '登录已过期，请重新登录'))
    }
    return response.data
  },
  error => {
    if (error.response?.status === 401) {
      clearUserSession()
      if (window.location.pathname !== '/chat') {
        redirectToLogin()
      }
    }
    return Promise.reject(error)
  }
)

export default request

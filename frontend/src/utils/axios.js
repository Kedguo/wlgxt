import axios from 'axios'
import { ElMessage } from 'element-plus'
import loadingService from './loadingService.js'
import notificationService from './notificationService.js'

// 创建axios实例
const service = axios.create({
  baseURL: '/api', // 基础URL
  timeout: 10000 // 请求超时时间延长到10秒
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 在发送请求之前做些什么，比如添加token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    // 如果配置中指定了显示加载状态
    if (config.showLoading !== false) {
      const loadingKey = config.loadingKey || 'default'
      const loadingText = config.loadingText || '请求中...'
      loadingService.show(loadingKey, { text: loadingText })
    }
    
    // 添加请求时间戳，防止缓存
    if (config.method?.toLowerCase() === 'get') {
      config.params = {
        ...config.params,
        _t: Date.now()
      }
    }
    
    return config
  },
  error => {
    // 对请求错误做些什么
    console.error('请求错误:', error)
    
    // 隐藏加载状态
    if (error.config?.showLoading !== false) {
      const loadingKey = error.config.loadingKey || 'default'
      loadingService.hide(loadingKey)
    }
    
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // 隐藏加载状态
    if (response.config?.showLoading !== false) {
      const loadingKey = response.config.loadingKey || 'default'
      loadingService.hide(loadingKey)
    }
    
    // 对响应数据做点什么
    const res = response.data
    
    // 如果自定义状态码不是200，则认为是错误
    if (res.code !== 200) {
      // 使用通知服务显示错误消息
      notificationService.error(res.message || '请求失败', { duration: 5 * 1000 })
      
      // 50008: 非法的token; 50012: 其他客户端登录了; 50014: Token过期了
      if (res.code === 50008 || res.code === 50012 || res.code === 50014) {
        // 重新登录
        notificationService.warning('您的登录已过期，请重新登录')
        // 这里可以跳转到登录页
        setTimeout(() => {
          window.location.href = '/login'
        }, 1500)
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    } else {
      // 如果配置中指定了显示成功消息
      if (response.config?.showSuccessMessage && res.message) {
        notificationService.success(res.message)
      }
      
      return res
    }
  },
  error => {
    // 隐藏加载状态
    if (error.config?.showLoading !== false) {
      const loadingKey = error.config.loadingKey || 'default'
      loadingService.hide(loadingKey)
    }
    
    // 使用通知服务处理API错误
    notificationService.handleApiError(error)
    
    return Promise.reject(error)
  }
)

// 添加取消请求功能
const CancelToken = axios.CancelToken
const pendingRequests = new Map()

// 生成请求唯一标识
const generateRequestKey = (config) => {
  const { method, url, params, data } = config
  return `${method}-${url}-${JSON.stringify(params || {})}-${JSON.stringify(data || {})}`
}

// 取消重复请求
const cancelDuplicateRequest = (config) => {
  const requestKey = generateRequestKey(config)
  
  if (pendingRequests.has(requestKey)) {
    const cancelToken = pendingRequests.get(requestKey)
    cancelToken()
    pendingRequests.delete(requestKey)
  }
}

// 添加请求到pending列表
const addPendingRequest = (config) => {
  const requestKey = generateRequestKey(config)
  
  config.cancelToken = new CancelToken(cancel => {
    pendingRequests.set(requestKey, cancel)
  })
}

// 从pending列表中移除请求
const removePendingRequest = (config) => {
  const requestKey = generateRequestKey(config)
  
  if (pendingRequests.has(requestKey)) {
    pendingRequests.delete(requestKey)
  }
}

// 拦截器增强
service.interceptors.request.use(
  config => {
    // 取消重复请求
    cancelDuplicateRequest(config)
    // 添加请求到pending列表
    addPendingRequest(config)
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  response => {
    // 从pending列表中移除请求
    removePendingRequest(response.config)
    return response
  },
  error => {
    // 从pending列表中移除请求
    if (error.config) {
      removePendingRequest(error.config)
    }
    
    // 如果是用户取消的请求，不显示错误消息
    if (axios.isCancel(error)) {
      console.log('请求已取消:', error.message)
      return Promise.reject({ ...error, canceled: true })
    }
    
    return Promise.reject(error)
  }
)

export default service

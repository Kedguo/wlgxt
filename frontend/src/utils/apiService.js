import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * API服务基础类
 * 提供统一的API调用、错误处理和响应转换
 */
class ApiService {
  /**
   * 构造函数
   * @param {string} baseURL - API基础URL
   * @param {Object} options - 配置选项
   */
  constructor(baseURL, options = {}) {
    this.client = axios.create({
      baseURL,
      timeout: options.timeout || 30000,
      headers: {
        'Content-Type': 'application/json',
        ...options.headers
      }
    })
    
    // 初始化拦截器
    this._setupInterceptors()
    
    // 配置选项
    this.showSuccessMessage = options.showSuccessMessage !== false
    this.showErrorMessage = options.showErrorMessage !== false
    this.responseHandler = options.responseHandler || this._defaultResponseHandler
    this.errorHandler = options.errorHandler || this._defaultErrorHandler
  }
  
  /**
   * 设置拦截器
   * @private
   */
  _setupInterceptors() {
    // 请求拦截器
    this.client.interceptors.request.use(
      config => {
        // 从localStorage获取token
        const token = localStorage.getItem('token')
        if (token) {
          config.headers['Authorization'] = `Bearer ${token}`
        }
        return config
      },
      error => {
        return Promise.reject(error)
      }
    )
    
    // 响应拦截器
    this.client.interceptors.response.use(
      response => {
        return this.responseHandler(response)
      },
      error => {
        return this.errorHandler(error)
      }
    )
  }
  
  /**
   * 默认响应处理
   * @private
   * @param {Object} response - 响应对象
   * @returns {Object} 处理后的响应数据
   */
  _defaultResponseHandler(response) {
    const { data, config } = response
    
    // 处理业务状态码
    if (data.code !== undefined) {
      if (data.code === 200 || data.code === '200' || data.code === 0) {
        // 成功状态
        if (this.showSuccessMessage && config.showSuccessMessage !== false) {
          data.message && ElMessage.success(data.message)
        }
        return data.data || data
      } else {
        // 业务错误
        if (this.showErrorMessage && config.showErrorMessage !== false) {
          ElMessage.error(data.message || '操作失败')
        }
        return Promise.reject(new Error(data.message || '业务处理失败'))
      }
    }
    
    return data
  }
  
  /**
   * 默认错误处理
   * @private
   * @param {Error} error - 错误对象
   * @returns {Promise} 错误Promise
   */
  _defaultErrorHandler(error) {
    if (error.response) {
      // 服务器返回错误状态码
      const { status, data } = error.response
      
      switch (status) {
        case 401:
          // 未授权，清除token并重定向到登录页
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          ElMessage.error('登录已过期，请重新登录')
          setTimeout(() => {
            window.location.href = '/login'
          }, 1500)
          break
        case 403:
          ElMessage.error('没有权限执行此操作')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(data.message || `请求失败(${status})`)
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      ElMessage.error('网络错误，请检查您的网络连接')
    } else {
      // 请求配置出错
      ElMessage.error(error.message || '请求配置错误')
    }
    
    return Promise.reject(error)
  }
  
  /**
   * GET请求
   * @param {string} url - 请求URL
   * @param {Object} config - 请求配置
   * @returns {Promise} 请求结果Promise
   */
  get(url, config = {}) {
    return this.client.get(url, config)
  }
  
  /**
   * POST请求
   * @param {string} url - 请求URL
   * @param {Object} data - 请求数据
   * @param {Object} config - 请求配置
   * @returns {Promise} 请求结果Promise
   */
  post(url, data = {}, config = {}) {
    return this.client.post(url, data, config)
  }
  
  /**
   * PUT请求
   * @param {string} url - 请求URL
   * @param {Object} data - 请求数据
   * @param {Object} config - 请求配置
   * @returns {Promise} 请求结果Promise
   */
  put(url, data = {}, config = {}) {
    return this.client.put(url, data, config)
  }
  
  /**
   * DELETE请求
   * @param {string} url - 请求URL
   * @param {Object} config - 请求配置
   * @returns {Promise} 请求结果Promise
   */
  delete(url, config = {}) {
    return this.client.delete(url, config)
  }
  
  /**
   * 上传文件
   * @param {string} url - 请求URL
   * @param {FormData} formData - 表单数据
   * @param {Object} options - 配置选项
   * @param {Function} options.onUploadProgress - 上传进度回调函数
   * @returns {Promise} 请求结果Promise
   */
  upload(url, formData, options = {}) {
    return this.client.post(url, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      onUploadProgress: options.onUploadProgress,
      ...options
    })
  }
  
  /**
   * 批量上传文件
   * @param {string} url - 请求URL
   * @param {Array} files - 文件数组
   * @param {string} fileKey - 表单数据中文件的key
   * @param {Object} options - 配置选项
   * @param {Function} options.onUploadProgress - 上传进度回调函数
   * @param {Object} options.extraData - 额外的表单数据
   * @returns {Promise} 请求结果Promise
   */
  batchUpload(url, files, fileKey = 'files', options = {}) {
    const formData = new FormData()
    
    // 添加文件
    files.forEach(file => {
      formData.append(fileKey, file)
    })
    
    // 添加额外数据
    if (options.extraData) {
      Object.keys(options.extraData).forEach(key => {
        formData.append(key, options.extraData[key])
      })
    }
    
    return this.upload(url, formData, options)
  }
  
  /**
   * 下载文件
   * @param {string} url - 请求URL
   * @param {Object} params - 请求参数
   * @param {Object} config - 请求配置
   * @param {Function} config.onDownloadProgress - 下载进度回调函数
   * @returns {Promise} 请求结果Promise
   */
  download(url, params = {}, config = {}) {
    return this.client.get(url, {
      responseType: 'blob',
      params,
      onDownloadProgress: config.onDownloadProgress,
      ...config
    })
  }
  
  /**
   * 下载文件并自动保存
   * @param {string} url - 请求URL
   * @param {string} fileName - 文件名
   * @param {Object} params - 请求参数
   * @param {Object} config - 请求配置
   * @returns {Promise} 请求结果Promise
   */
  downloadAndSave(url, fileName, params = {}, config = {}) {
    return this.download(url, params, config).then(response => {
      const blob = response.data
      const link = document.createElement('a')
      const url = window.URL.createObjectURL(blob)
      
      link.href = url
      link.setAttribute('download', fileName)
      document.body.appendChild(link)
      link.click()
      
      // 清理
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
      
      return response
    })
  }
}

// 创建API服务实例
const createApiService = (baseURL, options = {}) => {
  return new ApiService(baseURL, options)
}

// 导出通用API服务
export { ApiService, createApiService }

// 创建默认的API服务实例
const defaultApi = createApiService('/api')

export default defaultApi

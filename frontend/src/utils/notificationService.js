// 通知管理工具 - 基于Element Plus的ElMessage
import { ElMessage } from 'element-plus'

class NotificationService {
  constructor() {
    // 存储通知实例的Map
    this.messages = new Map()
    
    // 最大同时显示的通知数量
    this.maxVisible = 5
    
    // 默认配置
    this.defaultOptions = {
      duration: 3000,
      showClose: true,
      customClass: 'custom-notification',
      grouping: true
    }
  }

  /**
   * 基础通知方法
   * @param {string} message - 通知内容
   * @param {string} type - 通知类型
   * @param {Object} options - 通知配置选项
   * @returns {Object} 通知实例
   */
  _notify(message, type, options = {}) {
    if (!message) return null
    
    // 合并选项
    const mergedOptions = { ...this.defaultOptions, ...options, type, message }
    
    // 检查当前通知数量，如果超过最大限制则关闭最早的通知
    this._checkNotificationLimit()
    
    // 创建通知
    const instance = ElMessage(mergedOptions)
    
    // 生成唯一ID并存储实例
    const id = `notification_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
    this.messages.set(id, instance)
    
    // 通知关闭后移除实例
    setTimeout(() => {
      this.messages.delete(id)
    }, mergedOptions.duration || 3000)
    
    return instance
  }

  /**
   * 成功通知
   * @param {string} message - 通知内容
   * @param {Object} options - 通知配置选项
   * @returns {Object} 通知实例
   */
  success(message, options = {}) {
    return this._notify(message, 'success', options)
  }

  /**
   * 警告通知
   * @param {string} message - 通知内容
   * @param {Object} options - 通知配置选项
   * @returns {Object} 通知实例
   */
  warning(message, options = {}) {
    return this._notify(message, 'warning', options)
  }

  /**
   * 错误通知
   * @param {string} message - 通知内容
   * @param {Object} options - 通知配置选项
   * @returns {Object} 通知实例
   */
  error(message, options = {}) {
    return this._notify(message, 'error', options)
  }

  /**
   * 信息通知
   * @param {string} message - 通知内容
   * @param {Object} options - 通知配置选项
   * @returns {Object} 通知实例
   */
  info(message, options = {}) {
    return this._notify(message, 'info', options)
  }

  /**
   * 关闭所有通知
   */
  closeAll() {
    ElMessage.closeAll()
    this.messages.clear()
  }

  /**
   * 检查通知数量限制
   */
  _checkNotificationLimit() {
    if (this.messages.size >= this.maxVisible) {
      // 获取最早的通知ID
      const firstId = this.messages.keys().next().value
      const firstInstance = this.messages.get(firstId)
      
      if (firstInstance && typeof firstInstance.close === 'function') {
        firstInstance.close()
      }
      
      this.messages.delete(firstId)
    }
  }

  /**
   * 批量通知 - 用于显示多个相关通知
   * @param {Array} notifications - 通知数组 [{message, type, options}]
   */
  batchNotify(notifications) {
    if (!Array.isArray(notifications)) return
    
    notifications.forEach(notification => {
      if (notification.message) {
        this._notify(
          notification.message,
          notification.type || 'info',
          notification.options || {}
        )
      }
    })
  }

  /**
   * 处理API错误通知
   * @param {Error|Object} error - 错误对象
   * @param {string} defaultMessage - 默认错误消息
   */
  handleApiError(error, defaultMessage = '请求失败，请稍后重试') {
    let message = defaultMessage
    
    if (error) {
      // 处理Axios错误
      if (error.response) {
        // 服务器返回错误状态码
        const { status, data } = error.response
        
        // 根据状态码显示不同的错误消息
        switch (status) {
          case 400:
            message = data.message || '请求参数错误'
            break
          case 401:
            message = '未授权，请重新登录'
            break
          case 403:
            message = '拒绝访问，您没有足够的权限'
            break
          case 404:
            message = '请求的资源不存在'
            break
          case 500:
            message = '服务器内部错误'
            break
          default:
            message = data.message || defaultMessage
        }
      } else if (error.request) {
        // 请求已发出但没有收到响应
        message = '网络错误，请检查您的网络连接'
      } else if (error.message) {
        // 请求配置出错
        message = error.message
      }
    }
    
    this.error(message, { duration: 5000 })
  }

  /**
   * 操作结果通知 - 根据布尔值自动选择成功/失败通知
   * @param {boolean} success - 操作是否成功
   * @param {string} successMsg - 成功消息
   * @param {string} errorMsg - 失败消息
   */
  operationResult(success, successMsg, errorMsg) {
    if (success) {
      this.success(successMsg)
    } else {
      this.error(errorMsg || '操作失败')
    }
  }

  /**
   * 带确认回调的通知
   * @param {string} message - 通知内容
   * @param {string} type - 通知类型
   * @param {Function} confirmCallback - 确认回调函数
   * @param {Object} options - 通知配置选项
   */
  confirm(message, type, confirmCallback, options = {}) {
    // 这里可以扩展为更复杂的确认对话框逻辑
    // 暂时使用简单的通知 + 回调方式
    const notification = this._notify(message, type, options)
    
    // 模拟确认操作（实际项目中可能需要配合对话框使用）
    if (typeof confirmCallback === 'function') {
      // 在实际应用中，这里可以返回一个Promise
      return {
        confirm: confirmCallback
      }
    }
    
    return notification
  }
}

// 创建单例实例
const notificationService = new NotificationService()

// 创建Vue插件
export const createNotificationPlugin = () => {
  return {
    install(app) {
      // 提供全局notification服务
      app.provide('notificationService', notificationService)
      
      // 挂载到全局属性
      app.config.globalProperties.$notification = {
        success: (message, options) => notificationService.success(message, options),
        warning: (message, options) => notificationService.warning(message, options),
        error: (message, options) => notificationService.error(message, options),
        info: (message, options) => notificationService.info(message, options),
        closeAll: () => notificationService.closeAll(),
        handleApiError: (error, defaultMessage) => notificationService.handleApiError(error, defaultMessage),
        operationResult: (success, successMsg, errorMsg) => notificationService.operationResult(success, successMsg, errorMsg)
      }
    }
  }
}

// 导出notification服务和插件
export { notificationService }
export default notificationService

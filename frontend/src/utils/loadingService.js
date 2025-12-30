// 加载状态管理工具
import { reactive } from 'vue'

class LoadingService {
  constructor() {
    this.loadingInstances = new Map() // 存储不同加载实例的状态
    this.defaultOptions = {
      text: '加载中...',
      background: 'rgba(255, 255, 255, 0.8)',
      lock: true
    }
  }

  /**
   * 显示加载动画
   * @param {string} key - 加载实例的唯一标识符
   * @param {Object} options - 加载配置选项
   * @param {string} options.text - 加载提示文本
   */
  show(key = 'default', options = {}) {
    if (!key) key = 'default'
    
    const config = { ...this.defaultOptions, ...options }
    
    this.loadingInstances.set(key, {
      visible: true,
      options: config
    })
    
    // 通知Vue组件更新
    this.notifyUpdate()
  }

  /**
   * 隐藏加载动画
   * @param {string} key - 加载实例的唯一标识符
   */
  hide(key = 'default') {
    if (!key) key = 'default'
    
    const instance = this.loadingInstances.get(key)
    if (instance) {
      this.loadingInstances.set(key, {
        ...instance,
        visible: false
      })
      
      // 通知Vue组件更新
      this.notifyUpdate()
    }
  }

  /**
   * 隐藏所有加载动画
   */
  hideAll() {
    this.loadingInstances.forEach((value, key) => {
      this.loadingInstances.set(key, {
        ...value,
        visible: false
      })
    })
    
    // 通知Vue组件更新
    this.notifyUpdate()
  }

  /**
   * 获取加载状态
   * @param {string} key - 加载实例的唯一标识符
   * @returns {Object|null} 加载状态对象
   */
  getLoading(key = 'default') {
    return this.loadingInstances.get(key) || null
  }

  /**
   * 检查是否有任何加载动画正在显示
   * @returns {boolean} 是否有加载动画显示中
   */
  isAnyLoading() {
    for (const instance of this.loadingInstances.values()) {
      if (instance.visible) return true
    }
    return false
  }

  /**
   * 执行带加载状态的异步函数
   * @param {Function} asyncFunction - 要执行的异步函数
   * @param {Object} options - 加载配置选项
   * @returns {Promise} 异步函数的执行结果
   */
  async withLoading(asyncFunction, options = {}, key = 'default') {
    try {
      this.show(key, options)
      const result = await asyncFunction()
      return result
    } catch (error) {
      console.error('异步操作执行失败:', error)
      throw error
    } finally {
      this.hide(key)
    }
  }

  /**
   * 通知Vue组件更新（实际实现将在Vue插件中）
   * 这是一个占位方法，将由Vue插件进行扩展
   */
  notifyUpdate() {
    // 这个方法将在Vue插件中被覆盖
  }

  /**
   * 设置更新通知回调
   * @param {Function} callback - 更新通知回调函数
   */
  setUpdateCallback(callback) {
    this.notifyUpdate = callback
  }
}

// 创建单例实例
const loadingService = new LoadingService()

// 创建Vue插件
export const createLoadingPlugin = () => {
  return {
    install(app) {
      // 提供全局loading服务
      app.provide('loadingService', loadingService)
      
      // 挂载到全局属性
      app.config.globalProperties.$loading = {
        show: (key, options) => loadingService.show(key, options),
        hide: (key) => loadingService.hide(key),
        hideAll: () => loadingService.hideAll(),
        withLoading: (fn, options, key) => loadingService.withLoading(fn, options, key)
      }

      // 创建响应式的loading状态
      const loadingState = reactive({
        instances: {}
      })

      // 设置更新通知回调
      loadingService.setUpdateCallback(() => {
        // 更新响应式状态
        loadingService.loadingInstances.forEach((value, key) => {
          loadingState.instances[key] = value
        })
      })

      // 提供响应式的loading状态
      app.provide('loadingState', loadingState)
    }
  }
}

// 导出loading服务和插件
export { loadingService }
export default loadingService

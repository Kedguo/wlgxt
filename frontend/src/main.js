import { createApp, reactive } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './assets/global.css'
import App from './App.vue'
import router from './router'
import axios from './utils/axios'
import permissionDirective from './utils/permissionDirective.js'
import { createLoadingPlugin } from './utils/loadingService.js'
import { createNotificationPlugin } from './utils/notificationService.js'
import { hasPermission, hasAnyPermission } from './utils/permissionService.js'

const app = createApp(App)

app.use(ElementPlus)
app.use(router)
app.use(permissionDirective) // 安装权限指令
app.use(createLoadingPlugin())
app.use(createNotificationPlugin())

// 全局注册axios
app.config.globalProperties.$axios = axios

// 全局混入权限检查方法
app.mixin({
  methods: {
    // 检查是否有权限
    hasPermission(permission) {
      return hasPermission(permission)
    },
    // 检查是否有任意一个权限
    hasAnyPermission(permissions) {
      return hasAnyPermission(permissions)
    },
    // 检查是否有所有权限
    hasAllPermissions(permissions) {
      try {
        if (!Array.isArray(permissions)) {
          return hasPermission(permissions)
        }
        return permissions.every(permission => hasPermission(permission))
      } catch (error) {
        console.error('多权限检查失败:', error)
        return false
      }
    },
    // 检查是否为指定角色
    hasRole(role) {
      try {
        const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
        if (Array.isArray(role)) {
          return role.includes(userInfo.roleCode)
        }
        return userInfo.roleCode === role
      } catch (error) {
        console.error('角色检查失败:', error)
        return false
      }
    }
  }
})

app.mount('#app')

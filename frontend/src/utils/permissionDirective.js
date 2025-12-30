// 权限指令
export default {
  install(app) {
    // v-permission: 基于权限控制元素显示
    app.directive('permission', {
      mounted(el, binding) {
        const { value } = binding
        const { hasPermission } = require('./permissionService.js')
        
        // 如果没有提供权限或权限不正确，隐藏元素
        if (!value || typeof value !== 'string') {
          console.warn('v-permission指令需要提供有效的权限字符串')
          el.style.display = 'none'
          return
        }
        
        // 检查用户是否有权限
        if (!hasPermission(value)) {
          el.style.display = 'none'
        }
      },
      // 当权限变化时更新
      updated(el, binding) {
        const { value } = binding
        const { hasPermission } = require('./permissionService.js')
        
        if (!value || typeof value !== 'string') {
          el.style.display = 'none'
          return
        }
        
        if (hasPermission(value)) {
          el.style.display = ''
        } else {
          el.style.display = 'none'
        }
      }
    })
    
    // v-permission-any: 多个权限中满足任意一个即可
    app.directive('permission-any', {
      mounted(el, binding) {
        const { value } = binding
        const { hasAnyPermission } = require('./permissionService.js')
        
        // 检查是否为数组
        if (!Array.isArray(value) || value.length === 0) {
          console.warn('v-permission-any指令需要提供有效的权限数组')
          el.style.display = 'none'
          return
        }
        
        // 检查用户是否有任意一个权限
        if (!hasAnyPermission(value)) {
          el.style.display = 'none'
        }
      },
      updated(el, binding) {
        const { value } = binding
        const { hasAnyPermission } = require('./permissionService.js')
        
        if (!Array.isArray(value) || value.length === 0) {
          el.style.display = 'none'
          return
        }
        
        if (hasAnyPermission(value)) {
          el.style.display = ''
        } else {
          el.style.display = 'none'
        }
      }
    })
    
    // v-role: 基于角色控制元素显示
    app.directive('role', {
      mounted(el, binding) {
        const { value } = binding
        const { hasRole } = require('./permissionService.js')
        
        if (!value || typeof value !== 'string') {
          console.warn('v-role指令需要提供有效的角色字符串')
          el.style.display = 'none'
          return
        }
        
        if (!hasRole(value)) {
          el.style.display = 'none'
        }
      },
      updated(el, binding) {
        const { value } = binding
        const { hasRole } = require('./permissionService.js')
        
        if (!value || typeof value !== 'string') {
          el.style.display = 'none'
          return
        }
        
        if (hasRole(value)) {
          el.style.display = ''
        } else {
          el.style.display = 'none'
        }
      }
    })
  }
}

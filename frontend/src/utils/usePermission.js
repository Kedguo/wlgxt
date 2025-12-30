// 权限检查组合式函数
import { computed } from 'vue'
import { 
  hasPermission as hasPermissionUtil, 
  hasAnyPermission as hasAnyPermissionUtil, 
  hasAllPermissions as hasAllPermissionsUtil,
  hasRole as hasRoleUtil,
  getUserRole as getUserRoleUtil,
  getCurrentRoleName as getCurrentRoleNameUtil
} from './permissionService.js'
import { ROLES } from './permissionConfig.js'

// 权限检查组合式函数
export function usePermission() {
  // 检查单个权限
  const hasPermission = (permission) => {
    return hasPermissionUtil(permission)
  }
  
  // 检查多个权限中的任意一个
  const hasAnyPermission = (permissions) => {
    return hasAnyPermissionUtil(permissions)
  }
  
  // 检查多个权限中的全部
  const hasAllPermissions = (permissions) => {
    return hasAllPermissionsUtil(permissions)
  }
  
  // 检查角色
  const hasRole = (role) => {
    return hasRoleUtil(role)
  }
  
  // 获取当前用户角色
  const userRole = computed(() => {
    return getUserRoleUtil()
  })
  
  // 获取当前用户角色名称
  const roleName = computed(() => {
    return getCurrentRoleNameUtil()
  })
  
  // 检查是否为管理员
  const isAdmin = computed(() => {
    return hasRoleUtil(ROLES.ADMIN)
  })
  
  // 检查是否为客户
  const isClient = computed(() => {
    return hasRoleUtil(ROLES.CLIENT)
  })
  
  // 检查是否为渠道商
  const isChannel = computed(() => {
    return hasRoleUtil(ROLES.CHANNEL)
  })
  
  return {
    hasPermission,
    hasAnyPermission,
    hasAllPermissions,
    hasRole,
    userRole,
    roleName,
    isAdmin,
    isClient,
    isChannel
  }
}

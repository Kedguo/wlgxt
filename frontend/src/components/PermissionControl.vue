<template>
  <div v-if="hasAccess">
    <slot></slot>
  </div>
  <div v-else-if="fallback">
    <slot name="fallback">{{ fallbackText }}</slot>
  </div>
</template>

<script>
import { computed } from 'vue'
import { 
  hasPermission, 
  hasAnyPermission, 
  hasAllPermissions, 
  hasRole 
} from '../utils/permissionService.js'

export default {
  name: 'PermissionControl',
  props: {
    // 单个权限
    permission: {
      type: String,
      default: ''
    },
    // 多个权限（满足任意一个即可）
    anyOf: {
      type: Array,
      default: () => []
    },
    // 多个权限（需要满足全部）
    allOf: {
      type: Array,
      default: () => []
    },
    // 角色
    role: {
      type: String,
      default: ''
    },
    // 是否显示无权限时的回退内容
    fallback: {
      type: Boolean,
      default: false
    },
    // 无权限时的提示文本
    fallbackText: {
      type: String,
      default: '您无权限访问此内容'
    }
  },
  setup(props) {
    // 计算是否有权限访问
    const hasAccess = computed(() => {
      // 检查权限
      if (props.permission && !hasPermission(props.permission)) {
        return false
      }
      
      // 检查任意权限
      if (props.anyOf.length > 0 && !hasAnyPermission(props.anyOf)) {
        return false
      }
      
      // 检查所有权限
      if (props.allOf.length > 0 && !hasAllPermissions(props.allOf)) {
        return false
      }
      
      // 检查角色
      if (props.role && !hasRole(props.role)) {
        return false
      }
      
      return true
    })
    
    return {
      hasAccess
    }
  }
}
</script>

<style scoped>
/* 可根据需要添加样式 */
</style>

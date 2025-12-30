<template>
  <el-container class="permission-error-container">
    <el-main class="error-content">
      <div class="error-icon">
        <el-icon class="error-icon-large"><no-access /></el-icon>
      </div>
      <h1 class="error-title">抱歉，您没有权限访问此页面</h1>
      <p class="error-message">
        您当前的用户角色没有足够的权限访问请求的资源。请联系管理员获取适当的权限或返回首页。
      </p>
      <div class="error-actions">
        <el-button type="primary" @click="goToDashboard">返回首页</el-button>
        <el-button @click="goBack">返回上一页</el-button>
      </div>
      <div class="error-details" v-if="errorDetails">
        <h3 class="details-title">访问详情</h3>
        <el-descriptions :column="1">
          <el-descriptions-item label="访问路径">{{ errorDetails.path }}</el-descriptions-item>
          <el-descriptions-item label="需要权限">{{ errorDetails.requiredPermission }}</el-descriptions-item>
          <el-descriptions-item label="当前角色">{{ errorDetails.currentRole }}</el-descriptions-item>
          <el-descriptions-item label="访问时间">{{ errorDetails.timestamp }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-main>
  </el-container>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCurrentRoleName } from '../utils/permissionService.js'
import { Document, User, Setting } from '@element-plus/icons-vue'

// 自定义无权限访问图标组件
const NoAccess = {
  name: 'NoAccess',
  template: `
    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="100" height="100">
      <circle cx="12" cy="12" r="10" fill="none" stroke="#f56c6c" stroke-width="2"/>
      <path d="M15 9L9 15M9 9l6 6" stroke="#f56c6c" stroke-width="2" stroke-linecap="round"/>
    </svg>
  `
}

export default {
  name: 'PermissionError',
  components: {
    NoAccess,
    Document,
    User,
    Setting
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const errorDetails = ref(null)
    
    // 返回首页
    const goToDashboard = () => {
      router.push('/dashboard')
    }
    
    // 返回上一页
    const goBack = () => {
      if (window.history.length > 1) {
        router.back()
      } else {
        router.push('/dashboard')
      }
    }
    
    // 初始化错误详情
    const initErrorDetails = () => {
      // 从路由参数获取错误信息
      const { path, requiredPermission } = route.params
      
      errorDetails.value = {
        path: path || window.location.pathname,
        requiredPermission: requiredPermission || '未知权限',
        currentRole: getCurrentRoleName(),
        timestamp: new Date().toLocaleString('zh-CN')
      }
      
      // 记录无权限访问日志
      console.warn('无权限访问:', errorDetails.value)
    }
    
    onMounted(() => {
      initErrorDetails()
    })
    
    return {
      goToDashboard,
      goBack,
      errorDetails
    }
  }
}
</script>

<style scoped>
.permission-error-container {
  height: 100vh;
  background-color: #f5f7fa;
  display: flex;
  justify-content: center;
  align-items: center;
}

.error-content {
  text-align: center;
  max-width: 600px;
  padding: 40px;
  background-color: #fff;
  border-radius: 10px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.error-icon {
  margin-bottom: 30px;
}

.error-icon-large {
  font-size: 120px;
  color: #f56c6c;
  animation: shake 0.6s;
}

.error-title {
  font-size: 28px;
  color: #303133;
  margin-bottom: 16px;
  font-weight: 600;
}

.error-message {
  font-size: 16px;
  color: #606266;
  line-height: 1.8;
  margin-bottom: 30px;
}

.error-actions {
  margin-bottom: 30px;
}

.error-actions .el-button {
  margin: 0 10px;
  padding: 12px 24px;
  font-size: 16px;
}

.error-details {
  text-align: left;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 6px;
}

.details-title {
  font-size: 18px;
  color: #303133;
  margin-bottom: 16px;
  font-weight: 500;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  10%, 30%, 50%, 70%, 90% { transform: translateX(-10px); }
  20%, 40%, 60%, 80% { transform: translateX(10px); }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .error-content {
    padding: 30px 20px;
    margin: 20px;
  }
  
  .error-icon-large {
    font-size: 80px;
  }
  
  .error-title {
    font-size: 24px;
  }
  
  .error-message {
    font-size: 14px;
  }
  
  .error-actions .el-button {
    display: block;
    margin: 10px auto;
    width: 80%;
  }
}
</style>

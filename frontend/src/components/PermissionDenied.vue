<template>
  <div class="permission-denied">
    <div class="permission-denied-content">
      <div class="icon-container">
        <el-icon :size="80" class="icon-no-permission">
          <i class="el-icon-lock" />
        </el-icon>
      </div>
      <h2 class="title">权限不足</h2>
      <p class="message">{{ message || '抱歉，您没有足够的权限访问此功能。请联系管理员获取更高权限。' }}</p>
      <div class="actions">
        <el-button type="primary" @click="handleGoBack" size="large">返回上一页</el-button>
        <el-button @click="handleGoHome" size="large">返回首页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

// 接收自定义消息
const props = defineProps({
  message: {
    type: String,
    default: ''
  }
})

// 返回上一页
const handleGoBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/dashboard')
    ElMessage.info('您已返回首页')
  }
}

// 返回首页
const handleGoHome = () => {
  router.push('/dashboard')
}
</script>

<style scoped>
.permission-denied {
  min-height: calc(100vh - 120px);
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
  padding: 40px 20px;
}

.permission-denied-content {
  text-align: center;
  background-color: #fff;
  border-radius: 8px;
  padding: 60px 40px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  max-width: 500px;
  width: 100%;
}

.icon-container {
  margin-bottom: 30px;
}

.icon-no-permission {
  color: #f56c6c;
  opacity: 0.8;
}

.title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 16px;
  font-weight: 500;
}

.message {
  font-size: 16px;
  color: #606266;
  margin-bottom: 40px;
  line-height: 1.6;
}

.actions {
  display: flex;
  justify-content: center;
  gap: 20px;
}

@media (max-width: 768px) {
  .permission-denied-content {
    padding: 40px 20px;
  }
  
  .actions {
    flex-direction: column;
    gap: 15px;
  }
  
  .actions .el-button {
    width: 100%;
  }
}
</style>
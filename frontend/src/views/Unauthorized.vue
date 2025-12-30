<template>
  <div class="unauthorized-page">
    <PermissionError
      :title="pageTitle"
      :message="pageMessage"
      :details="errorDetails"
      :showDetails="showDetails"
      :footerText="footerText"
      :onBack="handleBack"
      :contactSupport="true"
    />
  </div>
</template>

<script>
import PermissionError from '@/components/PermissionError.vue';
import { fetchUserPermissions } from '@/utils/permissionService';

export default {
  name: 'Unauthorized',
  components: {
    PermissionError
  },
  data() {
    return {
      pageTitle: '权限不足',
      pageMessage: '抱歉，您没有权限访问此页面',
      errorDetails: '',
      showDetails: false,
      footerText: '如果您认为这是一个错误，请联系管理员申请权限'
    };
  },
  created() {
    // 从URL参数中获取错误信息
    this.extractErrorInfo();
    
    // 记录访问日志
    this.logUnauthorizedAccess();
  },
  methods: {
    extractErrorInfo() {
      try {
        // 获取URL查询参数
        const params = new URLSearchParams(window.location.search);
        
        // 获取权限相关信息
        const permission = params.get('permission');
        const path = params.get('path') || this.$route.query.path;
        const reason = params.get('reason');
        
        // 如果有权限信息，显示更详细的错误信息
        if (permission) {
          this.errorDetails = `缺少权限: ${permission}`;
          this.showDetails = true;
        }
        
        // 如果有路径信息，记录尝试访问的路径
        if (path) {
          this.errorDetails += (this.errorDetails ? '\n' : '') + `尝试访问: ${path}`;
          this.showDetails = true;
        }
        
        // 如果有具体原因，显示原因
        if (reason) {
          this.errorDetails += (this.errorDetails ? '\n' : '') + `原因: ${reason}`;
          this.showDetails = true;
        }
      } catch (error) {
        console.error('解析错误信息失败:', error);
      }
    },
    
    async handleRetry() {
      try {
        // 刷新权限缓存
        await fetchUserPermissions();
        
        // 尝试重新访问之前的页面
        const path = this.$route.query.path;
        if (path) {
          this.$router.push(path);
        } else {
          // 如果没有路径信息，刷新当前页面
          this.$router.go(0);
        }
      } catch (error) {
        console.error('重试操作失败:', error);
      }
    },
    
    handleBack() {
      // 尝试返回上一页
      if (window.history.length > 1) {
        this.$router.back();
      } else {
        // 如果没有历史记录，跳转到首页
        this.$router.push('/');
      }
    },
    
    logUnauthorizedAccess() {
      try {
        // 获取尝试访问的URL
        const targetUrl = this.$route.query.path || window.location.href;
        const userInfo = localStorage.getItem('userInfo');
        let username = '未知用户';
        
        if (userInfo) {
          try {
            const user = JSON.parse(userInfo);
            username = user.username || user.name || username;
          } catch (e) {
            // 忽略解析错误
          }
        }
        
        // 记录未授权访问日志
        console.warn(`未授权访问尝试: 用户=${username}, 目标=${targetUrl}, 时间=${new Date().toISOString()}`);
        
        // 可以选择发送到服务器端记录
        try {
          fetch('/api/logs/unauthorized', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json'
            },
            body: JSON.stringify({
              username,
              targetUrl,
              timestamp: new Date().toISOString(),
              userAgent: navigator.userAgent
            })
          }).catch(e => console.warn('发送未授权访问日志失败:', e));
        } catch (e) {
          // 忽略网络错误
        }
      } catch (error) {
        console.error('记录未授权访问失败:', error);
      }
    }
  }
};
</script>

<style scoped>
.unauthorized-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f8f9fa;
}

/* 可以根据需要添加更多样式 */
</style>

<template>
  <div class="permission-error-container">
    <div class="permission-error-card">
      <div class="error-icon">
        <i class="error-icon-inner"></i>
      </div>
      
      <h2 class="error-title">{{ title || '权限不足' }}</h2>
      
      <p class="error-message">{{ message || '抱歉，您没有权限访问此功能' }}</p>
      
      <div class="error-details" v-if="showDetails && details">
        <p class="details-text">{{ details }}</p>
      </div>
      
      <div class="error-actions">
        <button 
          v-if="onRetry" 
          class="btn-retry" 
          @click="handleRetry"
          :disabled="isLoading"
        >
          <span v-if="isLoading">重试中...</span>
          <span v-else>重试</span>
        </button>
        
        <button 
          v-if="onBack" 
          class="btn-back" 
          @click="handleBack"
        >
          返回
        </button>
        
        <button 
          v-if="contactSupport" 
          class="btn-support" 
          @click="handleContactSupport"
        >
          联系管理员
        </button>
      </div>
      
      <div class="error-footer" v-if="footerText">
        <small>{{ footerText }}</small>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PermissionError',
  props: {
    title: {
      type: String,
      default: null
    },
    message: {
      type: String,
      default: null
    },
    details: {
      type: String,
      default: null
    },
    showDetails: {
      type: Boolean,
      default: false
    },
    footerText: {
      type: String,
      default: null
    },
    contactSupport: {
      type: Boolean,
      default: true
    },
    onRetry: {
      type: Function,
      default: null
    },
    onBack: {
      type: Function,
      default: null
    }
  },
  data() {
    return {
      isLoading: false
    }
  },
  methods: {
    async handleRetry() {
      if (!this.onRetry || this.isLoading) return;
      
      this.isLoading = true;
      try {
        await this.onRetry();
      } catch (error) {
        console.error('重试操作失败:', error);
      } finally {
        this.isLoading = false;
      }
    },
    
    handleBack() {
      if (this.onBack) {
        this.onBack();
      } else {
        // 默认行为：返回上一页或首页
        if (window.history.length > 1) {
          window.history.back();
        } else {
          window.location.hash = '#/';
        }
      }
    },
    
    handleContactSupport() {
      // 可以通过邮件或其他方式联系管理员
      const adminEmail = process.env.VUE_APP_ADMIN_EMAIL || 'admin@example.com';
      const subject = encodeURIComponent('权限申请 - ' + document.title);
      const body = encodeURIComponent('我需要申请访问以下功能的权限:\n\n页面: ' + window.location.href);
      
      // 尝试打开邮件客户端
      window.location.href = `mailto:${adminEmail}?subject=${subject}&body=${body}`;
    }
  }
}
</script>

<style scoped>
.permission-error-container {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  background-color: #f8f9fa;
}

.permission-error-card {
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  padding: 2.5rem;
  max-width: 500px;
  width: 100%;
  text-align: center;
  transition: transform 0.3s ease;
}

.permission-error-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
}

.error-icon {
  width: 80px;
  height: 80px;
  background-color: #fee;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 1.5rem;
}

.error-icon-inner {
  width: 40px;
  height: 40px;
  border: 4px solid #e53e3e;
  border-radius: 50%;
  position: relative;
}

.error-icon-inner::after {
  content: '×';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 28px;
  font-weight: bold;
  color: #e53e3e;
  line-height: 1;
}

.error-title {
  font-size: 1.875rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 1rem;
}

.error-message {
  font-size: 1.125rem;
  color: #4a5568;
  margin-bottom: 1.5rem;
  line-height: 1.6;
}

.error-details {
  background-color: #f7fafc;
  border-left: 4px solid #cbd5e0;
  padding: 1rem;
  margin-bottom: 1.5rem;
  text-align: left;
}

.details-text {
  font-size: 1rem;
  color: #718096;
  margin: 0;
}

.error-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  justify-content: center;
  margin-bottom: 1rem;
}

.btn-retry,
.btn-back,
.btn-support {
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  border: none;
  outline: none;
  min-width: 120px;
}

.btn-retry {
  background-color: #3182ce;
  color: white;
}

.btn-retry:hover:not(:disabled) {
  background-color: #2c5282;
  transform: translateY(-1px);
}

.btn-retry:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.btn-back {
  background-color: #e2e8f0;
  color: #4a5568;
}

.btn-back:hover {
  background-color: #cbd5e0;
  transform: translateY(-1px);
}

.btn-support {
  background-color: #48bb78;
  color: white;
}

.btn-support:hover {
  background-color: #38a169;
  transform: translateY(-1px);
}

.error-footer {
  margin-top: 1.5rem;
  color: #a0aec0;
}

/* 响应式设计 */
@media (max-width: 640px) {
  .permission-error-container {
    padding: 1rem;
  }
  
  .permission-error-card {
    padding: 2rem 1.5rem;
  }
  
  .error-title {
    font-size: 1.5rem;
  }
  
  .error-message {
    font-size: 1rem;
  }
  
  .error-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .btn-retry,
  .btn-back,
  .btn-support {
    width: 100%;
  }
}
</style>

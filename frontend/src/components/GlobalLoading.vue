<template>
  <transition name="fade">
    <div v-if="visible" class="global-loading">
      <div class="loading-content">
        <el-spinner size="40" type="line" :stroke-width="3" color="var(--primary-color)" />
        <p v-if="text" class="loading-text">{{ text }}</p>
      </div>
    </div>
  </transition>
</template>

<script>
export default {
  name: 'GlobalLoading',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    text: {
      type: String,
      default: '加载中...'
    }
  }
}
</script>

<style scoped>
.global-loading {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.loading-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-md);
  background-color: var(--card-background);
  padding: var(--space-xl);
  border-radius: var(--border-radius-large);
  box-shadow: var(--box-shadow-base);
  min-width: 200px;
}

.loading-text {
  color: var(--text-primary);
  font-size: 14px;
  margin: 0;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity var(--transition-base);
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>

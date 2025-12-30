<template>
  <div class="risk-audit-container">
    <el-tabs v-model="activeTab" type="border-card" @tab-click="handleTabClick">
        <el-tab-pane label="企业审核" name="company-audit"></el-tab-pane>
        <el-tab-pane label="AI模型对话" name="model-chat"></el-tab-pane>
      </el-tabs>
    <!-- 内容区域 -->
    <el-card class="content-card" v-if="activeTab">
      <component :is="currentComponent" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import CompanyAudit from './CompanyAudit.vue'
import AIModelChat from './AIModelChat.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref(route.path.split('/')[2] || 'company-audit')

// 根据当前激活的标签页显示对应的组件
const currentComponent = computed(() => {
  if (activeTab.value === 'company-audit') {
    return CompanyAudit
  } else if (activeTab.value === 'model-chat') {
    return AIModelChat
  }
  return null
})

// 监听路由变化，同步更新标签页
watch(
  () => route.path,
  (newPath) => {
    const currentTab = newPath.split('/')[2]
    if (currentTab) {
      activeTab.value = currentTab
    }
  }
)

// 处理标签页点击事件
const handleTabClick = (tab) => {
  const tabName = tab.props.name
  router.push(`/risk-audit/${tabName}`)
}
</script>

<style scoped>
.risk-audit-container {
  height: 100%;
  padding: 15px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.el-tabs {
  flex: 0 0 auto;
}

.content-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: calc(100% - 64px);
}

.el-card__body {
  padding: 0;
  height: 100%;
  overflow: auto;
}
</style>
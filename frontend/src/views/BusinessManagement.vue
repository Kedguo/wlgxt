<template>
  <div class="business-management">
    <!-- 子菜单导航 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="渠道管理" name="channel"></el-tab-pane>
      <el-tab-pane label="佣金结算" name="commission"></el-tab-pane>
    </el-tabs>
    
    <!-- 主内容区域 -->
    <el-card shadow="hover" style="margin-top: 20px;">
      <router-view />
    </el-card>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

export default {
  name: 'BusinessManagement',
  setup() {
    const activeTab = ref('channel')
    const router = useRouter()
    
    // 处理标签页切换
    const handleTabChange = (tabName) => {
      activeTab.value = tabName
      // 根据选中的标签页进行路由跳转
      router.push(`/business/${tabName}`)
    }
    
    // 初始化时根据路由设置激活的标签页
    const initActiveTab = () => {
      const currentPath = router.currentRoute.value.path
      if (currentPath.includes('/business/commission')) {
        activeTab.value = 'commission'
      } else {
        activeTab.value = 'channel'
      }
    }
    
    // 组件挂载时初始化
    initActiveTab()
    
    return {
      activeTab,
      handleTabChange
    }
  }
}
</script>

<style scoped>
.business-management {
  padding: 20px;
}
</style>
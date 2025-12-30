<template>
  <div class="sys-management">
    <!-- 子菜单导航 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="用户管理" name="user"></el-tab-pane>
      <el-tab-pane label="角色管理" name="role"></el-tab-pane>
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
  name: 'SysManagement',
  setup() {
    const activeTab = ref('user')
    const router = useRouter()
    
    // 处理标签页切换
    const handleTabChange = (tabName) => {
      activeTab.value = tabName
      // 根据选中的标签页进行路由跳转
      router.push(`/sys/${tabName}`)
    }
    
    // 初始化时根据路由设置激活的标签页
    const initActiveTab = () => {
      const currentPath = router.currentRoute.value.path
      if (currentPath.includes('/sys/role')) {
        activeTab.value = 'role'
      } else {
        activeTab.value = 'user'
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
.sys-management {
  padding: 20px;
}
</style>
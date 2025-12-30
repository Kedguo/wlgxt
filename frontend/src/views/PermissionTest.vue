<template>
  <el-container>
    <el-header>
      <h2>权限控制测试页面</h2>
      <p>当前角色：{{ roleName }}</p>
    </el-header>
    <el-main>
      <el-card class="mb-4">
        <div slot="header">
          <span>角色切换测试</span>
        </div>
        <el-form :inline="true" label-position="right">
          <el-form-item label="切换角色：">
            <el-select v-model="selectedRole" placeholder="选择角色" @change="changeRole">
              <el-option label="管理员" value="admin"></el-option>
              <el-option label="客户" value="client"></el-option>
              <el-option label="渠道商" value="channel"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveRole">保存角色设置</el-button>
          </el-form-item>
          <el-form-item>
            <el-button @click="refreshPage">刷新页面查看效果</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="mb-4">
        <div slot="header">
          <span>指令方式权限控制示例</span>
        </div>
        <div class="demo-content">
          <!-- 使用权限指令 -->
          <el-button v-permission="'system:user:manage'" type="primary" class="mr-2">
            管理员可见按钮（v-permission）
          </el-button>
          <el-button v-permission="'client:task:view'" type="success" class="mr-2">
            客户可见按钮（v-permission）
          </el-button>
          <el-button v-permission="'channel:commission:view'" type="info" class="mr-2">
            渠道商可见按钮（v-permission）
          </el-button>
        </div>
      </el-card>

      <el-card class="mb-4">
        <div slot="header">
          <span>组件方式权限控制示例</span>
        </div>
        <div class="demo-content">
          <!-- 使用权限控制组件 -->
          <PermissionControl permission="system:user:manage">
            <el-button type="primary" class="mr-2">
              管理员可见按钮（PermissionControl）
            </el-button>
          </PermissionControl>
          <PermissionControl role="client">
            <el-button type="success" class="mr-2">
              客户可见按钮（PermissionControl）
            </el-button>
          </PermissionControl>
          <PermissionControl role="channel">
            <el-button type="info" class="mr-2">
              渠道商可见按钮（PermissionControl）
            </el-button>
          </PermissionControl>
        </div>
      </el-card>

      <el-card class="mb-4">
        <div slot="header">
          <span>组合式API权限控制示例</span>
        </div>
        <div class="demo-content">
          <el-button 
            v-if="isAdmin" 
            type="primary" 
            class="mr-2"
          >
            管理员可见按钮（usePermission）
          </el-button>
          <el-button 
            v-if="isClient" 
            type="success" 
            class="mr-2"
          >
            客户可见按钮（usePermission）
          </el-button>
          <el-button 
            v-if="isChannel" 
            type="info" 
            class="mr-2"
          >
            渠道商可见按钮（usePermission）
          </el-button>
        </div>
      </el-card>

      <el-card class="mb-4">
        <div slot="header">
          <span>功能模块权限示例</span>
        </div>
        <div class="demo-content">
          <div class="mb-4">
            <h4>系统管理模块</h4>
            <PermissionControl permission="system:user:manage">
              <el-button type="primary" class="mr-2">用户管理</el-button>
            </PermissionControl>
            <PermissionControl permission="system:role:manage">
              <el-button type="primary" class="mr-2">角色管理</el-button>
            </PermissionControl>
          </div>
          <div class="mb-4">
            <h4>客户功能模块</h4>
            <PermissionControl permission="client:task:publish">
              <el-button type="success" class="mr-2">发布任务</el-button>
            </PermissionControl>
            <PermissionControl permission="client:settlement:view">
              <el-button type="success" class="mr-2">查看结算记录</el-button>
            </PermissionControl>
          </div>
          <div class="mb-4">
            <h4>渠道商功能模块</h4>
            <PermissionControl permission="channel:commission:view">
              <el-button type="info" class="mr-2">查看佣金</el-button>
            </PermissionControl>
            <PermissionControl permission="channel:invoice:upload">
              <el-button type="info" class="mr-2">上传发票</el-button>
            </PermissionControl>
          </div>
        </div>
      </el-card>
    </el-main>
  </el-container>
</template>

<script>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { usePermission } from '../utils/usePermission.js'
import PermissionControl from '../components/PermissionControl.vue'
import { setUserInfo } from '../utils/permissionService.js'
import { ROLES } from '../utils/permissionConfig.js'

export default {
  name: 'PermissionTest',
  components: {
    PermissionControl
  },
  setup() {
    const { 
      isAdmin, 
      isClient, 
      isChannel,
      roleName 
    } = usePermission()
    
    const selectedRole = ref('')
    
    // 切换角色
    const changeRole = () => {
      console.log('切换角色为:', selectedRole.value)
    }
    
    // 保存角色设置
    const saveRole = () => {
      if (!selectedRole.value) {
        ElMessage.warning('请选择角色')
        return
      }
      
      // 保存角色到本地存储
      localStorage.setItem('userRole', selectedRole.value)
      
      // 更新用户信息
      const userInfo = {
        name: getRoleDisplayName(selectedRole.value),
        role: selectedRole.value
      }
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
      setUserInfo(userInfo)
      
      ElMessage.success('角色设置已保存，请刷新页面查看效果')
    }
    
    // 获取角色显示名称
    const getRoleDisplayName = (role) => {
      switch (role) {
        case ROLES.ADMIN:
          return '管理员'
        case ROLES.CLIENT:
          return '客户'
        case ROLES.CHANNEL:
          return '渠道商'
        default:
          return '未知角色'
      }
    }
    
    // 刷新页面
    const refreshPage = () => {
      window.location.reload()
    }
    
    // 初始化选中的角色
    const initSelectedRole = () => {
      const currentRole = localStorage.getItem('userRole')
      if (currentRole) {
        selectedRole.value = currentRole
      }
    }
    
    // 初始化
    initSelectedRole()
    
    return {
      isAdmin,
      isClient,
      isChannel,
      roleName,
      selectedRole,
      changeRole,
      saveRole,
      refreshPage
    }
  }
}
</script>

<style scoped>
.mb-4 {
  margin-bottom: 20px;
}
.mr-2 {
  margin-right: 10px;
}
.demo-content {
  padding: 20px;
}
</style>

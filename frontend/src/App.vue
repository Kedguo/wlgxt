<template>
  <div id="app">
    <!-- 全局加载组件 -->
    <global-loading 
      v-if="isAnyLoading" 
      :text="loadingText"
    />
    
    <!-- 根据是否登录显示不同布局 -->
    <template v-if="isLoggedIn">
      <el-container>
        <el-header>
          <div class="header-content">
            <h1>微灵工</h1>
            <div class="user-info">
              <el-dropdown @command="handleDropdownCommand">
                <span class="el-dropdown-link">
                  {{ user.name }} <el-icon class="el-icon--right"><arrow-down /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="personalCenter">个人中心</el-dropdown-item>
                    <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </el-header>
        <el-container>
          <el-aside width="200px">
            <el-menu
              :default-active="activeMenu"
              class="el-menu-vertical-demo"
              @select="handleMenuSelect"
            >
              <!-- 动态渲染菜单 -->
              <template v-for="menu in menuList" :key="menu.key">
                <!-- 无子菜单的菜单项 -->
                <el-menu-item v-if="!menu.children || menu.children.length === 0" :index="menu.key">
                  <template v-if="menu.key === 'dashboard'">
                    <el-icon><data-analysis /></el-icon>
                    <span>{{ menu.label }}</span>
                  </template>
                  <template v-else-if="menu.icon === 'office-building'">
                    <el-icon><office-building /></el-icon>
                    <span>{{ menu.label }}</span>
                  </template>
                  <template v-else-if="menu.icon === 'user'">
                    <el-icon><user /></el-icon>
                    <span>{{ menu.label }}</span>
                  </template>
                  <template v-else-if="menu.icon === 'document'">
                    <el-icon><document /></el-icon>
                    <span>{{ menu.label }}</span>
                  </template>
                  <template v-else-if="menu.icon === 'list'">
                    <el-icon><list /></el-icon>
                    <span>{{ menu.label }}</span>
                  </template>
                  <template v-else-if="menu.icon === 'ticket'">
                    <el-icon><ticket /></el-icon>
                    <span>{{ menu.label }}</span>
                  </template>
                  <template v-else-if="menu.icon === 'money'">
                    <el-icon><money /></el-icon>
                    <span>{{ menu.label }}</span>
                  </template>
                  <template v-else-if="menu.icon === 'setting'">
                    <el-icon><setting /></el-icon>
                    <span>{{ menu.label }}</span>
                  </template>
                </el-menu-item>
                
                <!-- 有子菜单的菜单项 -->
                <el-sub-menu v-else :index="menu.key">
                  <template #title>
                    <template v-if="menu.icon === 'office-building'">
                      <el-icon><office-building /></el-icon>
                    </template>
                    <template v-else-if="menu.icon === 'user'">
                      <el-icon><user /></el-icon>
                    </template>
                    <template v-else-if="menu.icon === 'document'">
                      <el-icon><document /></el-icon>
                    </template>
                    <template v-else-if="menu.icon === 'list'">
                      <el-icon><list /></el-icon>
                    </template>
                    <template v-else-if="menu.icon === 'ticket'">
                      <el-icon><ticket /></el-icon>
                    </template>
                    <template v-else-if="menu.icon === 'money'">
                      <el-icon><money /></el-icon>
                    </template>
                    <template v-else-if="menu.icon === 'setting'">
                      <el-icon><setting /></el-icon>
                    </template>
                    <span>{{ menu.label }}</span>
                  </template>
                  <el-menu-item 
                    v-for="subMenu in menu.children" 
                    :key="subMenu.key" 
                    :index="subMenu.key"
                  >
                    {{ subMenu.label }}
                  </el-menu-item>
                </el-sub-menu>
              </template>
            </el-menu>
          </el-aside>
          <el-main>
            <router-view />
          </el-main>
        </el-container>
      </el-container>
    </template>
    <!-- 未登录时直接显示路由内容（登录页面） -->
    <template v-else>
      <router-view />
    </template>
  </div>
</template>

<script>
import { ref, computed, onMounted, inject } from 'vue'
import { useRouter } from 'vue-router'
import { 
  OfficeBuilding, 
  User, 
  Document, 
  List, 
  Ticket, 
  Money, 
  Setting, 
  ArrowDown, 
  Check,
  DataAnalysis
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getAccessibleMenus } from './utils/menuService.js'
import { setUserInfo, initializePermissionService } from './utils/permissionService.js'
import GlobalLoading from './components/GlobalLoading.vue'
import loadingService from './utils/loadingService.js'

export default {
  name: 'App',
  components: {
    OfficeBuilding,
    User,
    Document,
    List,
    Ticket,
    Money,
    Setting,
    ArrowDown,
    Check,
    DataAnalysis,
    GlobalLoading
  },
  setup() {
    const router = useRouter()
    const user = ref({})
    const isLoggedIn = computed(() => {
      // 修改为检查token是否存在，而不是user.value.token
      return localStorage.getItem('token') && user.value
    })
    const menuList = ref([])
    
    // 计算当前激活的菜单
    const activeMenu = computed(() => {
      return router.currentRoute.value.path.split('/').slice(-1)[0] || 'dashboard'
    })
    
    // 计算是否有任何加载状态正在显示
    const isAnyLoading = computed(() => {
      return loadingService.isAnyLoading()
    })
    
    // 获取当前加载的文本
    const loadingText = computed(() => {
      const defaultLoading = loadingService.getLoading()
      return defaultLoading ? defaultLoading.options.text : '加载中...'
    })
    
    // 菜单key到路由路径的映射
    const menuKeyToRoute = {
      'dashboard': '/dashboard',
      '1-1': '/register',
      '1-2': '/risk-audit',
      '1-3': '/company-audit',
      '1-4': '/company/user-center',
      '2-1': '/freelancer',
      '2-2': '/freelancer/whitelist',
      '3-1': '/task',
      '3-2': '/task-claim',
      '3-3': '/task-claim/sign-query',
      '4-1': '/batch-settlement',
      '4-2': '/settlement',
      '4-3': '/settlement/delivery',
      '4-4': '/settlement/acceptance',
      '5-1': '/invoice/info',
      '5-2': '/invoice/issue',
      '5-3': '/invoice/query-download',
      '5-4': '/invoice/upload',
      '6-1': '/fund/flow',
      '6-2': '/fund/receipt',
      '6-3': '/fund/receipt-upload',
      '7-1': '/contract',
      '8-1': '/sys/user',
      '8-2': '/sys/role',
      '9-1': '/business/channel',
      '9-2': '/business/commission'
    }
    
    // 处理菜单选择
    const handleMenuSelect = (key) => {
      // 查找对应的路由路径
      const routePath = menuKeyToRoute[key]
      if (routePath) {
        router.push(routePath)
      } else {
        console.warn(`未找到菜单key ${key} 对应的路由路径`)
      }
    }
    
    // 处理下拉菜单命令
    const handleDropdownCommand = (command) => {
      if (command === 'personalCenter') {
        router.push('/personalCenter')
      } else if (command === 'logout') {
        // 清除用户信息并跳转到登录页
        user.value = {}
        localStorage.removeItem('token')
        sessionStorage.removeItem('token')
        clearUserInfo()
        router.push('/login')
        ElMessage.success('退出登录成功')
      }
    }
    
    onMounted(async () => {
      // 初始化权限服务
      await initializePermissionService();
      
      // 从localStorage或sessionStorage获取用户信息
      let savedUserInfo = localStorage.getItem('userInfo')
      if (!savedUserInfo) {
        savedUserInfo = sessionStorage.getItem('userInfo')
      }
      
      if (savedUserInfo) {
        try {
          user.value = JSON.parse(savedUserInfo)
          setUserInfo(user.value)
          
          // 获取可访问的菜单
          menuList.value = getAccessibleMenus()
        } catch (e) {
          console.error('解析用户信息失败', e)
          user.value = {}
        }
      }
    })
    
    return {
      user,
      isLoggedIn,
      menuList,
      activeMenu,
      handleMenuSelect,
      handleDropdownCommand,
      isAnyLoading,
      loadingText
    }
  }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
  height: 100vh;
}

.el-container {
  height: 100vh;
}

.el-header {
  background-color: #409eff;
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.header-content h1 {
  margin: 0;
  font-size: 20px;
}

.user-info {
  color: white;
}

.el-dropdown-link {
  color: white;
  cursor: pointer;
}

.el-aside {
  background-color: #545c64;
}

.el-menu {
  background-color: #545c64;
  color: white;
}

.el-menu-vertical-demo:not(.el-menu--collapse) {
  width: 200px;
  min-height: 400px;
}

.el-menu-item {
  color: white;
}

.el-menu-item:hover {
  background-color: #616a72;
}

.el-sub-menu__title {
  color: white;
}

.el-sub-menu__title:hover {
  background-color: #616a72;
}

.el-main {
  padding: 20px;
}

/* 统一按钮样式 */
.custom-btn {
  display: inline-block;
  padding: 6px 16px;
  margin-right: 8px;
  border: 1px solid #dcdfe6;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  line-height: 1;
  text-align: center;
  white-space: nowrap;
  vertical-align: middle;
  cursor: pointer;
  transition: all 0.3s;
  text-decoration: none;
}

/* 主按钮样式 */
.custom-btn-primary {
  color: #fff;
  background-color: #409eff;
  border-color: #409eff;
}

.custom-btn-primary:hover {
  background-color: #66b1ff;
  border-color: #66b1ff;
}

/* 次要按钮样式 */
.custom-btn-default {
  color: #606266;
  background-color: #fff;
  border-color: #dcdfe6;
}

.custom-btn-default:hover {
  color: #409eff;
  border-color: #c6e2ff;
  background-color: #ecf5ff;
}

/* 标签式按钮组 */
.btn-group {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

/* 表格操作列中的标签按钮 */
.table-btn {
  padding: 4px 12px;
  margin-right: 6px;
  border-radius: 16px;
  font-size: 13px;
}

/* Element Plus 按钮样式覆盖 */
.el-button {
  border-radius: 20px;
  padding: 8px 18px;
}

.el-button--primary {
  background-color: #409eff;
  border-color: #409eff;
}

.el-button--primary:hover {
  background-color: #66b1ff;
  border-color: #66b1ff;
}

/* Element Plus 按钮组样式覆盖 */
.el-button-group .el-button {
  border-radius: 20px;
  margin-right: 4px;
}

.el-button-group .el-button:last-child {
  margin-right: 0;
}
</style>

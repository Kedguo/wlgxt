import { createRouter, createWebHashHistory } from 'vue-router'
import { hasRoutePermission, filterMenusByPermission, initPermissionService, hasPermission, getUserInfo, reloadUserPermissions } from '../utils/permissionService.js'
import { ROUTE_PERMISSIONS, PERMISSIONS } from '../utils/permissionConfig.js'
import PermissionDenied from '../components/PermissionDenied.vue'
import { ElMessage } from 'element-plus'

// 全局权限更新事件总线
const permissionEventBus = {
  callbacks: [],
  on(event, callback) {
    if (event === 'refresh' && typeof callback === 'function') {
      this.callbacks.push(callback);
    }
  },
  emit(event) {
    if (event === 'refresh') {
      this.callbacks.forEach(callback => callback());
    }
  }
};

// 注册全局权限更新事件监听
permissionEventBus.on('refresh', () => {
  console.log('检测到权限更新事件，重新加载权限...');
  reloadUserPermissions();
  clearPermissionCache();
  
  // 如果当前页面需要权限验证，重新检查
  const currentRoute = router?.currentRoute.value;
  if (currentRoute && currentRoute.meta.requiresAuth !== false) {
    if (!hasRoutePermission(currentRoute.path)) {
      console.warn(`权限更新后，您不再有权限访问当前页面: ${currentRoute.path}`);
      router.push({
        path: '/permission-denied',
        query: { from: currentRoute.fullPath }
      });
    }
  }
});

// 导出事件总线供外部组件使用
export { permissionEventBus };

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/unauthorized',
    name: 'Unauthorized',
    component: () => import('../views/Unauthorized.vue'),
    meta: {
      title: '权限不足',
      requiresAuth: false // 未授权页面不需要认证
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/personal-center',
    name: 'PersonalCenter',
    component: () => import('../views/PersonalCenter.vue'),
    meta: { title: '个人中心', requiresAuth: true, permissions: [PERMISSIONS.PERSONAL_CENTER] }
  },
  {
    path: '/register',
    name: 'CompanyRegisterList',
    component: () => import('../views/CompanyRegisterList.vue')
  },
  {
    path: '/register/form',
    name: 'CompanyRegisterForm',
    component: () => import('../views/CompanyRegister.vue')
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { requiresAuth: true, permissions: [PERMISSIONS.DASHBOARD] }
  },
  {
      path: '/company',
      name: 'Company',
      component: () => import('../views/Company.vue'),
      meta: { title: '企业管理' },
      children: [
        {
          path: 'risk-standard',
          name: 'RiskControlStandard',
          component: () => import('../views/RiskControlStandard.vue'),
          meta: { title: '风控标准' }
        },
        {
          path: 'risk-interface',
          name: 'DataInterfaceConfig',
          component: () => import('../views/DataInterfaceConfig.vue'),
          meta: { title: '数据接口配置' }
        },
        {
          path: 'user-center',
          name: 'UserCenter',
          component: () => import('../views/UserCenter.vue'),
          meta: { title: '用户中心' }
        }
      ]
    },
    {
      path: '/company-audit',
      name: 'CompanyAudit',
      component: () => import('../views/CompanyAudit.vue'),
      meta: { title: '企业审核' }
    },
  {
    path: '/risk-audit',
    name: 'RiskAudit',
    component: () => import('../views/RiskAudit.vue')
  },

  {
    path: '/risk-audit/model-chat',
    name: 'ModelChat',
    component: () => import('../views/AIModelChat.vue')
  },
  {    path: '/freelancer',    name: 'Freelancer',    component: () => import('../views/Freelancer.vue')  },  {    path: '/freelancer/whitelist',    name: 'FreelancerWhitelist',    component: () => import('../views/FreelancerWhitelist.vue')  },
  {
    path: '/task',
    name: 'Task',
    component: () => import('../views/Task.vue'),
    meta: { requiresAuth: true, permissions: [PERMISSIONS.TASK_PUBLISH] }
  },
  {
    path: '/task-claim',
    name: 'TaskClaim',
    component: () => import('../views/TaskClaim.vue'),
    meta: {
      title: '任务认领',
      icon: 'el-icon-document-checked',
      requiresAuth: true,
      permissions: [PERMISSIONS.TASK_CLAIM]
    }
  },
  {
    path: '/task-claim/sign-query',
    name: 'TaskSignQuery',
    component: () => import('../views/TaskSignQuery.vue'),
    meta: {
      title: '签约信息查询',
      icon: 'el-icon-document-copy',
      requiresAuth: true,
      permissions: [PERMISSIONS.SIGN_QUERY]
    }
  },
  {
    path: '/batch-settlement',
    name: 'BatchSettlement',
    component: () => import('../views/Settlement.vue'),
    meta: { requiresAuth: true, permissions: [PERMISSIONS.SETTLEMENT_BATCH] }
  },
  {
    path: '/settlement',
    name: 'SettlementRecord',
    component: () => import('../views/SettlementRecord.vue'),
    meta: { requiresAuth: true, permissions: [PERMISSIONS.SETTLEMENT_RECORD] }
  },
  {
    path: '/settlement/calculator',
    name: 'SettlementCalculator',
    component: () => import('../views/SettlementCalculator.vue'),
    meta: { requiresAuth: true, permissions: [PERMISSIONS.SETTLEMENT_CALCULATE] }
  },
  {
    path: '/settlement/import',
    name: 'SettlementImport',
    component: () => import('../views/SettlementImport.vue')
  },
  {
    path: '/settlement/delivery',
    name: 'SettlementDelivery',
    component: () => import('../views/DeliveryStorage.vue'),
    meta: { requiresAuth: true, permissions: [PERMISSIONS.SETTLEMENT_DELIVERY] }
  },
  {
    path: '/settlement/acceptance',
    name: 'SettlementAcceptance',
    component: () => import('../views/AcceptanceConfirmation.vue'),
    meta: { requiresAuth: true, permissions: [PERMISSIONS.SETTLEMENT_ACCEPTANCE] }
  },
  {
    path: '/contract',
    name: 'Contract',
    component: () => import('../views/Contract.vue')
  },
  {
    path: '/invoice',
    name: 'Invoice',
    component: () => import('../views/Invoice.vue'),
    meta: { title: '发票管理', requiresAuth: true },
    children: [
      {
        path: 'issue',
        name: 'InvoiceIssue',
        component: () => import('../views/InvoiceIssue.vue'),
        meta: { title: '发票开具', permissions: [PERMISSIONS.INVOICE_ISSUE] }
      },
      {
        path: 'info',
        name: 'InvoiceInfo',
        component: () => import('../views/InvoiceInfo.vue'),
        meta: { title: '发票信息', permissions: [PERMISSIONS.INVOICE_INFO] }
      },
      {
          path: 'query-download',
          name: 'InvoiceQueryDownload',
          component: () => import('../views/InvoiceQueryDownload.vue'),
          meta: { title: '发票查询和下载', permissions: [PERMISSIONS.INVOICE_QUERY_DOWNLOAD] }
        },
        {
          path: 'upload',
          name: 'InvoiceUpload',
          component: () => import('../views/InvoiceUpload.vue'),
          meta: { title: '发票上传', permissions: [PERMISSIONS.INVOICE_UPLOAD] }
        }
    ]
  },
  {
      path: '/fund',
      name: 'Fund',
      component: () => import('../views/FundFlow.vue'),
      meta: { title: '资金管理', requiresAuth: true },
      redirect: '/fund/flow',
      children: [
      {
          path: 'flow',
          name: 'FundFlow',
          component: () => import('../views/FundFlowDetail.vue'),
          meta: { title: '资金流水', permissions: [PERMISSIONS.FUND_FLOW] }
        },
      {
        path: 'receipt',
        name: 'ReceiptDownload',
        component: () => import('../views/ReceiptDownload.vue'),
        meta: { title: '回执下载', permissions: [PERMISSIONS.RECEIPT_DOWNLOAD] }
      },
      {
        path: 'receipt-upload',
        name: 'ReceiptUpload',
        component: () => import('../views/ReceiptUpload.vue'),
        meta: { title: '回执上传', permissions: [PERMISSIONS.RECEIPT_UPLOAD] }
      }
    ]
  },
  {
      path: '/sys',
      name: 'SysManagement',
      component: () => import('../views/SysManagement.vue'),
      meta: { title: '系统管理', requiresAuth: true },
      redirect: '/sys/user',
      children: [
        {
          path: 'user',
          name: 'SysUser',
          component: () => import('../views/User.vue'),
          meta: { title: '用户管理', permissions: [PERMISSIONS.USER_MANAGE] }
        },
        {
          path: 'role',
          name: 'SysRole',
          component: () => import('../views/Role.vue'),
          meta: { title: '角色管理', permissions: [PERMISSIONS.ROLE_MANAGE] }
        }
      ]
    },
  {
    path: '/business',
    name: 'BusinessManagement',
    component: () => import('../views/BusinessManagement.vue'),
    meta: { title: '商务管理', requiresAuth: true },
    redirect: '/business/channel',
    children: [
      {
        path: 'channel',
        name: 'ChannelManagement',
        component: () => import('../views/ChannelManagement.vue'),
        meta: { title: '渠道管理', permissions: [PERMISSIONS.CHANNEL_MANAGE] }
      },
      {
        path: 'commission',
        name: 'CommissionSettlement',
        component: () => import('../views/CommissionSettlement.vue'),
        meta: { title: '佣金结算', permissions: [PERMISSIONS.COMMISSION_SETTLEMENT] }
      }
    ]
  },
  // 权限测试页面（所有角色都可以访问，用于测试）
  { 
    path: '/permission-test', 
    component: () => import('../views/PermissionTest.vue'), 
    name: 'PermissionTest',
    meta: { requiresAuth: true, permissions: [] } // 不需要特定权限
  },
  // 无权限访问错误页面
  { 
    path: '/permission-error', 
    component: () => import('../views/PermissionError.vue'), 
    name: 'PermissionError',
    meta: { requiresAuth: false } // 错误页面无需登录也可访问
  },
  // 无权限访问页面
  { 
    path: '/permission-denied', 
    component: PermissionDenied, 
    name: 'PermissionDenied',
    meta: { title: '权限不足', requiresAuth: false }
  }]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 路由白名单，这些页面不需要权限验证
const whiteList = ['/login', '/register', '/register/form', '/unauthorized']

// 全局路由前置守卫
router.beforeEach(async (to, from, next) => {
  // 页面标题设置
  document.title = to.meta.title ? `${to.meta.title} - 结算系统` : '结算系统'
  
  // 初始化权限服务
  await initPermissionService()
  
  // 检查是否在白名单中
  if (whiteList.includes(to.path)) {
    return next()
  }
  
  // 检查是否已登录
  const token = localStorage.getItem('token')
  if (!token) {
    // 未登录重定向到登录页
    return next({ path: '/login' })
  }
  
  try {
    // 检查路由权限
    const hasPermission = await hasRoutePermission(to)
    
    if (hasPermission) {
      // 有权限，正常访问
      next()
    } else {
      // 没有权限，跳转到未授权页面
      next({
        path: '/unauthorized',
        query: {
          path: to.fullPath,
          permission: to.meta.permission,
          reason: '您没有此页面的访问权限'
        }
      })
    }
  } catch (error) {
    console.error('路由权限检查失败:', error)
    // 发生错误时，也跳转到未授权页面
    next({
      path: '/unauthorized',
      query: {
        path: to.fullPath,
        reason: '权限检查失败'
      }
    })
  }
})

// 全局路由后置守卫
router.afterEach((to, from) => {
  // 可以在这里添加页面访问日志记录
  if (!whiteList.includes(to.path)) {
    const userInfo = localStorage.getItem('userInfo')
    const username = userInfo ? JSON.parse(userInfo).username : '未知用户'
    console.log(`页面访问: 用户=${username}, 页面=${to.path}, 时间=${new Date().toISOString()}`)
  }
})

// 导出过滤后的路由（用于动态菜单生成）
export function getFilteredRoutes() {
  return filterMenusByPermission(routes)
}

// 清除权限缓存（在用户权限变化时调用）
export function clearPermissionCache() {
  console.log('权限缓存已清除')
}

// 路由错误处理
router.onError(error => {
  console.error('路由错误:', error)
  ElMessage({
    message: '页面加载失败，请稍后重试',
    type: 'error'
  })
})

export default router
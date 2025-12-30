// 权限配置文件
// 定义系统中的角色类型
export const ROLES = {
  ADMIN: 'admin',        // 管理员
  CLIENT: 'client',      // 客户
  CHANNEL: 'channel'     // 渠道商
}

// 定义权限码
export const PERMISSIONS = {
  // 系统管理权限
  SYSTEM_MANAGE: 'system:manage',
  USER_MANAGE: 'system:user:manage',
  ROLE_MANAGE: 'system:role:manage',
  
  // 企业管理权限
  COMPANY_MANAGE: 'company:manage',
  COMPANY_AUDIT: 'company:audit',
  RISK_AUDIT: 'company:risk:audit',
  USER_CENTER: 'company:user:center',
  
  // 灵工管理权限
  FREELANCER_MANAGE: 'freelancer:manage',
  WHITELIST_MANAGE: 'freelancer:whitelist',
  
  // 任务管理权限
  TASK_PUBLISH: 'task:publish',
  TASK_CLAIM: 'task:claim',
  SIGN_QUERY: 'task:sign:query',
  
  // 结算管理权限
  SETTLEMENT_BATCH: 'settlement:batch',
  SETTLEMENT_RECORD: 'settlement:record',
  SETTLEMENT_DELIVERY: 'settlement:delivery',
  SETTLEMENT_ACCEPTANCE: 'settlement:acceptance',
  SETTLEMENT_CALCULATE: 'settlement:calculate',
  SETTLEMENT_IMPORT: 'settlement:import',
  
  // 发票管理权限
  INVOICE_INFO: 'invoice:info',
  INVOICE_ISSUE: 'invoice:issue',
  INVOICE_QUERY_DOWNLOAD: 'invoice:query:download',
  INVOICE_UPLOAD: 'invoice:upload',
  
  // 资金管理权限
  FUND_FLOW: 'fund:flow',
  RECEIPT_DOWNLOAD: 'fund:receipt:download',
  RECEIPT_UPLOAD: 'fund:receipt:upload',
  
  // 合同管理权限
  CONTRACT_MANAGE: 'contract:manage',
  
  // 商务管理权限
  BUSINESS_MANAGE: 'business:manage',
  CHANNEL_MANAGE: 'business:channel:manage',
  COMMISSION_SETTLEMENT: 'business:commission:settlement',
  
  // 首页权限
  DASHBOARD: 'dashboard:view',
  
  // 个人中心权限
  PERSONAL_CENTER: 'personal:center:view'
}

// 定义各角色的权限映射
export const ROLE_PERMISSIONS = {
  // 管理员角色 - 拥有所有权限
  [ROLES.ADMIN]: {
    name: '管理员',
    permissions: Object.values(PERMISSIONS)
  },
  
  // 客户角色 - 根据系统结构图定义权限
  [ROLES.CLIENT]: {
    name: '客户',
    permissions: [
      // 首页 - 看到自己公司的数据仪表盘
      PERMISSIONS.DASHBOARD,
      PERMISSIONS.PERSONAL_CENTER,
      
      // 任务管理
      PERMISSIONS.TASK_PUBLISH,
      PERMISSIONS.TASK_CLAIM,
      PERMISSIONS.SIGN_QUERY,
      
      // 结算管理 - 除去审核计算的部分
      PERMISSIONS.SETTLEMENT_RECORD,
      PERMISSIONS.SETTLEMENT_DELIVERY,
      PERMISSIONS.SETTLEMENT_ACCEPTANCE,
      
      // 发票管理 - 除去上传发票的部分
      PERMISSIONS.INVOICE_INFO,
      PERMISSIONS.INVOICE_ISSUE,
      PERMISSIONS.INVOICE_QUERY_DOWNLOAD,
      
      // 资金管理 - 除去回执上传的部分
      PERMISSIONS.FUND_FLOW,
      PERMISSIONS.RECEIPT_DOWNLOAD,
      
      // 合同管理
      PERMISSIONS.CONTRACT_MANAGE
    ]
  },
  
  // 渠道商角色 - 根据系统结构图定义权限
  [ROLES.CHANNEL]: {
    name: '渠道商',
    permissions: [
      PERMISSIONS.DASHBOARD,
      PERMISSIONS.PERSONAL_CENTER,
      
      // 查询属于自己名下的企业结算数据
      PERMISSIONS.SETTLEMENT_RECORD,
      
      // 渠道结算的确认
      PERMISSIONS.COMMISSION_SETTLEMENT,
      
      // 上传渠道的发票
      PERMISSIONS.INVOICE_UPLOAD
    ]
  }
}

// 定义菜单与权限的映射关系
export const MENU_PERMISSIONS = {
  'dashboard': PERMISSIONS.DASHBOARD,
  '1-1': PERMISSIONS.COMPANY_MANAGE, // 企业入驻
  '1-2': PERMISSIONS.RISK_AUDIT,     // AI数据审核
  '1-3': PERMISSIONS.COMPANY_AUDIT,  // 企业审核
  '1-4': PERMISSIONS.USER_CENTER,    // 用户中心
  '2-1': PERMISSIONS.FREELANCER_MANAGE, // 灵工管理
  '2-2': PERMISSIONS.WHITELIST_MANAGE,  // 白名单管理
  '3-1': PERMISSIONS.TASK_PUBLISH,   // 任务发布
  '3-2': PERMISSIONS.TASK_CLAIM,     // 任务认领
  '3-3': PERMISSIONS.SIGN_QUERY,     // 签约信息查询
  '4-1': PERMISSIONS.SETTLEMENT_BATCH,  // 批量结算
  '4-2': PERMISSIONS.SETTLEMENT_RECORD, // 结算记录
  '4-3': PERMISSIONS.SETTLEMENT_DELIVERY, // 交付物存储
  '4-4': PERMISSIONS.SETTLEMENT_ACCEPTANCE, // 验收确认单
  '5-1': PERMISSIONS.INVOICE_INFO,   // 发票信息
  '5-2': PERMISSIONS.INVOICE_ISSUE,  // 发票开具
  '5-3': PERMISSIONS.INVOICE_QUERY_DOWNLOAD, // 发票查询和下载
  '5-4': PERMISSIONS.INVOICE_UPLOAD, // 发票上传
  '6-1': PERMISSIONS.FUND_FLOW,      // 资金流水
  '6-2': PERMISSIONS.RECEIPT_DOWNLOAD, // 回执下载
  '6-3': PERMISSIONS.RECEIPT_UPLOAD, // 回执上传
  '7-1': PERMISSIONS.CONTRACT_MANAGE, // 合同列表
  '8-1': PERMISSIONS.USER_MANAGE,    // 用户管理
  '8-2': PERMISSIONS.ROLE_MANAGE,    // 角色管理
  '9-1': PERMISSIONS.CHANNEL_MANAGE, // 渠道管理
  '9-2': PERMISSIONS.COMMISSION_SETTLEMENT // 佣金结算
}

// 定义路由与权限的映射关系
export const ROUTE_PERMISSIONS = {
  '/dashboard': PERMISSIONS.DASHBOARD,
  '/register': PERMISSIONS.COMPANY_MANAGE,
  '/risk-audit': PERMISSIONS.RISK_AUDIT,
  '/company-audit': PERMISSIONS.COMPANY_AUDIT,
  '/company/user-center': PERMISSIONS.USER_CENTER,
  '/freelancer': PERMISSIONS.FREELANCER_MANAGE,
  '/freelancer/whitelist': PERMISSIONS.WHITELIST_MANAGE,
  '/task': PERMISSIONS.TASK_PUBLISH,
  '/task-claim': PERMISSIONS.TASK_CLAIM,
  '/task-claim/sign-query': PERMISSIONS.SIGN_QUERY,
  '/batch-settlement': PERMISSIONS.SETTLEMENT_BATCH,
  '/settlement': PERMISSIONS.SETTLEMENT_RECORD,
  '/settlement/delivery': PERMISSIONS.SETTLEMENT_DELIVERY,
  '/settlement/acceptance': PERMISSIONS.SETTLEMENT_ACCEPTANCE,
  '/settlement/calculator': PERMISSIONS.SETTLEMENT_CALCULATE,
  '/settlement/import': PERMISSIONS.SETTLEMENT_IMPORT,
  '/invoice/info': PERMISSIONS.INVOICE_INFO,
  '/invoice/issue': PERMISSIONS.INVOICE_ISSUE,
  '/invoice/query-download': PERMISSIONS.INVOICE_QUERY_DOWNLOAD,
  '/invoice/upload': PERMISSIONS.INVOICE_UPLOAD,
  '/fund/flow': PERMISSIONS.FUND_FLOW,
  '/fund/receipt': PERMISSIONS.RECEIPT_DOWNLOAD,
  '/fund/receipt-upload': PERMISSIONS.RECEIPT_UPLOAD,
  '/contract': PERMISSIONS.CONTRACT_MANAGE,
  '/sys/user': PERMISSIONS.USER_MANAGE,
  '/sys/role': PERMISSIONS.ROLE_MANAGE,
  '/business/channel': PERMISSIONS.CHANNEL_MANAGE,
  '/business/commission': PERMISSIONS.COMMISSION_SETTLEMENT,
  '/personal-center': PERMISSIONS.PERSONAL_CENTER
}

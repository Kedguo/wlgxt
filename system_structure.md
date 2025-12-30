# 结算系统前端结构文档

## 1. 系统概述

本文档记录了结算系统的前端页面结构、路由配置和菜单映射关系，确保页面与内容正确对应。

## 2. 路由配置（router/index.js）

### 2.1 主要页面路由

| 路由路径 | 路由名称 | 对应组件 | 页面标题 |
|---------|---------|---------|--------|
| / | 根路径 | 重定向到dashboard | - |
| /register | CompanyRegisterList | CompanyRegisterList.vue | 企业注册列表 |
| /register/form | CompanyRegisterForm | CompanyRegister.vue | 企业注册表单 |
| /dashboard | Dashboard | Dashboard.vue | 仪表盘 |
| /company | Company | Company.vue | 企业管理 |
| /company/risk-standard | RiskControlStandard | RiskControlStandard.vue | 风控标准 |
| /company/risk-interface | DataInterfaceConfig | DataInterfaceConfig.vue | 数据接口配置 |
| /company-audit | CompanyAudit | CompanyAudit.vue | 企业审核 |
| /risk-audit | RiskAudit | RiskAudit.vue | 风险审核 |
| /risk-audit/model-chat | ModelChat | AIModelChat.vue | AI模型聊天 |
| /freelancer | Freelancer | Freelancer.vue | 灵工管理 |
| /freelancer/whitelist | FreelancerWhitelist | FreelancerWhitelist.vue | 灵工白名单 |
| /task | Task | Task.vue | 任务管理 |
| /task-claim | TaskClaim | TaskClaim.vue | 任务认领 |
| /task-claim/sign-query | TaskSignQuery | TaskSignQuery.vue | 签约信息查询 |
| /settlement | Settlement | Settlement.vue | 结算管理 |
| /settlement/import | SettlementImport | SettlementImport.vue | 结算导入 |
| /settlement/delivery | SettlementDelivery | DeliveryStorage.vue | 交付存储 |
| /settlement/acceptance | SettlementAcceptance | AcceptanceConfirmation.vue | 验收确认 |
| /contract | Contract | Contract.vue | 合同管理 |
| /invoice | Invoice | Invoice.vue | 发票管理 |
| /fund | Fund | FundFlow.vue | 资金流水 |
| /sys/user | SysUser | User.vue | 用户管理 |
| /sys/role | SysRole | Role.vue | 角色管理 |
| /business/channel | ChannelManagement | ChannelManagement.vue | 渠道管理 |
| /business/commission | CommissionSettlement | CommissionSettlement.vue | 佣金结算 |

## 3. 菜单结构（App.vue）

### 3.1 主菜单结构

1. **入驻管理**
   - 企业入驻（/register）
   - AI数据审核（/risk-audit）
   - 企业审核（/company-audit）

2. **灵工管理**
   - 灵工列表（/freelancer）
   - 白名单管理（/freelancer/whitelist）

3. **任务管理**
   - 任务列表（/task）
   - 任务认领（/task-claim）
   - 签约信息查询（/task-claim/sign-query）

4. **结算管理**
   - 批量结算（/batch-settlement）
   - 结算记录（/settlement）
   - 交付存储（/settlement/delivery）
   - 验收确认（/settlement/acceptance）

5. **企业管理**（/company）
   - 风控标准（/company/risk-standard）
   - 数据接口配置（/company/risk-interface）

6. **合同管理**（/contract）

7. **发票管理**（/invoice）

8. **资金流水**（/fund）

9. **系统管理**
   - 用户管理（/sys/user）
   - 角色管理（/sys/role）

10. **业务管理**
    - 渠道管理（/business/channel）
    - 佣金结算（/business/commission）

## 4. 组件功能说明

### 4.1 核心业务组件

- **Dashboard.vue**: 系统仪表盘，显示关键业务指标和统计信息
- **Company.vue**: 企业管理页面，管理入驻企业信息
- **CompanyAudit.vue**: 企业审核页面，审核企业注册申请
- **Task.vue**: 任务管理页面，管理各类任务
- **Settlement.vue**: 结算管理页面，处理结算业务
- **Contract.vue**: 合同管理页面，管理合同信息
- **Invoice.vue**: 发票管理页面，处理发票相关业务

### 4.2 功能支持组件

- **RiskControlStandard.vue**: 风控标准配置
- **DataInterfaceConfig.vue**: 数据接口配置
- **AIModelChat.vue**: AI模型聊天界面
- **FreelancerWhitelist.vue**: 灵工白名单管理
- **TaskClaim.vue**: 任务认领管理
- **TaskSignQuery.vue**: 签约信息查询

## 5. 修复记录

### 5.1 修复的问题

1. **页面与内容不匹配问题**：
   - 发现 CompanyAudit.vue 文件存在但在路由配置中缺少对应路由
   - 添加了 /company-audit 路由，并在菜单中添加了对应的菜单项
   - 修复了 Task.vue 文件中使用未定义变量 taskStatusMap 导致的 TypeError 错误

### 5.2 优化项目

1. **路由配置优化**：
   - 为所有路由添加了 meta.title 属性，便于页面标题显示
   - 统一了路由配置的缩进格式

2. **菜单结构优化**：
   - 确保菜单与路由一一对应
   - 优化了菜单跳转逻辑

## 6. 系统访问方式

- 前端开发服务器：http://localhost:5173
- 路由模式：Hash 模式（createWebHashHistory）
- 框架版本：Vue 3 + Vue Router 4 + Element Plus

---

**文档创建日期**: 2024-04-09
**维护人**: 系统管理员
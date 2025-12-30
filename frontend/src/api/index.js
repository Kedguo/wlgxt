// API入口文件，整合所有API模块

// 导入结算相关API
import settlementAPI from './settlement'

// 导入发票相关API
import invoiceAPI from '../utils/api'

// 导出所有API
export default {
  // 结算模块API
  settlement: settlementAPI,
  
  // 发票模块API
  invoice: {
    getInvoiceInfo: invoiceAPI.getInvoiceInfo,
    updateInvoiceInfo: invoiceAPI.updateInvoiceInfo
  }
}

// 直接导出常用函数，方便使用
export const {
  getSettlementList,
  getSettlementDetail,
  addSettlement,
  updateSettlement,
  deleteSettlement,
  auditSettlement,
  getCompanyList,
  getTaskList,
  getFundFlowList,
  applyWithdraw,
  applyDeposit,
  getAccountInfo,
  batchImportSettlement,
  exportSettlement
} = settlementAPI

export const {
  getInvoiceInfo,
  updateInvoiceInfo
} = invoiceAPI
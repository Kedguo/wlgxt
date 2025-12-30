// 结算模块API服务
import axios from '../utils/axios'

/**
 * 获取结算单列表
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页大小
 * @param {string} params.settlementNo - 结算单号
 * @param {string} params.companyId - 公司ID
 * @param {string} params.settlementType - 结算类型
 * @param {string} params.status - 状态
 * @param {string} params.startDate - 开始日期
 * @param {string} params.endDate - 结束日期
 * @returns {Promise} API响应
 */
export const getSettlementList = async (params) => {
  try {
    const response = await axios.get('/settlement/list', { params })
    return response.data
  } catch (error) {
    console.error('获取结算单列表失败:', error)
    throw error
  }
}

/**
 * 获取结算单详情
 * @param {string} id - 结算单ID
 * @returns {Promise} API响应
 */
export const getSettlementDetail = async (id) => {
  try {
    const response = await axios.get(`/settlement/detail/${id}`)
    return response.data
  } catch (error) {
    console.error('获取结算单详情失败:', error)
    throw error
  }
}

/**
 * 添加结算单
 * @param {Object} data - 结算单数据
 * @returns {Promise} API响应
 */
export const addSettlement = async (data) => {
  try {
    const response = await axios.post('/settlement/add', data)
    return response.data
  } catch (error) {
    console.error('添加结算单失败:', error)
    throw error
  }
}

/**
 * 更新结算单
 * @param {string} id - 结算单ID
 * @param {Object} data - 更新数据
 * @returns {Promise} API响应
 */
export const updateSettlement = async (id, data) => {
  try {
    const response = await axios.put(`/settlement/update/${id}`, data)
    return response.data
  } catch (error) {
    console.error('更新结算单失败:', error)
    throw error
  }
}

/**
 * 删除结算单
 * @param {string} id - 结算单ID
 * @returns {Promise} API响应
 */
export const deleteSettlement = async (id) => {
  try {
    const response = await axios.delete(`/settlement/delete/${id}`)
    return response.data
  } catch (error) {
    console.error('删除结算单失败:', error)
    throw error
  }
}

/**
 * 审核结算单
 * @param {string} id - 结算单ID
 * @param {Object} data - 审核数据
 * @returns {Promise} API响应
 */
export const auditSettlement = async (id, data) => {
  try {
    const response = await axios.put(`/settlement/audit/${id}`, data)
    return response.data
  } catch (error) {
    console.error('审核结算单失败:', error)
    throw error
  }
}

/**
 * 获取公司列表
 * @returns {Promise} API响应
 */
export const getCompanyList = async () => {
  try {
    const response = await axios.get('/company/list')
    return response.data
  } catch (error) {
    console.error('获取公司列表失败:', error)
    throw error
  }
}

/**
 * 获取任务列表
 * @returns {Promise} API响应
 */
export const getTaskList = async () => {
  try {
    const response = await axios.get('/task/list')
    return response.data
  } catch (error) {
    console.error('获取任务列表失败:', error)
    throw error
  }
}

/**
 * 获取资金流水列表
 * @param {Object} params - 查询参数
 * @returns {Promise} API响应
 */
export const getFundFlowList = async (params) => {
  try {
    const response = await axios.get('/fund/flow/list', { params })
    return response.data
  } catch (error) {
    console.error('获取资金流水列表失败:', error)
    throw error
  }
}

/**
 * 申请提现
 * @param {Object} data - 提现数据
 * @returns {Promise} API响应
 */
export const applyWithdraw = async (data) => {
  try {
    const response = await axios.post('/fund/withdraw/apply', data)
    return response.data
  } catch (error) {
    console.error('申请提现失败:', error)
    throw error
  }
}

/**
 * 申请充值
 * @param {Object} data - 充值数据
 * @returns {Promise} API响应
 */
export const applyDeposit = async (data) => {
  try {
    const response = await axios.post('/fund/deposit/apply', data)
    return response.data
  } catch (error) {
    console.error('申请充值失败:', error)
    throw error
  }
}

/**
 * 获取账户信息
 * @returns {Promise} API响应
 */
export const getAccountInfo = async () => {
  try {
    const response = await axios.get('/account/info')
    return response.data
  } catch (error) {
    console.error('获取账户信息失败:', error)
    throw error
  }
}

/**
 * 批量导入结算单
 * @param {FormData} formData - 包含文件的表单数据
 * @returns {Promise} API响应
 */
export const batchImportSettlement = async (formData) => {
  try {
    const response = await axios.post('/settlement/batch/import', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    return response.data
  } catch (error) {
    console.error('批量导入结算单失败:', error)
    throw error
  }
}

/**
 * 导出结算单
 * @param {Object} params - 查询参数
 * @returns {Promise} API响应
 */
export const exportSettlement = async (params) => {
  try {
    const response = await axios.get('/settlement/export', {
      params,
      responseType: 'blob'
    })
    return response
  } catch (error) {
    console.error('导出结算单失败:', error)
    throw error
  }
}

export default {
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
}
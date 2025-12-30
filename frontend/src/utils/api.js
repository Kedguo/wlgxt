// 工具API模块
import request from './axios'

/**
 * 获取发票信息
 * @returns {Promise}
 */
export const getInvoiceInfo = () => {
  return request({
    url: '/invoice/info',
    method: 'get'
  })
}

/**
 * 更新发票信息
 * @param {Object} data - 发票信息数据
 * @returns {Promise}
 */
export const updateInvoiceInfo = (data) => {
  return request({
    url: '/invoice/update',
    method: 'post',
    data
  })
}

export default {
  getInvoiceInfo,
  updateInvoiceInfo
}
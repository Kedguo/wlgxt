// SettlementSecurityFix.js - 安全修复模块
import { ElMessage } from 'element-plus'
import { auditSettlement } from '../api/settlement'

/**
 * 安全的结算审核处理函数
 * @param {Object} currentAuditSettlement 当前审核的结算单对象
 * @param {Object} auditForm 审核表单数据
 * @param {Boolean} confirming 确认状态
 * @param {Boolean} auditVisible 审核对话框可见状态
 * @param {Function} getSettlementList 获取结算列表函数
 * @returns {Promise} 审核处理Promise
 */
export const secureConfirmAudit = async (currentAuditSettlement, auditForm, confirming, auditVisible, getSettlementList) => {
  // 验证密码格式（6位数字）
  const passwordRegex = /^\d{6}$/
  if (!passwordRegex.test(auditForm.password)) {
    ElMessage.error('请输入6位数字审核密码')
    return
  }
  
  confirming.value = true
  
  try {
    // 使用真实API调用进行审核，不再使用硬编码密码
    await auditSettlement({
      id: currentAuditSettlement.value.id,
      password: auditForm.password,
      comment: auditForm.comment
    })
    
    ElMessage.success('支付成功')
    
    // 关闭对话框并重置表单
    auditVisible.value = false
    auditForm.comment = ''
    auditForm.password = ''
    
    // 刷新列表
    getSettlementList()
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error(error.message || '审核失败，请检查密码是否正确')
  } finally {
    confirming.value = false
  }
}

/**
 * 替换组件中的硬编码密码验证逻辑
 * 在Settlement.vue中使用：
 * import { secureConfirmAudit } from './SettlementSecurityFix.js'
 * const confirmAudit = () => secureConfirmAudit(currentAuditSettlement, auditForm, confirming, auditVisible, getSettlementList)
 */
export default {
  secureConfirmAudit
}

// 通用工具函数库

// 创建默认导出的commonUtils对象
const commonUtils = {}

/**
 * 通用表单提交处理
 * @param {Object} options - 配置选项
 * @param {Object} options.formRef - 表单引用
 * @param {Object} options.formData - 表单数据
 * @param {Function} options.apiFunc - API调用函数
 * @param {Function} options.refreshFunc - 刷新数据函数
 * @param {Function} options.closeFunc - 关闭对话框函数
 * @param {string} options.successMessage - 成功提示消息
 * @param {string} options.errorMessage - 失败提示消息
 */
export const handleFormSubmit = async ({
  formRef,
  formData,
  apiFunc,
  refreshFunc,
  closeFunc,
  successMessage = '操作成功',
  errorMessage = '操作失败'
}) => {
  if (!formRef.value) return false
  
  try {
    await formRef.value.validate()
    await apiFunc(formData)
    
    // 成功后的操作
    ElMessage.success(successMessage)
    if (closeFunc) closeFunc()
    if (refreshFunc) refreshFunc()
    
    return true
  } catch (error) {
    console.error(`${errorMessage}:`, error)
    ElMessage.error(errorMessage)
    return false
  }
}

/**
 * 创建通用的增删改查API调用函数
 * @param {Object} api - API服务对象
 * @returns {Object} 通用CRUD操作函数
 */
export const createCommonCrud = (api) => {
  return {
    // 新增数据
    create: async (data) => {
      return await api.post('', data)
    },
    
    // 更新数据
    update: async (data) => {
      return await api.put('', data)
    },
    
    // 保存数据（根据是否有id判断是新增还是更新）
    save: async (data) => {
      if (data.id) {
        return await api.put('', data)
      } else {
        return await api.post('', data)
      }
    },
    
    // 删除数据
    delete: async (id) => {
      return await api.delete(`/${id}`)
    },
    
    // 批量删除
    batchDelete: async (ids) => {
      return await api.post('/batch-delete', { ids })
    },
    
    // 获取分页数据
    getPage: async (params) => {
      return await api.get('/page', { params })
    },
    
    // 获取详情
    getDetail: async (id) => {
      return await api.get(`/${id}`)
    }
  }
}

/**
 * 通用状态映射处理
 */
export class StatusMapper {
  /**
   * 创建状态映射器
   * @param {Object} options - 配置选项
   * @param {Object} options.statusMap - 状态值到名称的映射
   * @param {Object} options.typeMap - 状态值到类型的映射
   */
  constructor({ statusMap, typeMap }) {
    this.statusMap = statusMap
    this.typeMap = typeMap
  }
  
  /**
   * 获取状态名称
   * @param {*} status - 状态值
   * @returns {string} 状态名称
   */
  getStatusName(status) {
    return this.statusMap[status] || '未知状态'
  }
  
  /**
   * 获取状态类型
   * @param {*} status - 状态值
   * @returns {string} 状态类型
   */
  getStatusType(status) {
    return this.typeMap[status] || ''
  }
}

/**
 * 通用脱敏工具
 */
export const maskUtil = {
  /**
   * 手机号脱敏
   * @param {string} phoneNumber - 手机号
   * @returns {string} 脱敏后的手机号
   */
  phoneNumber(phoneNumber) {
    if (!phoneNumber) return ''
    return phoneNumber.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
  },
  
  /**
   * 身份证号脱敏
   * @param {string} idNumber - 身份证号
   * @returns {string} 脱敏后的身份证号
   */
  idNumber(idNumber) {
    if (!idNumber) return ''
    return idNumber.replace(/(\d{6})\d{8}(\d{4})/, '$1********$2')
  },
  
  /**
   * 银行卡号脱敏
   * @param {string} bankCardNumber - 银行卡号
   * @returns {string} 脱敏后的银行卡号
   */
  bankCardNumber(bankCardNumber) {
    if (!bankCardNumber) return ''
    return bankCardNumber.replace(/(\d{4})\d*(\d{4})/, '$1**********$2')
  },
  
  /**
   * 邮箱脱敏
   * @param {string} email - 邮箱
   * @returns {string} 脱敏后的邮箱
   */
  email(email) {
    if (!email) return ''
    return email.replace(/(\w{2})\w*(\w{1}@.*)/, '$1****$2')
  },
  
  /**
   * 通用脱敏函数
   * @param {string} str - 原始字符串
   * @param {number} start - 开始位置
   * @param {number} end - 结束位置
   * @param {string} mask - 掩码字符
   * @returns {string} 脱敏后的字符串
   */
  mask(str, start, end, mask = '*') {
    if (!str || typeof str !== 'string') return ''
    if (str.length <= start + end) return str
    
    const maskLength = str.length - start - end
    const masked = mask.repeat(maskLength)
    return str.substring(0, start) + masked + str.substring(str.length - end)
  }
}

/**
 * 通用分页处理
 */
export const paginationUtil = {
  /**
   * 创建默认分页配置
   * @param {Object} options - 配置选项
   * @returns {Object} 分页配置对象
   */
  createDefault({
    currentPage = 1,
    pageSize = 10,
    pageSizes = [10, 20, 50, 100],
    layout = 'total, sizes, prev, pager, next, jumper'
  } = {}) {
    return {
      currentPage,
      pageSize,
      pageSizes,
      layout,
      total: 0
    }
  },
  
  /**
   * 合并分页参数到查询参数
   * @param {Object} queryParams - 查询参数
   * @param {Object} pagination - 分页配置
   * @returns {Object} 合并后的参数
   */
  mergeQueryParams(queryParams, pagination) {
    return {
      ...queryParams,
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
  }
}

/**
 * 表单验证规则工具
 */
export const validationRules = {
  /**
   * 必填字段规则
   * @param {string} message - 错误提示信息
   * @param {string|Array} trigger - 触发方式
   * @returns {Object} 验证规则
   */
  required(message, trigger = ['blur', 'change']) {
    return { required: true, message, trigger }
  },
  
  /**
   * 字符串长度规则
   * @param {number} min - 最小长度
   * @param {number} max - 最大长度
   * @param {string} message - 错误提示信息
   * @param {string|Array} trigger - 触发方式
   * @returns {Object} 验证规则
   */
  stringLength(min, max, message, trigger = 'blur') {
    return { min, max, message, trigger }
  },
  
  /**
   * 手机号码验证规则
   * @param {string} message - 错误提示信息
   * @param {string|Array} trigger - 触发方式
   * @returns {Object} 验证规则
   */
  phoneNumber(message = '请输入正确的手机号码', trigger = 'blur') {
    return {
      pattern: /^1[3-9]\d{9}$/,
      message,
      trigger
    }
  },
  
  /**
   * 邮箱验证规则
   * @param {string} message - 错误提示信息
   * @param {string|Array} trigger - 触发方式
   * @returns {Object} 验证规则
   */
  email(message = '请输入正确的邮箱地址', trigger = 'blur') {
    return {
      pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
      message,
      trigger
    }
  },
  
  /**
   * 自定义验证函数
   * @param {Function} validator - 验证函数
   * @param {string} message - 错误提示信息
   * @param {string|Array} trigger - 触发方式
   * @returns {Object} 验证规则
   */
  custom(validator, message, trigger = ['blur', 'change']) {
    return { validator, message, trigger }
  }
}

/**
 * 通用文件处理工具
 */
export const fileUtil = {
  /**
   * 导出文件
   * @param {Blob} blob - 文件blob数据
   * @param {string} fileName - 文件名
   */
  exportFile(blob, fileName) {
    const url = window.URL.createObjectURL(new Blob([blob]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', fileName)
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
  },
  
  /**
   * 验证文件大小
   * @param {File} file - 文件对象
   * @param {number} maxSize - 最大文件大小（MB）
   * @returns {boolean} 是否有效
   */
  validateFileSize(file, maxSize) {
    return file.size <= maxSize * 1024 * 1024
  },
  
  /**
   * 验证文件类型
   * @param {File} file - 文件对象
   * @param {Array} allowedTypes - 允许的文件类型数组
   * @returns {boolean} 是否有效
   */
  validateFileType(file, allowedTypes) {
    // 支持MIME类型和扩展名验证
    const fileExtension = file.name.split('.').pop().toLowerCase()
    return allowedTypes.some(type => 
      file.type === type || fileExtension === type.toLowerCase()
    )
  },
  
  /**
   * 文件大小格式化
   * @param {number} bytes - 字节数
   * @returns {string} 格式化后的大小字符串
   */
  formatFileSize(bytes) {
    if (bytes === 0) return '0 Bytes'
    
    const k = 1024
    const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB']
    const i = Math.floor(Math.log(bytes) / Math.log(k))
    
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
  },
  
  /**
   * 获取文件扩展名
   * @param {File|string} file - 文件对象或文件名
   * @returns {string} 扩展名（小写）
   */
  getFileExtension(file) {
    const fileName = typeof file === 'string' ? file : file.name
    return fileName.split('.').pop().toLowerCase()
  },
  
  /**
   * 生成唯一文件名
   * @param {string} originalName - 原始文件名
   * @returns {string} 唯一文件名
   */
  generateUniqueFileName(originalName) {
    const timestamp = Date.now()
    const random = Math.floor(Math.random() * 1000)
    const extension = this.getFileExtension(originalName)
    return `${timestamp}_${random}.${extension}`
  },
  
  /**
   * 预览图片
   * @param {File} file - 图片文件
   * @returns {Promise} 包含DataURL的Promise
   */
  previewImage(file) {
    return new Promise((resolve, reject) => {
      if (!file.type.startsWith('image/')) {
        reject(new Error('文件不是有效的图片'))
        return
      }
      
      const reader = new FileReader()
      reader.onload = () => resolve(reader.result)
      reader.onerror = () => reject(new Error('图片预览失败'))
      reader.readAsDataURL(file)
    })
  },
  
  /**
   * 批量验证文件
   * @param {Array} files - 文件数组
   * @param {Object} rules - 验证规则
   * @param {number} rules.maxSize - 最大文件大小（MB）
   * @param {Array} rules.allowedTypes - 允许的文件类型
   * @param {number} rules.maxCount - 最大文件数量
   * @returns {Object} 验证结果 {valid: boolean, errors: Array}
   */
  validateFiles(files, rules) {
    const errors = []
    
    // 验证文件数量
    if (rules.maxCount && files.length > rules.maxCount) {
      errors.push(`文件数量不能超过${rules.maxCount}个`)
    }
    
    // 验证每个文件
    files.forEach(file => {
      // 验证文件大小
      if (rules.maxSize && !this.validateFileSize(file, rules.maxSize)) {
        errors.push(`文件${file.name}大小超过${rules.maxSize}MB限制`)
      }
      
      // 验证文件类型
      if (rules.allowedTypes && !this.validateFileType(file, rules.allowedTypes)) {
        errors.push(`文件${file.name}类型不允许`)
      }
    })
    
    return {
      valid: errors.length === 0,
      errors
    }
  },
  
  /**
   * 创建文件上传前处理函数
   * @param {Object} options - 处理选项
   * @returns {Function} 处理函数
   */
  createBeforeUpload(options = {}) {
    return (file, fileList) => {
      // 验证文件
      const validation = this.validateFiles([file], options)
      if (!validation.valid) {
        ElMessage.error(validation.errors[0])
        return false
      }
      
      // 如果需要重命名文件
      if (options.rename) {
        const newName = typeof options.rename === 'function' 
          ? options.rename(file) 
          : this.generateUniqueFileName(file.name)
        
        // 创建新的File对象
        return new File([file], newName, { type: file.type })
      }
      
      return true
    }
  }
}

// 需要从外部引入的依赖
export let ElMessage = null

/**
 * 初始化工具类，注入必要的依赖
 * @param {Object} options - 配置选项
 * @param {Object} options.ElMessage - Element Plus的消息组件
 */
export const initUtils = (options) => {
  if (options.ElMessage) {
    ElMessage = options.ElMessage
  }
}

// 将所有函数和对象添加到commonUtils对象中
commonUtils.handleFormSubmit = handleFormSubmit
commonUtils.createCommonCrud = createCommonCrud
commonUtils.StatusMapper = StatusMapper
commonUtils.maskUtil = maskUtil
commonUtils.paginationUtil = paginationUtil
commonUtils.validationRules = validationRules
commonUtils.fileUtil = fileUtil
commonUtils.ElMessage = ElMessage
commonUtils.initUtils = initUtils

// 设置默认导出
export default commonUtils

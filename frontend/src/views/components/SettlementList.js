// 结算列表API调用模块
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getSettlementList } from '../api/settlement'

/**
 * 结算列表数据获取和管理逻辑
 * @returns {Object} 结算列表相关的状态和方法
 */
export function useSettlementList() {
  // 结算列表数据
  const settlementList = ref([])
  
  // 加载状态
  const loading = ref(false)
  
  // 分页信息
  const pagination = reactive({
    currentPage: 1,
    pageSize: 10,
    total: 0
  })
  
  // 搜索条件
  const searchForm = reactive({
    settlementNo: '',
    companyId: '',
    settlementType: '',
    status: '',
    settlementDate: []
  })
  
  // 选中的结算单
  const selectedSettlements = ref([])
  
  /**
   * 获取结算单列表
   * @returns {Promise<void>}
   */
  const getSettlementListData = async () => {
    // 防止重复请求
    if (loading.value) return
    
    loading.value = true
    try {
      // 准备请求参数，包含分页信息和搜索条件
      const params = {
        pageNum: pagination.currentPage,
        pageSize: pagination.pageSize,
        settlementNo: searchForm.settlementNo,
        companyId: searchForm.companyId,
        settlementType: searchForm.settlementType,
        status: searchForm.status
      }
      
      // 添加日期范围查询条件（如果有）
      if (searchForm.settlementDate && searchForm.settlementDate.length === 2) {
        params.startDate = searchForm.settlementDate[0]
        params.endDate = searchForm.settlementDate[1]
      }
      
      // 调用真实API
      const response = await getSettlementList(params)
      
      // 处理响应数据
      if (response.code === 200 && response.data) {
        settlementList.value = response.data.list || []
        pagination.total = response.data.total || 0
      } else {
        throw new Error(response.message || '获取数据失败')
      }
    } catch (error) {
      console.error('获取结算单列表失败:', error)
      ElMessage.error('获取数据失败，请稍后重试')
      // 失败时设置空数组，避免渲染错误
      settlementList.value = []
      pagination.total = 0
    } finally {
      loading.value = false
    }
  }
  
  /**
   * 搜索
   */
  const handleSearch = () => {
    pagination.currentPage = 1
    getSettlementListData()
  }
  
  /**
   * 重置
   */
  const handleReset = () => {
    Object.assign(searchForm, {
      settlementNo: '',
      companyId: '',
      settlementType: '',
      status: '',
      settlementDate: []
    })
    pagination.currentPage = 1
    getSettlementListData()
  }
  
  /**
   * 分页大小变化
   * @param {number} size - 新的每页大小
   */
  const handleSizeChange = (size) => {
    pagination.pageSize = size
    getSettlementListData()
  }
  
  /**
   * 当前页码变化
   * @param {number} current - 新的页码
   */
  const handleCurrentChange = (current) => {
    pagination.currentPage = current
    getSettlementListData()
  }
  
  /**
   * 选择变化
   * @param {Array} selection - 选中的项
   */
  const handleSelectionChange = (selection) => {
    selectedSettlements.value = selection || []
  }
  
  /**
   * 获取状态名称
   * @param {number} status - 状态码
   * @returns {string} 状态名称
   */
  const getStatusName = (status) => {
    const statusMap = {
      0: '待支付',
      1: '支付中',
      2: '已经支付',
      3: '已开票',
      4: '已完成'
    }
    return statusMap[status] || '未知状态'
  }
  
  /**
   * 获取状态颜色
   * @param {number} status - 状态码
   * @returns {string} 状态颜色
   */
  const getStatusColor = (status) => {
    const colorMap = {
      0: 'info',
      1: 'warning',
      2: 'success',
      3: 'primary',
      4: 'success'
    }
    return colorMap[status] || 'default'
  }
  
  return {
    settlementList,
    loading,
    pagination,
    searchForm,
    selectedSettlements,
    getSettlementList: getSettlementListData,
    handleSearch,
    handleReset,
    handleSizeChange,
    handleCurrentChange,
    handleSelectionChange,
    getStatusName,
    getStatusColor
  }
}

// 导出默认函数，兼容直接导入
export default useSettlementList
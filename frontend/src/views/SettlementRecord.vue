<template>
  <div class="settlement-record">
    <!-- 结算单记录查询板块 -->
    <div class="section-card">
      <h2 class="section-title">结算单记录查询</h2>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-container query-card">
        <el-form :model="searchForm" label-width="100px" size="small" class="query-form">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :lg="6">
              <el-input
                v-model="searchForm.settlementNo"
                placeholder="结算单号"
                prefix-icon="Document"
              />
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
              <el-select
                v-model="searchForm.companyId"
                placeholder="结算企业"
                clearable
              >
                <el-option
                  v-for="company in companyOptions"
                  :key="company.id"
                  :label="company.companyName"
                  :value="company.id"
                />
              </el-select>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
              <el-select
                v-model="searchForm.settlementType"
                placeholder="结算类型"
                clearable
              >
                <el-option label="批量结算" value="1" />
                <el-option label="单笔结算" value="0" />
              </el-select>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
              <el-select
                v-model="searchForm.status"
                placeholder="结算状态"
                clearable
              >
                <el-option label="待结算" value="0" />
                <el-option label="已结算" value="1" />
                <el-option label="已开票" value="2" />
                <el-option label="支付中" value="3" />
                <el-option label="已打款" value="4" />
                <el-option label="已完成" value="5" />
              </el-select>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="12">
              <el-date-picker
                v-model="searchForm.settlementDate"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 100%"
              />
            </el-col>
            <el-col :xs="24" :sm="12" :lg="12">
              <div class="filter-buttons">
                <el-button type="primary" @click="handleSearch">
                  <el-icon><search /></el-icon>
                  查询
                </el-button>
                <el-button @click="handleReset">
                  <el-icon><refresh-right /></el-icon>
                  重置
                </el-button>
                <el-button type="info" @click="handleExport">
                  <el-icon><download /></el-icon>
                  导出查询结果
                </el-button>
              </div>
            </el-col>
          </el-row>
        </el-form>
      </div>
      
      <!-- 数据表格 -->
      <div class="table-container">
        <el-table
          v-loading="loading"
          :data="settlementList"
          border
          stripe
          style="width: 100%"
          @selection-change="handleSelectionChange"
          class="query-table"
        >
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column prop="settlementNo" label="结算单号" min-width="180" show-overflow-tooltip />
          <el-table-column prop="companyName" label="结算企业" min-width="180" show-overflow-tooltip />
          <el-table-column prop="settlementType" label="结算类型" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.settlementType === 1 ? 'success' : 'info'">
                {{ scope.row.settlementType === 1 ? '批量结算' : '单笔结算' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="totalAmount" label="总金额" width="120" align="right">
            <template #default="scope">
              {{ scope.row.totalAmount.toLocaleString('zh-CN', { style: 'currency', currency: 'CNY' }) }}
            </template>
          </el-table-column>
          <el-table-column prop="totalTax" label="总税额" width="120" align="right">
            <template #default="scope">
              {{ scope.row.totalTax.toLocaleString('zh-CN', { style: 'currency', currency: 'CNY' }) }}
            </template>
          </el-table-column>
          <el-table-column prop="actualAmount" label="实际金额" width="120" align="right">
            <template #default="scope">
              {{ scope.row.actualAmount.toLocaleString('zh-CN', { style: 'currency', currency: 'CNY' }) }}
            </template>
          </el-table-column>
          <el-table-column prop="settlementDate" label="结算日期" width="180" />
          <el-table-column prop="status" label="结算状态" width="120">
            <template #default="scope">
              <el-tag :type="getStatusColor(scope.row.status)">
                {{ getStatusName(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="380" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">
              <el-icon><view /></el-icon>
              查看详情
            </el-button>
            <el-button type="warning" size="small" @click="handleEdit(scope.row)" :disabled="scope.row.status >= 2">
              <el-icon><edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)" :disabled="scope.row.status >= 2">
              <el-icon><delete /></el-icon>
              删除
            </el-button>
            <el-button type="success" size="small" @click="approveSettlement(scope.row)" v-if="scope.row.status === 3">
              <el-icon><check /></el-icon> 支付成功
            </el-button>
            <el-button type="info" size="small" @click="uploadReceipt(scope.row)" v-if="scope.row.status >= 4">
              <el-icon><upload /></el-icon> 上传回执
            </el-button>
          </template>
        </el-table-column>
        </el-table>
      </div>
      
      <!-- 分页区域 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>

  <!-- 结算审核对话框 -->
  <el-dialog
    v-model="auditVisible"
    title="确认支付"
    width="400px"
    :close-on-click-modal="false"
  >
    <el-form :model="auditForm" label-width="80px">
      <el-form-item label="审核意见">
        <el-input
          v-model="auditForm.comment"
          type="textarea"
          :rows="4"
          placeholder="请输入审核意见（可选）"
        />
      </el-form-item>
      <!-- 审核通过时需要输入密码 -->
      <el-form-item 
        label="审核密码" 
        prop="password"
      >
        <el-input
          v-model="auditForm.password"
          type="password"
          placeholder="请输入6位数字审核密码"
          maxlength="6"
          show-password
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="auditVisible = false">取消</el-button>
      <el-button type="primary" @click="confirmAudit" :loading="confirming">确认支付</el-button>
    </template>
  </el-dialog>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { View, Edit, Delete, Search, RefreshRight, Download, Check, Upload } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '../utils/axios'

export default {
  name: 'SettlementRecord',
  components: {
    View,
    Edit,
    Delete,
    Search,
    RefreshRight,
    Download,
    Check,
    Upload
  },
  setup() {
    // 初始化路由
    const router = useRouter()
    
    // 搜索表单
    const searchForm = reactive({
      settlementNo: '',
      companyId: '',
      settlementType: '',
      status: '',
      settlementDate: []
    })

    // 响应式数据初始化
    const settlementList = ref([])
    const selectedSettlements = ref([])
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    // 加载状态
    const loading = ref(false)

    // 审核对话框
    const auditVisible = ref(false)
    const confirming = ref(false)
    const auditForm = reactive({
      comment: '',
      password: ''
    })
    const currentAuditSettlement = ref(null)

    // 企业选项（模拟数据）
    const companyOptions = ref([
      { id: 1, companyName: '科技有限公司' },
      { id: 2, companyName: '贸易有限公司' }
    ])

    // 模拟数据 - 从原始组件提取的模拟数据
    const mockSettlementList = [
      {
        id: 1,
        settlementNo: 'JS202401150001',
        companyId: 1,
        companyName: '科技有限公司',
        settlementType: 1,
        totalAmount: 50100,
        totalTax: 1503,
        actualAmount: 48597,
        settlementDate: '2024-01-15',
        status: 2,
        createTime: '2024-01-15 10:30:00'
      },
      {
        id: 2,
        settlementNo: 'JS202401160001',
        companyId: 2,
        companyName: '贸易有限公司',
        settlementType: 0,
        totalAmount: 100,
        totalTax: 3,
        actualAmount: 97,
        settlementDate: '2024-01-16',
        status: 4,
        createTime: '2024-01-16 14:20:00'
      },
      {
        id: 3,
        settlementNo: 'JS202401170001',
        companyId: 1,
        companyName: '科技有限公司',
        settlementType: 1,
        totalAmount: 25000,
        totalTax: 750,
        actualAmount: 24250,
        settlementDate: '2024-01-17',
        status: 0,
        createTime: '2024-01-17 09:15:00'
      }
    ]

    // 获取结算单列表
    const getSettlementList = async () => {
      loading.value = true
      try {
        // 模拟网络延迟
        await new Promise(resolve => setTimeout(resolve, 300))
        
        // 使用模拟数据
        settlementList.value = mockSettlementList
        pagination.total = mockSettlementList.length
      } catch (error) {
        console.error('获取结算单列表失败:', error)
        ElMessage.error('获取数据失败，请稍后重试')
        settlementList.value = []
        pagination.total = 0
      } finally {
        loading.value = false
      }
    }

    // 获取状态名称
    const getStatusName = (status) => {
      const statusMap = {
        0: '待结算',
        1: '已结算',
        2: '已开票',
        3: '支付中',
        4: '已经支付',
        5: '已完成'
      }
      return statusMap[status] || '未知状态'
    }
    
    // 获取状态颜色
    const getStatusColor = (status) => {
      const colorMap = {
        0: 'info',
        1: 'primary',
        2: 'warning',
        3: 'warning',
        4: 'success',
        5: 'success'
      }
      return colorMap[status] || 'default'
    }

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      getSettlementList()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        settlementNo: '',
        companyId: '',
        settlementType: '',
        status: '',
        settlementDate: []
      })
      pagination.currentPage = 1
      getSettlementList()
    }

    // 分页大小变化
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      getSettlementList()
    }

    // 当前页码变化
    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      getSettlementList()
    }

    // 选择变化
    const handleSelectionChange = (selection) => {
      selectedSettlements.value = selection || []
    }

    // 查看结算单
    const handleView = (row) => {
      if (!row) {
        ElMessage.warning('请选择要查看的结算单')
        return
      }
      
      try {
        // 导航到结算页面并带上参数
        if (router) {
          router.push({ path: '/batch-settlement', query: { id: row.id, mode: 'view' } })
        }
      } catch (error) {
        console.error('导航失败:', error)
        ElMessage.error('页面跳转失败，请刷新页面重试')
      }
    }

    // 编辑结算单
    const handleEdit = (row) => {
      if (!row) {
        ElMessage.warning('请选择要编辑的结算单')
        return
      }
      
      try {
        // 导航到批量结算页面进行编辑
        if (router) {
          router.push({ path: '/batch-settlement', query: { id: row.id, mode: 'edit' } })
        }
      } catch (error) {
        console.error('编辑结算单失败:', error)
        ElMessage.error('编辑失败，请稍后重试')
      }
    }

    // 删除结算单
    const handleDelete = async (row) => {
      if (!row) {
        ElMessage.warning('请选择要删除的结算单')
        return
      }
      
      try {
        await ElMessageBox.confirm('确定要删除该结算单吗？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 模拟删除成功
        ElMessage.success('删除成功')
        getSettlementList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除结算单失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    // 打开结算审核对话框
    const approveSettlement = (row) => {
      currentAuditSettlement.value = row
      auditVisible.value = true
    }

    // 确认审核
    const confirmAudit = () => {
      // 验证密码格式（6位数字）
      const passwordRegex = /^\d{6}$/
      if (!passwordRegex.test(auditForm.password)) {
        ElMessage.error('请输入6位数字审核密码')
        return
      }
      
      // 模拟密码验证 - 实际项目中应替换为真实的密码验证逻辑
      if (auditForm.password !== '123456') { // 这里使用固定密码作为示例
        ElMessage.error('审核密码错误')
        return
      }
      
      confirming.value = true
      
      // 模拟API请求 - 实际项目中应替换为真实API调用
      setTimeout(() => {
        // 更新本地数据
        const index = settlementList.value.findIndex(item => item.id === currentAuditSettlement.value.id)
        if (index !== -1) {
          settlementList.value[index].status = 4 // 更新为已打款状态
          settlementList.value[index].auditComment = auditForm.comment
          settlementList.value[index].auditTime = new Date().toLocaleString()
        }
        
        // 关闭对话框
        auditVisible.value = false
        auditForm.comment = ''
        auditForm.password = ''
        confirming.value = false
        
        ElMessage.success('支付成功')
      }, 500)
    }

    // 导出查询结果
    const handleExport = () => {
      try {
        ElMessage.info('导出功能待实现')
      } catch (error) {
        console.error('导出失败:', error)
        ElMessage.error('导出失败，请稍后重试')
      }
    }

    // 页面挂载时获取数据
    onMounted(() => {
      getSettlementList()
    })

    // 上传回执
    const uploadReceipt = (row) => {
      if (!row) {
        ElMessage.warning('请选择结算记录')
        return
      }
      
      try {
        // 导航到回执上传页面并带上结算单信息
        router.push({
          path: '/fund/receipt-upload',
          query: {
            id: row.id,
            settlementNo: row.settlementNo,
            companyName: row.companyName
          }
        })
      } catch (error) {
        console.error('导航失败:', error)
        ElMessage.error('页面跳转失败，请刷新页面重试')
      }
    }
    
    return {
      searchForm,
      settlementList,
      selectedSettlements,
      pagination,
      loading,
      companyOptions,
      auditVisible,
      confirming,
      auditForm,
      getSettlementList,
      getStatusName,
      getStatusColor,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      handleView,
      handleEdit,
      handleDelete,
      handleExport,
      approveSettlement,
      confirmAudit,
      uploadReceipt
    }
  }
}
</script>

<style scoped>
.settlement-record {
  padding: 20px;
}

.section-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  border-left: 4px solid #409eff;
  padding-left: 12px;
}

.query-card {
  background: #f5f7fa;
  border-radius: 6px;
  padding: 15px;
  margin-bottom: 20px;
}

.filter-buttons {
  display: flex;
  gap: 10px;
}

.table-container {
  margin-bottom: 15px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 15px;
}
</style>
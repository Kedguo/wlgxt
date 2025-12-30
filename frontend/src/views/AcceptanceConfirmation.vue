<template>
  <div class="acceptance-confirmation">
    <h2>验收确认单管理</h2>
    <el-card>
      <div class="filter-bar">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="任务编号">
            <el-input v-model="searchForm.taskId" placeholder="请输入任务编号" clearable></el-input>
          </el-form-item>
          <el-form-item label="任务名称">
            <el-input v-model="searchForm.taskName" placeholder="请输入任务名称" clearable></el-input>
          </el-form-item>
          <el-form-item label="验收状态">
            <el-select v-model="searchForm.status" placeholder="请选择验收状态" clearable>
              <el-option label="待确认" value="pending"></el-option>
              <el-option label="已确认" value="confirmed"></el-option>
              <el-option label="已拒绝" value="rejected"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="结算日期">
            <el-date-picker
              v-model="searchForm.settlementDate"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            ></el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="confirmationList" style="width: 100%">
        <el-table-column prop="id" label="确认单ID" width="100"></el-table-column>
        <el-table-column prop="taskId" label="任务编号" width="120"></el-table-column>
        <el-table-column prop="taskName" label="任务名称" min-width="150"></el-table-column>
        <el-table-column prop="enterpriseName" label="用工企业" width="180"></el-table-column>
        <el-table-column prop="freelancerName" label="服务提供方" width="120"></el-table-column>
        <el-table-column prop="settlementAmount" label="结算金额" width="120">
          <template #default="scope">
            {{ formatCurrency(scope.row.settlementAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="settlementDate" label="结算日期" width="150"></el-table-column>
        <el-table-column prop="status" label="验收状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="hrConfirmed" label="企业确认" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.hrConfirmed ? 'success' : 'info'">
              {{ scope.row.hrConfirmed ? '已确认' : '待确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="freelancerConfirmed" label="灵工确认" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.freelancerConfirmed ? 'success' : 'info'">
              {{ scope.row.freelancerConfirmed ? '已确认' : '待确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button
              type="primary"
              size="small"
              @click="handleView(scope.row)"
            >
              <el-icon><View /></el-icon>查看
            </el-button>
            <el-button
              size="small"
              @click="handleDownload(scope.row)"
            >
              <el-icon><Download /></el-icon>下载
            </el-button>
            <el-button
              v-if="!scope.row.hrConfirmed"
              type="success"
              size="small"
              @click="handleHRConfirm(scope.row)"
            >
              <el-icon><Check /></el-icon>确认
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          v-model:page-size="pagination.pageSize"
          v-model:current-page="pagination.currentPage"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </el-card>

    <!-- 验收确认单详情对话框 -->
    <el-dialog
      title="验收确认单详情"
      v-model="detailDialogVisible"
      width="800px"
      top="10vh"
    >
      <div class="confirmation-detail">
        <div class="header">
          <h3>灵活用工任务验收确认单</h3>
        </div>
        <div class="content">
          <div class="info-section">
            <div class="info-row">
              <div class="info-label">任务编号</div>
              <div class="info-value">{{ currentConfirmation.taskId }}</div>
              <div class="info-label">任务名称</div>
              <div class="info-value">{{ currentConfirmation.taskName }}</div>
            </div>
            <div class="info-row">
              <div class="info-label">服务提供方</div>
              <div class="info-value">{{ currentConfirmation.freelancerName }} {{ getMaskedPhone(currentConfirmation.freelancerPhone) }}</div>
              <div class="info-label">用工企业</div>
              <div class="info-value">{{ currentConfirmation.enterpriseName }}</div>
            </div>
            <div class="info-row">
              <div class="info-label">任务周期</div>
              <div class="info-value">{{ currentConfirmation.taskStartDate }} ~ {{ currentConfirmation.taskEndDate }}</div>
              <div class="info-label">结算日期</div>
              <div class="info-value">{{ currentConfirmation.settlementDate }}</div>
            </div>
            <div class="info-row">
              <div class="info-label">结算金额（含税）</div>
              <div class="info-value amount">{{ formatCurrency(currentConfirmation.settlementAmount) }}</div>
            </div>
          </div>
          
          <div class="delivery-section">
            <h4>交付物清单</h4>
            <el-table v-if="currentConfirmation.deliveryList && currentConfirmation.deliveryList.length > 0" :data="currentConfirmation.deliveryList" style="width: 100%">
              <el-table-column prop="fileName" label="交付物名称"></el-table-column>
              <el-table-column prop="fileType" label="文件类型" width="100"></el-table-column>
              <el-table-column prop="uploadTime" label="上传时间" width="160"></el-table-column>
            </el-table>
            <div v-else class="no-data">暂无交付物</div>
          </div>
          
          <div class="declaration-section">
            <h4>双方声明</h4>
            <p class="declaration-text">双方确认任务已按约定完成，无任何异议</p>
          </div>
          
          <div class="footer-info">
            <div class="confirm-info">
              <div>企业确认：
                <span v-if="currentConfirmation.hrConfirmed" class="confirmed">已确认</span>
                <span v-else class="pending">待确认</span>
              </div>
              <div>灵工确认：
                <span v-if="currentConfirmation.freelancerConfirmed" class="confirmed">已确认</span>
                <span v-else class="pending">待确认</span>
              </div>
            </div>
            <div class="generate-time">生成时间：{{ currentConfirmation.generatedTime }}</div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="handleDownload(currentConfirmation)">下载确认单</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, Download, Check } from '@element-plus/icons-vue'
import axios from '../utils/axios'
import html2pdf from 'html2pdf.js'

// 搜索表单
const searchForm = ref({
  taskId: '',
  taskName: '',
  status: '',
  settlementDate: []
})

// 验收确认单列表数据
const confirmationList = ref([])

// 分页数据
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 详情对话框
const detailDialogVisible = ref(false)
const currentConfirmation = ref({})

// 模拟数据
const mockConfirmationList = [
  {
    id: 1,
    taskId: 'TASK001',
    taskName: '网站开发任务',
    enterpriseName: '科技有限公司',
    freelancerName: '张三',
    freelancerPhone: '13812345678',
    taskStartDate: '2024-01-01',
    taskEndDate: '2024-01-15',
    settlementAmount: 10000.00,
    settlementDate: '2024-01-16',
    status: 'pending',
    hrConfirmed: true,
    freelancerConfirmed: false,
    generatedTime: '2024-01-16 10:30:00',
    deliveryList: [
      { fileName: '项目需求文档.pdf', fileType: 'PDF', uploadTime: '2024-01-15 14:30:00' },
      { fileName: '网站设计稿.zip', fileType: '压缩包', uploadTime: '2024-01-15 15:20:00' }
    ]
  },
  {
    id: 2,
    taskId: 'TASK002',
    taskName: '数据录入任务',
    enterpriseName: '贸易有限公司',
    freelancerName: '李四',
    freelancerPhone: '13987654321',
    taskStartDate: '2024-01-05',
    taskEndDate: '2024-01-10',
    settlementAmount: 5000.00,
    settlementDate: '2024-01-11',
    status: 'confirmed',
    hrConfirmed: true,
    freelancerConfirmed: true,
    generatedTime: '2024-01-11 09:15:00',
    deliveryList: [
      { fileName: '数据录入结果.xlsx', fileType: 'Excel', uploadTime: '2024-01-10 16:45:00' }
    ]
  }
]

// 获取验收确认单列表
const getConfirmationList = () => {
  // 实际项目中调用API
  // const res = await axios.get('/acceptance-confirmation/list', {
  //   params: {
  //     page: pagination.currentPage,
  //     pageSize: pagination.pageSize,
  //     ...searchForm.value
  //   }
  // })
  // confirmationList.value = res.data.records
  // pagination.total = res.data.total
  
  // 模拟数据
  confirmationList.value = mockConfirmationList
  pagination.total = mockConfirmationList.length
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  getConfirmationList()
}

// 重置
const handleReset = () => {
  searchForm.value = {
    taskId: '',
    taskName: '',
    status: '',
    settlementDate: []
  }
  getConfirmationList()
}

// 分页处理
const handleSizeChange = (size) => {
  pagination.pageSize = size
  getConfirmationList()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  getConfirmationList()
}

// 查看验收确认单详情
const handleView = (row) => {
  currentConfirmation.value = { ...row }
  detailDialogVisible.value = true
}

// 下载验收确认单
const handleDownload = (confirmation) => {
  if (!confirmation) return
  
  try {
    // 创建临时元素用于生成PDF
    const element = document.createElement('div')
    element.className = 'pdf-content'
    element.innerHTML = `
      <div class="pdf-header">
        <h3>灵活用工任务验收确认单</h3>
      </div>
      <div class="pdf-content">
        <div class="pdf-info-section">
          <div class="pdf-info-row">
            <div class="pdf-info-label">任务编号</div>
            <div class="pdf-info-value">${confirmation.taskId}</div>
            <div class="pdf-info-label">任务名称</div>
            <div class="pdf-info-value">${confirmation.taskName}</div>
          </div>
          <div class="pdf-info-row">
            <div class="pdf-info-label">服务提供方</div>
            <div class="pdf-info-value">${confirmation.freelancerName} ${getMaskedPhone(confirmation.freelancerPhone)}</div>
            <div class="pdf-info-label">用工企业</div>
            <div class="pdf-info-value">${confirmation.enterpriseName}</div>
          </div>
          <div class="pdf-info-row">
            <div class="pdf-info-label">任务周期</div>
            <div class="pdf-info-value">${confirmation.taskStartDate} ~ ${confirmation.taskEndDate}</div>
            <div class="pdf-info-label">结算日期</div>
            <div class="pdf-info-value">${confirmation.settlementDate}</div>
          </div>
          <div class="pdf-info-row">
            <div class="pdf-info-label">结算金额（含税）</div>
            <div class="pdf-info-value amount">${formatCurrency(confirmation.settlementAmount)}</div>
          </div>
        </div>
        
        <div class="pdf-delivery-section">
          <h4>交付物清单</h4>
          <div class="pdf-delivery-list">
            ${confirmation.deliveryList && confirmation.deliveryList.length > 0 ? 
              confirmation.deliveryList.map(item => `<div class="pdf-delivery-item">${item.fileName}（${item.fileType}）</div>`).join('') : 
              '<div class="pdf-no-data">暂无交付物</div>'
            }
          </div>
        </div>
        
        <div class="pdf-declaration-section">
          <h4>双方声明</h4>
          <p class="pdf-declaration-text">双方确认任务已按约定完成，无任何异议</p>
        </div>
        
        <div class="pdf-footer-info">
          <div class="pdf-confirm-info">
            <div>企业确认：${confirmation.hrConfirmed ? '已确认' : '待确认'}</div>
            <div>灵工确认：${confirmation.freelancerConfirmed ? '已确认' : '待确认'}</div>
          </div>
          <div class="pdf-generate-time">生成时间：${confirmation.generatedTime}</div>
        </div>
      </div>
    `
    
    // 添加临时元素到页面
    document.body.appendChild(element)
    
    // 配置pdf生成选项
    const options = {
      margin: 10,
      filename: `验收确认单_${confirmation.taskId}.pdf`,
      image: { type: 'jpeg', quality: 0.98 },
      html2canvas: { scale: 2 },
      jsPDF: { unit: 'mm', format: 'a4', orientation: 'portrait' }
    }
    
    // 生成并下载PDF
    html2pdf().set(options).from(element).save().then(() => {
      // 下载完成后移除临时元素
      document.body.removeChild(element)
      ElMessage.success('验收确认单下载成功')
    })
  } catch (error) {
    ElMessage.error('下载失败，请重试')
  }
}

// 企业HR确认
const handleHRConfirm = (row) => {
  ElMessageBox.confirm('确定要确认该验收确认单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 实际项目中调用API
      // await axios.post(`/acceptance-confirmation/hr-confirm/${row.id}`)
      
      // 模拟确认
      row.hrConfirmed = true
      if (row.freelancerConfirmed) {
        row.status = 'confirmed'
      }
      ElMessage.success('确认成功')
    } catch (error) {
      ElMessage.error('确认失败，请重试')
    }
  }).catch(() => {
    // 取消确认
  })
}

// 格式化金额
const formatCurrency = (amount) => {
  return new Intl.NumberFormat('zh-CN', {
    style: 'currency',
    currency: 'CNY'
  }).format(amount)
}

// 格式化手机号（脱敏）
const getMaskedPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// 获取状态标签
const getStatusLabel = (status) => {
  const statusMap = {
    'pending': '待确认',
    'confirmed': '已确认',
    'rejected': '已拒绝'
  }
  return statusMap[status] || status
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    'pending': 'warning',
    'confirmed': 'success',
    'rejected': 'danger'
  }
  return typeMap[status] || 'info'
}

// 初始化
onMounted(() => {
  getConfirmationList()
})
</script>

<style scoped>
.acceptance-confirmation {
  padding: 20px;
}

.filter-bar {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

/* 确认单详情样式 */
.confirmation-detail {
  font-size: 14px;
  line-height: 1.6;
}

.confirmation-detail .header {
  text-align: center;
  margin-bottom: 30px;
}

.confirmation-detail .header h3 {
  font-size: 20px;
  font-weight: bold;
  margin: 0;
}

.confirmation-detail .content {
  background: white;
}

.confirmation-detail .info-section {
  margin-bottom: 30px;
}

.confirmation-detail .info-row {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 15px;
}

.confirmation-detail .info-label {
  width: 120px;
  font-weight: bold;
  margin-right: 10px;
}

.confirmation-detail .info-value {
  flex: 1;
  margin-right: 30px;
}

.confirmation-detail .info-value.amount {
  font-size: 16px;
  color: #ff6b6b;
  font-weight: bold;
}

.confirmation-detail .delivery-section {
  margin-bottom: 30px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 5px;
}

.confirmation-detail .delivery-section h4 {
  margin-top: 0;
  margin-bottom: 15px;
  font-size: 16px;
}

.confirmation-detail .declaration-section {
  margin-bottom: 30px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 5px;
}

.confirmation-detail .declaration-section h4 {
  margin-top: 0;
  margin-bottom: 10px;
  font-size: 16px;
}

.confirmation-detail .declaration-text {
  text-align: center;
  font-weight: bold;
  margin: 0;
}

.confirmation-detail .footer-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 40px;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.confirmation-detail .confirm-info {
  display: flex;
  gap: 30px;
}

.confirmation-detail .generate-time {
  color: #666;
  font-size: 12px;
}

/* PDF样式 */
.pdf-content {
  padding: 20px;
  font-size: 14px;
  line-height: 1.6;
  display: none;
}

.pdf-header {
  text-align: center;
  margin-bottom: 30px;
}

.pdf-header h3 {
  font-size: 20px;
  font-weight: bold;
  margin: 0;
}

.pdf-info-section {
  margin-bottom: 30px;
}

.pdf-info-row {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 15px;
}

.pdf-info-label {
  width: 120px;
  font-weight: bold;
  margin-right: 10px;
}

.pdf-info-value {
  flex: 1;
  margin-right: 30px;
}

.pdf-info-value.amount {
  font-size: 16px;
  color: #ff6b6b;
  font-weight: bold;
}

.pdf-delivery-section {
  margin-bottom: 30px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 5px;
}

.pdf-delivery-section h4 {
  margin-top: 0;
  margin-bottom: 15px;
  font-size: 16px;
}

.pdf-delivery-item {
  margin-bottom: 5px;
}

.pdf-no-data {
  color: #666;
  font-style: italic;
}

.pdf-declaration-section {
  margin-bottom: 30px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 5px;
}

.pdf-declaration-section h4 {
  margin-top: 0;
  margin-bottom: 10px;
  font-size: 16px;
}

.pdf-declaration-text {
  text-align: center;
  font-weight: bold;
  margin: 0;
}

.pdf-footer-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 40px;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.pdf-confirm-info {
  display: flex;
  gap: 30px;
}

.pdf-generate-time {
  color: #666;
  font-size: 12px;
}
</style>
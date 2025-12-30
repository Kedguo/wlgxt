<template>
  <div class="commission-settlement-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>佣金结算</h2>
          <div class="header-buttons">
            <el-button type="primary" @click="handleSettlement">
              <el-icon><Check /></el-icon> 开始结算
            </el-button>
            <el-button @click="handleDownloadStatement">
              <el-icon><Download /></el-icon> 下载对账单
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 查询条件 -->
      <el-form :inline="true" :model="searchForm" style="margin-bottom: 20px">
        <el-form-item label="渠道名称">
          <el-select v-model="searchForm.channelId" placeholder="请选择渠道" style="width: 200px">
            <el-option v-for="channel in channelOptions" :key="channel.id" :label="channel.name" :value="channel.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="归属企业">
          <el-input v-model="searchForm.enterpriseName" placeholder="请输入企业名称" style="width: 200px" />
        </el-form-item>
        <el-form-item label="企业当月流水">
          <el-input-number v-model="searchForm.minAmount" :min="0" placeholder="最小" style="width: 100px" />
          <span style="margin: 0 10px">-</span>
          <el-input-number v-model="searchForm.maxAmount" :min="0" placeholder="最大" style="width: 100px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" style="width: 150px">
            <el-option label="待确认" value="pending" />
            <el-option label="已确认" value="confirmed" />
            <el-option label="已打款" value="paid" />
            <el-option label="完成" value="completed" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 结算概览 -->
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <div class="stat-label">待结算金额</div>
              <div class="stat-value">¥123,456.78</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <div class="stat-label">已结算金额</div>
              <div class="stat-value">¥890,123.45</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <div class="stat-label">待确认金额</div>
              <div class="stat-value">¥67,890.12</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <div class="stat-label">结算笔数</div>
              <div class="stat-value">1234笔</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 结算列表 -->
      <el-table :data="settlementList" style="width: 100%">
        <el-table-column prop="id" label="结算单号" width="180" />
        <el-table-column prop="channelName" label="渠道名称" width="150" />
        <el-table-column prop="enterpriseName" label="归属企业" width="180" />
        <el-table-column prop="monthlyAmount" label="企业当月发放流水(元)" width="180">
          <template #default="scope">
            ¥{{ scope.row.monthlyAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="profitRate" label="利润比例(%)" width="120">
          <template #default="scope">
            {{ scope.row.profitRate }}%
          </template>
        </el-table-column>
        <el-table-column prop="settlementAmount" label="应结佣金(元)" width="150">
          <template #default="scope">
            <span style="color: #20a0ff; font-weight: bold">¥{{ scope.row.settlementAmount.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="settlementDate" label="结算日期" width="150" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button-group>
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                <el-icon><View /></el-icon> 查看详情
              </el-button>
              <el-button v-if="scope.row.status === 'pending'" type="warning" size="small" @click="handleUploadInvoice(scope.row)">
                <el-icon><Upload /></el-icon> 上传发票
              </el-button>
              <el-button v-if="scope.row.status === 'pending'" type="success" size="small" @click="handleConfirm(scope.row)">
                <el-icon><Check /></el-icon> 确认佣金
              </el-button>
              <el-button v-if="scope.row.status === 'confirmed'" type="warning" size="small" @click="handleUploadReceipt(scope.row)">
                <el-icon><Upload /></el-icon> 上传回执
              </el-button>
              <el-button v-if="scope.row.status === 'confirmed'" type="success" size="small" @click="handlePayment(scope.row)">
                <el-icon><Money /></el-icon> 打款完成
              </el-button>
              <el-button v-if="scope.row.status === 'paid'" type="success" size="small" @click="handleComplete(scope.row)">
                <el-icon><Check /></el-icon> 完成结算
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 详情弹窗 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="佣金结算详情"
      width="700px"
    >
      <div v-if="selectedSettlement" class="detail-container">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="结算单号">{{ selectedSettlement.id }}</el-descriptions-item>
          <el-descriptions-item label="渠道名称">{{ selectedSettlement.channelName }}</el-descriptions-item>
          <el-descriptions-item label="归属企业">{{ selectedSettlement.enterpriseName }}</el-descriptions-item>
          <el-descriptions-item label="企业当月发放流水">{{ selectedSettlement.monthlyAmount.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="利润比例(%)">{{ selectedSettlement.profitRate }}%</el-descriptions-item>
          <el-descriptions-item label="应结佣金">{{ selectedSettlement.settlementAmount.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="结算日期">{{ selectedSettlement.settlementDate }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ getStatusText(selectedSettlement.status) }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ selectedSettlement.remark || '无' }}</el-descriptions-item>
        </el-descriptions>
        
        <!-- 每日记录 -->
        <div class="daily-records">
          <h3 style="margin-top: 20px; margin-bottom: 10px">每日记录</h3>
          <el-table :data="selectedSettlement.dailyRecords" style="width: 100%" size="small">
            <el-table-column prop="date" label="日期" width="120" />
            <el-table-column prop="amount" label="流水金额(元)" width="130">
              <template #default="scope">
                ¥{{ scope.row.amount.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="description" label="说明" />
          </el-table>
        </div>
        
        <!-- 附件信息 -->
        <div class="attachments" v-if="selectedSettlement.attachments && selectedSettlement.attachments.length > 0">
          <h3 style="margin-top: 20px; margin-bottom: 10px">附件信息</h3>
          <el-upload-list
            :files="selectedSettlement.attachments"
            :list-type="'text'"
          >
            <template #file="{ file }">
              <div class="file-item">
                <span>{{ file.name }}</span>
                <el-button type="text" size="small" @click="handleDownloadFile(file)">
                  <el-icon><Download /></el-icon> 下载
                </el-button>
              </div>
            </template>
          </el-upload-list>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 上传发票弹窗 -->
    <el-dialog
      v-model="uploadInvoiceDialogVisible"
      title="上传渠道发票"
      width="500px"
    >
      <div class="upload-container">
        <el-upload
          ref="uploadInvoiceRef"
          :action="'/api/upload/invoice'"
          :on-success="handleInvoiceUploadSuccess"
          :on-error="handleInvoiceUploadError"
          :file-list="invoiceFileList"
          accept=".pdf,.jpg,.jpeg,.png"
          :auto-upload="false"
        >
          <el-button type="primary">
            <el-icon><Upload /></el-icon> 选择文件
          </el-button>
          <template #tip>
            <div class="el-upload__tip">
              支持上传PDF、JPG、JPEG、PNG格式文件
            </div>
          </template>
        </el-upload>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="uploadInvoiceDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="uploadInvoiceRef.submit()">上传</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 上传打款回执弹窗 -->
    <el-dialog
      v-model="uploadReceiptDialogVisible"
      title="上传打款回执"
      width="500px"
    >
      <div class="upload-container">
        <el-upload
          ref="uploadReceiptRef"
          :action="'/api/upload/receipt'"
          :on-success="handleReceiptUploadSuccess"
          :on-error="handleReceiptUploadError"
          :file-list="receiptFileList"
          accept=".pdf,.jpg,.jpeg,.png"
          :auto-upload="false"
        >
          <el-button type="primary">
            <el-icon><Upload /></el-icon> 选择文件
          </el-button>
          <template #tip>
            <div class="el-upload__tip">
              支持上传PDF、JPG、JPEG、PNG格式文件
            </div>
          </template>
        </el-upload>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="uploadReceiptDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="uploadReceiptRef.submit()">上传</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 开始结算弹窗 -->
    <el-dialog
      v-model="settlementDialogVisible"
      title="按周期开始结算"
      width="500px"
    >
      <div class="settlement-container">
        <el-form :model="settlementForm" label-width="100px">
          <el-form-item label="结算周期" required>
            <el-date-picker
              v-model="settlementForm.month"
              type="month"
              format="YYYY-MM"
              value-format="YYYY-MM"
              placeholder="选择结算周期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="结算备注">
            <el-input
              v-model="settlementForm.remark"
              type="textarea"
              rows="3"
              placeholder="请输入结算备注"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="settlementDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleConfirmSettlement">确认结算</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onUnmounted } from 'vue'
import { Check, View, Money, Download, Upload, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 模拟渠道数据
const channelOptions = ref([
  { id: 1, name: '渠道A' },
  { id: 2, name: '渠道B' },
  { id: 3, name: '渠道C' }
])

// 查询表单
const searchForm = reactive({
  channelId: '',
  enterpriseName: '',
  minAmount: null,
  maxAmount: null,
  status: ''
})

// 计算应结佣金
const calculateSettlementAmount = (monthlyAmount, profitRate) => {
  return (monthlyAmount * profitRate / 100).toFixed(2)
}

// 模拟结算数据
const settlementList = ref([
  {
    id: 'SETTLE_20230101_001', 
    channelName: '渠道A', 
    enterpriseName: '企业1',
    monthlyAmount: 500000.00,
    profitRate: 5.0,
    settlementAmount: calculateSettlementAmount(500000.00, 5.0), 
    settlementDate: '2023-01-01', 
    status: 'pending',
    remark: '1月份佣金结算',
    dailyRecords: [
      { date: '2023-01-15', amount: 200000.00, description: '15日流水' },
      { date: '2023-01-20', amount: 150000.00, description: '20日流水' },
      { date: '2023-01-25', amount: 150000.00, description: '25日流水' }
    ],
    attachments: []
  },
  {
    id: 'SETTLE_20230101_002', 
    channelName: '渠道B', 
    enterpriseName: '企业2',
    monthlyAmount: 350000.50,
    profitRate: 8.5,
    settlementAmount: calculateSettlementAmount(350000.50, 8.5), 
    settlementDate: '2023-01-01', 
    status: 'confirmed',
    remark: '1月份佣金结算',
    dailyRecords: [
      { date: '2023-01-10', amount: 150000.50, description: '10日流水' },
      { date: '2023-01-20', amount: 200000.00, description: '20日流水' }
    ],
    attachments: [
      { name: '渠道发票.pdf', url: '/api/files/invoice1.pdf', uid: '1' }
    ]
  },
  {
    id: 'SETTLE_20230102_001', 
    channelName: '渠道A', 
    enterpriseName: '企业3',
    monthlyAmount: 420000.75,
    profitRate: 3.0,
    settlementAmount: calculateSettlementAmount(420000.75, 3.0), 
    settlementDate: '2023-01-02', 
    status: 'paid',
    remark: '1月份佣金结算',
    dailyRecords: [
      { date: '2023-01-18', amount: 220000.75, description: '18日流水' },
      { date: '2023-01-28', amount: 200000.00, description: '28日流水' }
    ],
    attachments: [
      { name: '渠道发票.pdf', url: '/api/files/invoice2.pdf', uid: '2' },
      { name: '打款回执.pdf', url: '/api/files/receipt2.pdf', uid: '3' }
    ]
  },
  {
    id: 'SETTLE_20230103_001', 
    channelName: '渠道C', 
    enterpriseName: '企业4',
    monthlyAmount: 180000.25,
    profitRate: 2.5,
    settlementAmount: calculateSettlementAmount(180000.25, 2.5), 
    settlementDate: '2023-01-03', 
    status: 'completed',
    remark: '1月份佣金结算',
    dailyRecords: [
      { date: '2023-01-12', amount: 100000.25, description: '12日流水' },
      { date: '2023-01-22', amount: 80000.00, description: '22日流水' }
    ],
    attachments: [
      { name: '渠道发票.pdf', url: '/api/files/invoice3.pdf', uid: '4' },
      { name: '打款回执.pdf', url: '/api/files/receipt3.pdf', uid: '5' }
    ]
  }
])

// 弹窗相关
const detailDialogVisible = ref(false)
const uploadInvoiceDialogVisible = ref(false)
const uploadReceiptDialogVisible = ref(false)
const selectedSettlement = ref(null)

// 上传相关
const uploadInvoiceRef = ref()
const uploadReceiptRef = ref()
const invoiceFileList = ref([])
const receiptFileList = ref([])

// 开始结算弹窗相关
const settlementDialogVisible = ref(false)
const settlementForm = reactive({
  month: '',
  remark: ''
})

// 获取状态类型
const getStatusType = (status) => {
  switch(status) {
    case 'pending': return 'warning'
    case 'confirmed': return 'success'
    case 'paid': return 'success'
    case 'completed': return 'success'
    default: return ''
  }
}

// 获取状态文本
const getStatusText = (status) => {
  switch(status) {
    case 'pending': return '待确认'
    case 'confirmed': return '已确认'
    case 'paid': return '已打款'
    case 'completed': return '完成'
    default: return ''
  }
}

// 开始结算
const handleSettlement = () => {
  // 清空表单
  // 默认选择当前月份
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  settlementForm.month = `${year}-${month}`
  settlementForm.remark = ''
  settlementDialogVisible.value = true
}

// 确认结算 - 按周期结算所有渠道商
const handleConfirmSettlement = () => {
  try {
    // 表单验证
    if (!settlementForm.month) {
      ElMessage.warning('请选择结算周期')
      return
    }
    
    // 生成结算单号前缀
    const date = new Date()
    const dateStr = date.toISOString().slice(0, 10).replace(/-/g, '')
    
    // 遍历所有渠道商，为每个渠道商生成结算记录
    channelOptions.value.forEach((channel, index) => {
      // 生成模拟数据进行结算
      // 注意：实际项目中应该调用后端API获取真实数据
      const mockMonthlyAmount = Math.random() * 1000000.00 + 100000.00 // 10万-110万随机金额
      const mockProfitRate = parseFloat((Math.random() * 8.0 + 2.0).toFixed(1)) // 2.0%-10.0%随机利润率
      const mockSettlementAmount = calculateSettlementAmount(mockMonthlyAmount, mockProfitRate)
      
      // 生成唯一结算单号
      const randomNum = String(Math.floor(Math.random() * 1000) + index * 1000).padStart(4, '0')
      const settlementId = `SETTLE_${dateStr}_${randomNum}`
      
      // 创建新的结算记录
      const newSettlement = {
        id: settlementId,
        channelName: channel.name,
        enterpriseName: `企业${channel.id}`, // 模拟企业名称
        monthlyAmount: parseFloat(mockMonthlyAmount.toFixed(2)),
        profitRate: parseFloat(mockProfitRate),
        settlementAmount: parseFloat(mockSettlementAmount),
        settlementDate: date.toISOString().slice(0, 10),
        status: 'pending',
        remark: settlementForm.remark || `${settlementForm.month}月份佣金结算`,
        dailyRecords: [
          { date: `${settlementForm.month}-15`, amount: parseFloat((mockMonthlyAmount * 0.4).toFixed(2)), description: '15日流水' },
          { date: `${settlementForm.month}-20`, amount: parseFloat((mockMonthlyAmount * 0.3).toFixed(2)), description: '20日流水' },
          { date: `${settlementForm.month}-25`, amount: parseFloat((mockMonthlyAmount * 0.3).toFixed(2)), description: '25日流水' }
        ],
        attachments: []
      }
      
      // 添加到结算列表
      settlementList.value.unshift(newSettlement)
    })
    
    // 提示成功
    ElMessage.success(`已为所有渠道商生成${settlementForm.month}月份的结算单`)
  } catch (error) {
    console.error('结算失败:', error)
    ElMessage.error('结算过程中发生错误，请稍后重试')
  } finally {
    // 无论成功失败都关闭弹窗
    settlementDialogVisible.value = false
  }
}

// 下载对账单
const handleDownloadStatement = () => {
  ElMessage.info('下载对账单功能开发中')
}

// 查询
const handleSearch = () => {
  ElMessage.info('查询功能开发中')
}

// 重置查询
const handleReset = () => {
  searchForm.channelId = ''
  searchForm.enterpriseName = ''
  searchForm.minAmount = null
  searchForm.maxAmount = null
  searchForm.status = ''
  ElMessage.info('重置查询条件')
}

// 查看详情
const handleView = (row) => {
  selectedSettlement.value = row
  detailDialogVisible.value = true
}

// 确认佣金
const handleConfirm = (row) => {
  ElMessageBox.confirm(
    `确定要确认渠道「${row.channelName}」的佣金结算吗？`,
    '确认佣金',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    row.status = 'confirmed'
    ElMessage.success('佣金确认成功')
  }).catch(() => {
    ElMessage.info('已取消确认')
  })
}

// 上传发票
const handleUploadInvoice = (row) => {
  selectedSettlement.value = row
  invoiceFileList.value = []
  uploadInvoiceDialogVisible.value = true
}

// 打款完成
const handlePayment = (row) => {
  ElMessageBox.confirm(
    `确定已完成对渠道「${row.channelName}」的打款吗？`,
    '打款确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    row.status = 'paid'
    ElMessage.success('打款完成')
  }).catch(() => {
    ElMessage.info('已取消打款确认')
  })
}

// 完成结算
const handleComplete = (row) => {
  ElMessageBox.confirm(
    `确定要将渠道「${row.channelName}」的佣金结算标记为完成吗？`,
    '完成结算',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(() => {
    row.status = 'completed'
    ElMessage.success('结算完成')
  }).catch(() => {
    ElMessage.info('已取消操作')
  })
}

// 上传打款回执
const handleUploadReceipt = (row) => {
  selectedSettlement.value = row
  receiptFileList.value = []
  uploadReceiptDialogVisible.value = true
}



// 发票上传成功
const handleInvoiceUploadSuccess = (response, file, fileList) => {
  ElMessage.success('发票上传成功')
  // 将发票添加到结算记录的附件中
  if (selectedSettlement.value) {
    if (!selectedSettlement.value.attachments) {
      selectedSettlement.value.attachments = []
    }
    selectedSettlement.value.attachments.push({
      name: file.name,
      url: response.url,
      uid: file.uid
    })
  }
  uploadInvoiceDialogVisible.value = false
}

// 发票上传失败
const handleInvoiceUploadError = (error, file, fileList) => {
  ElMessage.error('发票上传失败')
}

// 回执上传成功
const handleReceiptUploadSuccess = (response, file, fileList) => {
  ElMessage.success('打款回执上传成功')
  // 将回执添加到结算记录的附件中
  if (selectedSettlement.value) {
    if (!selectedSettlement.value.attachments) {
      selectedSettlement.value.attachments = []
    }
    selectedSettlement.value.attachments.push({
      name: file.name,
      url: response.url,
      uid: file.uid
    })
  }
  uploadReceiptDialogVisible.value = false
}

// 回执上传失败
const handleReceiptUploadError = (error, file, fileList) => {
  ElMessage.error('打款回执上传失败')
}

// 下载文件
const handleDownloadFile = (file) => {
  ElMessage.info(`下载文件：${file.name}`)
}

// 组件卸载时清理引用，防止DOM引用错误
onUnmounted(() => {
  // 清理文件上传相关引用
  if (uploadInvoiceRef.value) {
    uploadInvoiceRef.value = null
  }
  if (uploadReceiptRef.value) {
    uploadReceiptRef.value = null
  }
  invoiceFileList.value = []
  receiptFileList.value = []
  // 清理对话框状态
  uploadInvoiceDialogVisible.value = false
  uploadReceiptDialogVisible.value = false
  settlementDialogVisible.value = false
})
</script>

<style scoped>
.commission-settlement-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: bold;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #20a0ff;
}
</style>
<template>
  <el-dialog
    v-model="dialogVisible"
    title="结算测算"
    width="900px"
    @close="handleClose"
  >
    <div class="calculator-container">
      <!-- 上传测算表格 -->
      <div class="section">
        <h3 class="section-title">上传测算表格</h3>
        <el-upload
          class="upload-demo"
          drag
          action=""
          :on-change="handleFileChange"
          :auto-upload="false"
          accept=".xlsx, .xls"
          :limit="1"
        >
          <el-icon class="el-icon--upload"><upload-filled /></el-icon>
          <div class="el-upload__text">
            点击或拖拽文件到此区域上传<br>
            <span class="el-upload__hint">支持上传Excel表格（格式与真实导入模板一致）</span>
          </div>
        </el-upload>
        <div v-if="uploadedFile" class="uploaded-file-info">
          <el-tag type="success">{{ uploadedFile.name }}</el-tag>
          <el-button type="text" size="small" @click="clearFile">移除</el-button>
        </div>
      </div>

      <!-- 费用承担比例设置 -->
      <div class="section">
        <h3 class="section-title">费用承担比例设置</h3>
        <div class="ratio-setting">
          <el-form-item label="企业承担服务费比例">
            <el-input-number
              v-model="companyRatio"
              :min="0"
              :max="100"
              :step="1"
              @change="handleCompanyRatioChange"
            >
              <template #append>%</template>
            </el-input-number>
          </el-form-item>
          <div class="ratio-separator">+</div>
          <el-form-item label="个人承担服务费比例">
            <el-input-number
              v-model="personalRatio"
              :min="0"
              :max="100"
              :step="1"
              @change="handlePersonalRatioChange"
            >
              <template #append>%</template>
            </el-input-number>
          </el-form-item>
          <div class="ratio-separator">=</div>
          <div class="ratio-total" :class="{ 'invalid': Math.abs(companyRatio + personalRatio - 100) > 0.1 }">
            {{ companyRatio + personalRatio }}%
            <span v-if="Math.abs(companyRatio + personalRatio - 100) > 0.1" class="error-text">（必须等于100%）</span>
          </div>
        </div>
        <div class="ratio-tip">
          <el-icon><info-filled /></el-icon>
          如企业承担70%，则个人承担30%。修改任一比例时，另一比例将自动调整以确保总和为100%
        </div>
      </div>

      <!-- 测算按钮 -->
      <div class="calculate-action">
        <el-button 
          type="primary" 
          size="large" 
          @click="calculateTax"
          :disabled="!uploadedFile || Math.abs(companyRatio + personalRatio - 100) > 0.1"
        >
          <el-icon><document /></el-icon>
          开始测算
        </el-button>
      </div>

      <!-- 个人所得税测算结果 -->
      <div v-if="calculationResults.length > 0" class="section">
        <h3 class="section-title">测算结果</h3>
        <el-table :data="calculationResults" stripe style="width: 100%">
          <el-table-column prop="name" label="姓名" width="120" />
          <el-table-column prop="idCard" label="身份证号" width="180" />
          <el-table-column prop="originalAmount" label="应发金额" width="120" align="right">
            <template #default="scope">
              ¥{{ formatAmount(scope.row.originalAmount) }}
            </template>
          </el-table-column>
          <el-table-column prop="companyServiceFee" label="企业服务费分摊" width="140" align="right">
            <template #default="scope">
              ¥{{ formatAmount(scope.row.companyServiceFee) }}
            </template>
          </el-table-column>
          <el-table-column prop="personalServiceFee" label="个人服务费分摊" width="140" align="right">
            <template #default="scope">
              ¥{{ formatAmount(scope.row.personalServiceFee) }}
            </template>
          </el-table-column>
          <el-table-column prop="actualIncome" label="实际收入" width="120" align="right">
            <template #default="scope">
              ¥{{ formatAmount(scope.row.actualIncome) }}
            </template>
          </el-table-column>
          <el-table-column prop="personalTax" label="劳务报酬个税" width="120" align="right">
            <template #default="scope">
              ¥{{ formatAmount(scope.row.personalTax) }}
            </template>
          </el-table-column>
          <el-table-column prop="finalAmount" label="最终实发金额" width="120" align="right">
            <template #default="scope">
              <span class="final-amount">¥{{ formatAmount(scope.row.finalAmount) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="viewDetail(scope.row)">查看明细</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled, InfoFilled, Document } from '@element-plus/icons-vue'

// Props
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['close'])

// Data with proper initialization
const dialogVisible = ref(props.visible)
const uploadedFile = ref(null)
const companyRatio = ref(70)
const personalRatio = ref(30)
const calculationResults = ref([])
const uploadInputRef = ref(null)

// Watch for visible prop changes
watch(() => props.visible, (newVal) => {
  dialogVisible.value = newVal
}, { immediate: true })

// Methods
const handleFileChange = (file) => {
  // 立即清除旧数据，避免混淆
  calculationResults.value = []
  
  // 检查文件类型，使用更严格的检查
  const validExtensions = ['xlsx', 'xls']
  const fileExtension = file.name.split('.').pop().toLowerCase()
  
  if (!validExtensions.includes(fileExtension)) {
    ElMessage.error('只能上传Excel文件(.xlsx或.xls)！')
    // 确保文件未被设置
    if (uploadedFile.value === file) {
      uploadedFile.value = null
    }
    return false
  }
  
  // 检查文件大小（限制为10MB）
  const isLt10M = file.size / 1024 / 1024 <= 10
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过10MB！')
    // 确保文件未被设置
    if (uploadedFile.value === file) {
      uploadedFile.value = null
    }
    return false
  }
  
  uploadedFile.value = file
  
  // 提供即时反馈
  ElMessage.success(`文件上传成功：${file.name}，请点击开始测算按钮进行计算`)
  
  return false // 阻止自动上传
}

const clearFile = () => {
  uploadedFile.value = null
  calculationResults.value = []
  
  // 清除上传组件的文件列表
  const uploadInput = document.querySelector('.el-upload__input')
  if (uploadInput) {
    uploadInput.value = ''
  }
}

const handleCompanyRatioChange = (value) => {
  // 限制输入范围
  value = Math.max(0, Math.min(100, value))
  companyRatio.value = value
  // 自动计算个人比例
  personalRatio.value = 100 - value
  
  validateRatioSum()
}

const handlePersonalRatioChange = (value) => {
  // 限制输入范围
  value = Math.max(0, Math.min(100, value))
  personalRatio.value = value
  // 自动计算企业比例
  companyRatio.value = 100 - value
  
  validateRatioSum()
}

const validateRatioSum = () => {
  // 验证比例和是否为100%
  const total = companyRatio.value + personalRatio.value
  if (Math.abs(total - 100) > 0.1) {
    ElMessage.warning('费用承担比例总和必须为100%')
  }
}

// 计算个人所得税（劳务报酬所得）
const calculatePersonalTax = (income) => {
  let taxableIncome, taxRate, quickDeduction
  
  if (income <= 800) {
    // 800元以下免税
    return 0
  } else if (income <= 4000) {
    // 4000元以下，扣除800元费用后按20%税率
    taxableIncome = income - 800
    taxRate = 0.2
    quickDeduction = 0
  } else {
    // 4000元以上，扣除20%费用后按税率表计算
    taxableIncome = income * 0.8
    
    // 劳务报酬所得税率表
    if (taxableIncome <= 20000) {
      taxRate = 0.2
      quickDeduction = 0
    } else if (taxableIncome <= 50000) {
      taxRate = 0.3
      quickDeduction = 2000
    } else {
      taxRate = 0.4
      quickDeduction = 7000
    }
  }
  
  return taxableIncome * taxRate - quickDeduction
}

const calculateTax = async () => {
  if (!uploadedFile.value) {
    ElMessage.warning('请先上传测算表格')
    return
  }
  
  if (Math.abs(companyRatio.value + personalRatio.value - 100) > 0.1) {
    ElMessage.warning('费用承担比例总和必须为100%')
    return
  }
  
  try {
    // 显示加载状态，提升用户体验
    const loadingInstance = ElMessage({
      message: '正在进行测算...',
      duration: 0,
      showClose: true
    })
    
    // 使用较小的延迟，提升响应速度
    await new Promise(resolve => setTimeout(resolve, 800))
    
    // 清空旧结果，避免闪烁
    calculationResults.value = []
    
    // 生成新结果，使用Vue的响应式更新
    const newResults = generateMockData()
    calculationResults.value = newResults
    
    // 关闭加载提示
    loadingInstance.close()
    ElMessage.success('测算完成')
  } catch (error) {
    console.error('测算失败:', error)
    ElMessage.error('测算失败，请重试')
  }
}

const generateMockData = () => {
  // 生成模拟数据
  const mockData = [
    {
      id: 1,
      name: '张三',
      idCard: '1101**********1234',
      originalAmount: 10000,
      serviceFeeRate: 0.1 // 服务费比例10%
    },
    {
      id: 2,
      name: '李四',
      idCard: '3101**********5678',
      originalAmount: 8000,
      serviceFeeRate: 0.1
    },
    {
      id: 3,
      name: '王五',
      idCard: '4401**********9012',
      originalAmount: 15000,
      serviceFeeRate: 0.1
    },
    {
      id: 4,
      name: '赵六',
      idCard: '5101**********3456',
      originalAmount: 3000,
      serviceFeeRate: 0.1
    },
    {
      id: 5,
      name: '孙七',
      idCard: '6101**********7890',
      originalAmount: 50000,
      serviceFeeRate: 0.1
    }
  ]
  
  // 根据设置的比例重新计算服务费分摊和税费
  return mockData.map(item => {
    const serviceFee = item.originalAmount * item.serviceFeeRate
    const companyServiceFee = (serviceFee * companyRatio.value / 100)
    const personalServiceFee = (serviceFee * personalRatio.value / 100)
    const actualIncome = item.originalAmount - personalServiceFee
    // 计算个人所得税（劳务报酬）
    const personalTax = calculatePersonalTax(actualIncome)
    const finalAmount = actualIncome - personalTax
    
    // 计算税率信息用于详情展示
    const taxRateInfo = actualIncome <= 800 ? '0%' : 
                       actualIncome <= 4000 ? '20%' :
                       actualIncome * 0.8 <= 20000 ? '20%' :
                       actualIncome * 0.8 <= 50000 ? '30%' : '40%'
    
    return {
      ...item,
      serviceFee,
      companyServiceFee,
      personalServiceFee,
      actualIncome,
      personalTax,
      finalAmount,
      taxRateInfo,
      calculationDetails: {
        step1: {
          label: '应发金额',
          amount: item.originalAmount
        },
        step2: {
          label: '服务费总额',
          amount: serviceFee,
          formula: `${item.originalAmount} × ${item.serviceFeeRate * 100}%`
        },
        step3: {
          label: '企业承担服务费',
          amount: companyServiceFee,
          formula: `${serviceFee} × ${companyRatio.value}%`
        },
        step4: {
          label: '个人承担服务费',
          amount: personalServiceFee,
          formula: `${serviceFee} × ${personalRatio.value}%`
        },
        step5: {
          label: '计算税额的收入',
          amount: actualIncome,
          formula: `${item.originalAmount} - ${personalServiceFee}`
        },
        step6: {
          label: '应缴纳个税',
          amount: personalTax,
          formula: `按劳务报酬税率${taxRateInfo}计算`
        },
        step7: {
          label: '最终实发金额',
          amount: finalAmount,
          formula: `${actualIncome} - ${personalTax}`
        }
      }
    }
  })
}

const formatAmount = (amount) => {
  return Number(amount).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const viewDetail = (row) => {
  // 查看详情弹窗
  ElMessage({ 
    message: `${row.name}的测算明细:\n` +
             `应发金额: ¥${formatAmount(row.originalAmount)}\n` +
             `服务费总额: ¥${formatAmount(row.serviceFee)} (${row.serviceFeeRate * 100}%)\n` +
             `企业承担: ¥${formatAmount(row.companyServiceFee)} (${companyRatio.value}%)\n` +
             `个人承担: ¥${formatAmount(row.personalServiceFee)} (${personalRatio.value}%)\n` +
             `计算税额收入: ¥${formatAmount(row.actualIncome)}\n` +
             `应缴纳个税: ¥${formatAmount(row.personalTax)} (税率${row.taxRateInfo})\n` +
             `最终实发金额: ¥${formatAmount(row.finalAmount)}`,
    type: 'info',
    duration: 5000,
    showClose: true
  })
}

const handleClose = () => {
  clearFile()
  emit('close')
}

// 在Vue 3 script setup中不需要显式defineExpose，方法会自动暴露给父组件
// 优化dialogVisible的响应性处理
watch(() => dialogVisible.value, (newVal) => {
  if (!newVal) {
    // 当对话框关闭时自动清理数据
    clearFile()
  }
})
</script>

<style scoped>
.calculator-container {
  padding: 10px 0;
}

.section {
  margin-bottom: 30px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 15px;
}

.uploaded-file-info {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.ratio-setting {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.ratio-setting .el-form-item {
  margin-bottom: 0;
}

.ratio-separator {
  font-size: 20px;
  font-weight: bold;
  color: #606266;
}

.ratio-total {
  font-size: 18px;
  font-weight: bold;
  color: #409eff;
}

.ratio-total.invalid {
  color: #f56c6c;
}

.error-text {
  font-size: 12px;
  color: #f56c6c;
  margin-left: 5px;
}

.ratio-tip {
  margin-top: 15px;
  padding: 10px;
  background-color: #ecf5ff;
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 5px;
  color: #606266;
}

.calculate-action {
  text-align: center;
  margin: 30px 0;
}

.final-amount {
  font-weight: 600;
  color: #409eff;
}
</style>
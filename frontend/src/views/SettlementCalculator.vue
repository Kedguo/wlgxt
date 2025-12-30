<template>
  <div class="settlement-calculator">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>结算测算工具</span>
          <el-button type="primary" @click="goBack">
            <el-icon><arrow-left /></el-icon>
            返回导入
          </el-button>
        </div>
      </template>

      <!-- 参数配置区域 -->
      <el-card shadow="never" class="config-card">
        <template #header>
          <div class="section-header">
            <span>参数配置</span>
          </div>
        </template>
        
        <el-form :model="calculatorForm" label-width="120px" class="config-form">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12">
              <el-form-item label="费率" prop="rate">
                <el-input-number 
                  v-model="calculatorForm.rate" 
                  :min="0" 
                  :max="100" 
                  :step="0.1" 
                  placeholder="请输入费率"
                />
                <span class="suffix">%</span>
              </el-form-item>
            </el-col>
            
            <el-col :xs="24" :sm="12">
              <el-form-item label="服务费承担比例" prop="companyShare">
                <el-input-number 
                  v-model="calculatorForm.companyShare" 
                  :min="0" 
                  :max="100" 
                  :step="1" 
                  placeholder="企业承担比例"
                  @change="updateCustomerShare"
                />
                <span class="suffix">%</span>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="客户承担比例">
            <el-input-number 
              v-model="calculatorForm.customerShare" 
              :min="0" 
              :max="100" 
              :step="1" 
              placeholder="客户承担比例"
              disabled
            />
            <span class="suffix">%</span>
          </el-form-item>
          
          <el-form-item label="个税计算方式" prop="taxCalculationMethod">
            <el-radio-group v-model="calculatorForm.taxCalculationMethod">
              <el-radio label="auto">自动计算（按国家税率表）</el-radio>
              <el-radio label="manual">手动输入</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 数据输入区域 -->
      <el-card shadow="never" class="data-card">
        <template #header>
          <div class="section-header">
            <span>数据输入</span>
          </div>
        </template>
        
        <div class="input-method">
          <el-tabs v-model="activeInputTab">
            <el-tab-pane label="上传Excel" name="upload">
              <div class="upload-area">
                <el-upload
                  class="upload-demo"
                  drag
                  :auto-upload="false"
                  :show-file-list="false"
                  :on-change="handleFileUpload"
                  accept=".xls,.xlsx"
                >
                  <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                  <div class="el-upload__text">点击或拖拽文件到此区域上传</div>
                  <template #tip>
                    <div class="el-upload__tip">
                      支持 .xls, .xlsx 格式，单个文件不超过2MB
                    </div>
                  </template>
                </el-upload>
                
                <div v-if="selectedFileName" class="file-info">
                  <el-icon><document /></el-icon>
                  <span>{{ selectedFileName }}</span>
                  <el-button type="text" size="small" @click="clearFile">
                    <el-icon><delete /></el-icon>
                  </el-button>
                </div>
                
                <el-button type="primary" @click="handleCalculateFromExcel" :disabled="!selectedFileName">
                  开始测算
                </el-button>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="手动输入" name="manual">
              <div class="manual-input-area">
                <el-button type="primary" @click="addManualItem">
                  <el-icon><plus /></el-icon>
                  添加数据项
                </el-button>
                
                <el-table :data="manualItems" style="width: 100%; margin-top: 20px">
                  <el-table-column prop="name" label="姓名" width="150">
                    <template #default="scope">
                      <el-input v-model="scope.row.name" placeholder="请输入姓名" />
                    </template>
                  </el-table-column>
                  <el-table-column prop="amount" label="金额" width="150">
                    <template #default="scope">
                      <el-input-number 
                        v-model="scope.row.amount" 
                        :min="0" 
                        :step="0.01" 
                        placeholder="请输入金额"
                      />
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="100">
                    <template #default="scope">
                      <el-button type="danger" size="small" @click="removeManualItem(scope.$index)">
                        <el-icon><delete /></el-icon> 删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
                
                <el-button type="primary" @click="handleCalculateFromManual" :disabled="manualItems.length === 0">
                  开始测算
                </el-button>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-card>

      <!-- 测算结果展示区域 -->
      <el-card v-if="calculationResults.length > 0" shadow="never" class="result-card">
        <template #header>
          <div class="section-header">
            <span>测算结果</span>
            <el-button type="success" @click="exportResults">
              <el-icon><download /></el-icon>
              导出结果
            </el-button>
          </div>
        </template>
        
        <el-table :data="calculationResults" style="width: 100%">
          <el-table-column prop="name" label="姓名" />
          <el-table-column prop="amount" label="金额" formatter="formatCurrency" />
          <el-table-column prop="rate" label="费率" formatter="formatRate" />
          <el-table-column prop="serviceFee" label="服务费" formatter="formatCurrency" />
          <el-table-column prop="companyFee" label="企业承担服务费" formatter="formatCurrency" />
          <el-table-column prop="customerFee" label="客户承担服务费" formatter="formatCurrency" />
          <el-table-column prop="tax" label="个税" formatter="formatCurrency" />
          <el-table-column prop="actualAmount" label="实发金额" formatter="formatCurrency" />
        </el-table>
        
        <!-- 底部操作按钮 -->
        <div class="result-actions">
          <el-button type="primary" @click="useThisPlan">
            使用此方案导入真实数据
          </el-button>
          <el-button @click="savePlan">
            保存测算方案
          </el-button>
        </div>
      </el-card>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import * as XLSX from 'xlsx'

export default {
  name: 'SettlementCalculator',
  components: {},
  setup() {
    // 计算器表单
    const calculatorForm = reactive({
      rate: 8,
      companyShare: 50,
      customerShare: 50,
      taxCalculationMethod: 'auto'
    })

    // 输入方式标签
    const activeInputTab = ref('upload')
    
    // 文件上传相关
    const selectedFileName = ref('')
    let currentImportFile = null
    
    // 手动输入数据
    const manualItems = ref([
      { name: '', amount: 0 }
    ])
    
    // 测算结果
    const calculationResults = ref([])

    // 更新客户承担比例
    const updateCustomerShare = () => {
      calculatorForm.customerShare = 100 - calculatorForm.companyShare
    }

    // 返回导入页面
    const goBack = () => {
      window.location.href = '/settlement'
    }

    // 处理文件上传
    // 修复文件上传处理
    const handleFileUpload = (file) => {
      const isExcel = file.type === 'application/vnd.ms-excel' || file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' || 
                     file.name.endsWith('.xls') || file.name.endsWith('.xlsx')
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isExcel) {
        ElMessage.error('只能上传Excel文件!')
        return
      }
      if (!isLt2M) {
        ElMessage.error('文件大小不能超过2MB!')
        return
      }

      currentImportFile = file.raw
      selectedFileName.value = file.name
    }

    // 清除文件
    const clearFile = () => {
      selectedFileName.value = ''
      currentImportFile = null
    }

    // 添加手动输入项
    const addManualItem = () => {
      manualItems.value.push({ name: '', amount: 0 })
    }

    // 移除手动输入项
    const removeManualItem = (index) => {
      manualItems.value.splice(index, 1)
    }

    // 计算个税（模拟按国家税率表）
    const calculateIndividualTax = (amount) => {
      // 这里使用劳务报酬所得税率表进行模拟计算
      // 实际项目中应根据最新的税法规定进行调整
      if (amount <= 800) {
        return 0
      } else if (amount <= 4000) {
        return (amount - 800) * 0.2
      } else if (amount <= 20000) {
        return amount * 0.8 * 0.2
      } else if (amount <= 50000) {
        return amount * 0.8 * 0.3 - 2000
      } else {
        return amount * 0.8 * 0.4 - 7000
      }
    }

    // 从Excel计算
    const handleCalculateFromExcel = async () => {
      if (!currentImportFile) {
        ElMessage.warning('请先选择文件')
        return
      }

      try {
        const data = await readExcelFile(currentImportFile)
        performCalculation(data)
      } catch (error) {
        ElMessage.error('文件读取失败: ' + (error.message || '未知错误'))
      }
    }

    // 从手动输入计算
    const handleCalculateFromManual = () => {
      const validItems = manualItems.value.filter(item => item.name && item.amount > 0)
      if (validItems.length === 0) {
        ElMessage.warning('请填写有效的数据项')
        return
      }
      
      performCalculation(validItems)
    }

    // 读取Excel文件
    const readExcelFile = (file) => {
      return new Promise((resolve, reject) => {
        const reader = new FileReader()
        reader.onload = (e) => {
          try {
            const data = new Uint8Array(e.target.result)
            const workbook = XLSX.read(data, { type: 'array' })
            const firstSheetName = workbook.SheetNames[0]
            const worksheet = workbook.Sheets[firstSheetName]
            const jsonData = XLSX.utils.sheet_to_json(worksheet)
            
            // 转换数据格式
            const formattedData = jsonData.map(row => ({
              name: row['姓名'] || '',
              amount: parseFloat(row['金额']) || 0
            }))
            
            resolve(formattedData)
          } catch (error) {
            reject(error)
          }
        }
        reader.onerror = () => {
          reject(new Error('文件读取错误'))
        }
        reader.readAsArrayBuffer(file)
      })
    }

    // 执行计算
    const performCalculation = (data) => {
      const results = data.map(item => {
        const serviceFee = (item.amount * calculatorForm.rate) / 100
        const companyFee = (serviceFee * calculatorForm.companyShare) / 100
        const customerFee = serviceFee - companyFee
        const tax = calculatorForm.taxCalculationMethod === 'auto' ? calculateIndividualTax(item.amount) : 0
        const actualAmount = item.amount - tax - customerFee
        
        return {
          name: item.name,
          amount: item.amount,
          rate: calculatorForm.rate,
          serviceFee: serviceFee,
          companyFee: companyFee,
          customerFee: customerFee,
          tax: tax,
          actualAmount: actualAmount
        }
      })
      
      calculationResults.value = results
      ElMessage.success('测算完成！')
    }

    // 导出结果
    const exportResults = () => {
      if (calculationResults.value.length === 0) {
        ElMessage.warning('没有可导出的结果')
        return
      }
      
      // 准备导出数据
      const exportData = calculationResults.value.map(item => ({
        '姓名': item.name,
        '金额': item.amount.toFixed(2),
        '费率': item.rate + '%',
        '服务费': item.serviceFee.toFixed(2),
        '企业承担服务费': item.companyFee.toFixed(2),
        '客户承担服务费': item.customerFee.toFixed(2),
        '个税': item.tax.toFixed(2),
        '实发金额': item.actualAmount.toFixed(2)
      }))
      
      // 创建工作簿和工作表
      const ws = XLSX.utils.json_to_sheet(exportData)
      const wb = XLSX.utils.book_new()
      XLSX.utils.book_append_sheet(wb, ws, '测算结果')
      
      // 导出文件
      XLSX.writeFile(wb, '结算测算结果.xlsx')
      ElMessage.success('导出成功！')
    }

    // 使用此方案导入真实数据
    const useThisPlan = () => {
      ElMessage.success('方案已保存，正在跳转到导入页面...')
      // 保存当前配置到localStorage，供导入页面使用
      localStorage.setItem('calculatorPlan', JSON.stringify({
        rate: calculatorForm.rate,
        companyShare: calculatorForm.companyShare,
        customerShare: calculatorForm.customerShare,
        taxCalculationMethod: calculatorForm.taxCalculationMethod
      }))
      // 跳转到导入页面
      setTimeout(() => {
        window.location.href = '/settlement'
      }, 1500)
    }

    // 保存测算方案
    const savePlan = () => {
      const planName = prompt('请输入方案名称：')
      if (!planName) return
      
      // 获取已保存的方案列表
      let savedPlans = JSON.parse(localStorage.getItem('savedCalculatorPlans') || '[]')
      
      // 添加新方案
      savedPlans.push({
        id: Date.now(),
        name: planName,
        rate: calculatorForm.rate,
        companyShare: calculatorForm.companyShare,
        customerShare: calculatorForm.customerShare,
        taxCalculationMethod: calculatorForm.taxCalculationMethod,
        createTime: new Date().toLocaleString()
      })
      
      // 保存到localStorage
      localStorage.setItem('savedCalculatorPlans', JSON.stringify(savedPlans))
      ElMessage.success('方案保存成功！')
    }

    // 格式化货币
    const formatCurrency = (row, column, cellValue) => {
      return cellValue ? cellValue.toFixed(2) + ' 元' : '0.00 元'
    }

    // 格式化费率
    const formatRate = (row, column, cellValue) => {
      return cellValue + ' %'
    }

    return {
      calculatorForm,
      activeInputTab,
      selectedFileName,
      manualItems,
      calculationResults,
      updateCustomerShare,
      goBack,
      handleFileUpload,
      clearFile,
      addManualItem,
      removeManualItem,
      handleCalculateFromExcel,
      handleCalculateFromManual,
      exportResults,
      useThisPlan,
      savePlan,
      formatCurrency,
      formatRate
    }
  }
}
</script>

<style scoped>
.settlement-calculator {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}

.config-card,
.data-card,
.result-card {
  margin-top: 20px;
}

.config-form .suffix {
  margin-left: 10px;
}

.upload-area {
  text-align: center;
  padding: 40px 0;
}

.file-info {
  display: flex;
  align-items: center;
  background-color: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  border: 1px solid #ebeef5;
  margin-top: 20px;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
}

.file-info span {
  flex: 1;
  margin: 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.manual-input-area {
  padding: 20px 0;
}

.result-actions {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  gap: 20px;
}
</style>
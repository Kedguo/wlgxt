<template>
  <div class="invoice-issue">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>发票开具</span>
        </div>
      </template>
      
      <!-- 发票申请表单 -->
      <el-form :model="form" ref="formRef" label-width="120px" :rules="rules">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发票类型" prop="invoiceType">
              <el-radio-group v-model="form.invoiceType">
                <el-radio label="1">专票</el-radio>
                <el-radio label="2">普票</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开票类目" prop="invoiceCategory">
              <el-select v-model="form.invoiceCategory" placeholder="请选择开票类目">
                <el-option
                  v-for="category in invoiceCategoryOptions"
                  :key="category.value"
                  :label="category.label"
                  :value="category.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发票金额" prop="invoiceAmount">
              <el-input v-model.number="form.invoiceAmount" placeholder="请输入发票金额" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="税率" prop="taxRate">
              <el-select v-model="form.taxRate" placeholder="请选择税率">
                <el-option label="3%" value="0.03" />
                <el-option label="6%" value="0.06" />
                <el-option label="9%" value="0.09" />
                <el-option label="13%" value="0.13" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="税额" prop="taxAmount">
              <el-input v-model.number="form.taxAmount" placeholder="自动计算" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开票日期" prop="invoiceDate">
              <el-date-picker
                v-model="form.invoiceDate"
                type="date"
                placeholder="选择开票日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="关联结算单" prop="settlementId">
              <el-select v-model="form.settlementId" placeholder="请选择关联结算单">
                <el-option
                  v-for="settlement in settlementOptions"
                  :key="settlement.id"
                  :label="settlement.settlementNo"
                  :value="settlement.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发票状态">
              <el-tag type="info">待开具</el-tag>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            placeholder="请输入备注"
            type="textarea"
            rows="3"
          />
        </el-form-item>
        
        <div class="form-buttons">
          <el-button type="primary" @click="handleSubmit" :loading="submitting">提交申请</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </el-form>

      <!-- 可开票结算单列表 -->
      <div class="available-settlements">
        <h3>可开票结算单</h3>
        <el-table
          :data="availableSettlementList"
          stripe
          style="width: 100%"
          @row-click="selectSettlement"
        >
          <el-table-column prop="settlementNo" label="结算单号" min-width="180" />
          <el-table-column prop="settlementAmount" label="结算金额" width="120">
            <template #default="scope">
              {{ scope.row.settlementAmount.toFixed(2) }} 元
            </template>
          </el-table-column>
          <el-table-column prop="settlementDate" label="结算日期" width="150" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag type="success">已完成</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="action" label="操作" width="100">
            <template #default>
              <el-button type="text" size="small">选择</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 提交成功提示 -->
    <el-dialog
      v-model="successDialogVisible"
      title="提交成功"
      width="30%"
      center
    >
      <div class="success-content">
        <div class="success-icon">
          <el-icon class="success"><check /></el-icon>
        </div>
        <div class="success-message">发票申请已提交，请等待审核</div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="successDialogVisible = false">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch } from 'vue'
import { Check } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'InvoiceIssue',
  components: {
    Check
  },
  setup() {
    // 表单数据
    const form = reactive({
      id: null,
      invoiceNo: '',
      invoiceType: '2',
      invoiceCategory: '',
      invoiceAmount: null,
      taxRate: '0.03',
      taxAmount: 0,
      invoiceDate: null,
      status: '0',
      settlementId: '',
      remark: ''
    })

    // 表单引用
    const formRef = ref(null)
    
    // 加载状态
    const submitting = ref(false)
    
    // 成功对话框可见状态
    const successDialogVisible = ref(false)

    // 表单验证规则
    const rules = {
      invoiceType: [{ required: true, message: '请选择发票类型', trigger: 'change' }],
      invoiceCategory: [{ required: true, message: '请选择开票类目', trigger: 'change' }],
      invoiceAmount: [{ required: true, message: '请输入发票金额', trigger: 'blur' }],
      taxRate: [{ required: true, message: '请选择税率', trigger: 'change' }],
      invoiceDate: [{ required: true, message: '请选择开票日期', trigger: 'change' }],
      settlementId: [{ required: true, message: '请选择关联结算单', trigger: 'change' }]
    }

    // 开票类目选项
    const invoiceCategoryOptions = ref([
      { value: '技术服务费', label: '技术服务费' },
      { value: '咨询服务费', label: '咨询服务费' },
      { value: '劳务服务费', label: '劳务服务费' },
      { value: '信息服务费', label: '信息服务费' }
    ])

    // 结算单选项
    const settlementOptions = ref([
      { id: 1, settlementNo: 'JS202401150001' },
      { id: 2, settlementNo: 'JS202401160001' }
    ])

    // 可开票结算单列表（模拟数据）
    const availableSettlementList = ref([
      {
        id: 1,
        settlementNo: 'JS202401150001',
        settlementAmount: 50100,
        settlementDate: '2024-01-15',
        status: 1
      },
      {
        id: 2,
        settlementNo: 'JS202401160001',
        settlementAmount: 100,
        settlementDate: '2024-01-16',
        status: 1
      }
    ])

    // 监听发票金额和税率变化，自动计算税额
    watch([() => form.invoiceAmount, () => form.taxRate], ([newAmount, newRate]) => {
      if (newAmount && newRate) {
        form.taxAmount = newAmount * parseFloat(newRate)
      }
    })

    // 选择结算单
    const selectSettlement = (row) => {
      form.settlementId = row.id
      form.invoiceAmount = row.settlementAmount
      // 自动计算税额
      form.taxAmount = row.settlementAmount * parseFloat(form.taxRate)
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      try {
        await formRef.value.validate()
        submitting.value = true
        
        // 模拟成功响应，避免API调用
        setTimeout(() => {
          submitting.value = false
          successDialogVisible.value = true
          // 重置表单
          handleReset()
        }, 500)
      } catch (error) {
        if (error.name !== 'ValidationError') {
          ElMessage.error('提交异常')
        }
        submitting.value = false
      }
    }

    // 重置表单
    const handleReset = () => {
      if (formRef.value) {
        formRef.value.resetFields()
      }
      form.invoiceAmount = null
      form.taxAmount = 0
      form.invoiceDate = null
    }

    // 组件挂载时的初始化
    onMounted(() => {
      // 设置默认开票日期为今天
      form.invoiceDate = new Date()
    })

    return {
      form,
      formRef,
      submitting,
      successDialogVisible,
      rules,
      invoiceCategoryOptions,
      settlementOptions,
      availableSettlementList,
      selectSettlement,
      handleSubmit,
      handleReset
    }
  }
}
</script>

<style scoped>
.invoice-issue {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-buttons {
  margin-top: 30px;
  text-align: center;
}

.form-buttons .el-button {
  margin: 0 10px;
}

.available-settlements {
  margin-top: 40px;
}

.available-settlements h3 {
  margin-bottom: 16px;
  color: #303133;
}

.success-content {
  text-align: center;
  padding: 20px 0;
}

.success-icon {
  margin-bottom: 16px;
}

.success-icon .el-icon {
  font-size: 48px;
}

.success-icon .success {
  color: #67c23a;
}

.success-message {
  font-size: 16px;
  color: #606266;
}
</style>
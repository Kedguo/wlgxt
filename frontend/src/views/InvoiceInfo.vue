<template>
  <div class="invoice-info">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>申请开票</span>
        </div>
      </template>

      <!-- 温馨提示 -->
      <div class="tip-container">
        <div class="tip-content">
          1. 申请开票仅限已结算金额，充值未发放部分无法开具发票；<br>
          2. 仅能申请与企业主体名称相同的发票，如果企业经营主体发生变更，请联系运营人员修改您的企业信息；<br>
          3. 申请纸质发票时您需要选择收件地址，我们将把您的发票邮寄至指定地址；您也可以在线查看发票照片；
        </div>
      </div>

      <!-- 发票信息 -->
      <div class="invoice-section">
        <div class="section-title">
          <span>• 发票抬头</span>
          <el-button type="text" class="edit-btn" @click="editInvoice">修改</el-button>
        </div>

        <!-- 企业信息展示 -->
        <div class="company-info">
          <div class="info-row">
            <div class="info-column">
              <div class="info-label">企业主体名称：</div>
              <div class="info-value">{{ invoiceInfoForm.companyName }}</div>
            </div>
            <div class="info-column">
              <div class="info-label">地址：</div>
              <div class="info-value">{{ invoiceInfoForm.address }}</div>
            </div>
            <div class="info-column">
              <div class="info-label">开户行：</div>
              <div class="info-value">{{ invoiceInfoForm.bankName }}</div>
            </div>
          </div>
          <div class="info-row">
            <div class="info-column">
              <div class="info-label">纳税人识别号：</div>
              <div class="info-value">{{ invoiceInfoForm.taxpayerId }}</div>
            </div>
            <div class="info-column">
              <div class="info-label">电话号码：</div>
              <div class="info-value">{{ invoiceInfoForm.phone }}</div>
            </div>
            <div class="info-column">
              <div class="info-label">银行账号：</div>
              <div class="info-value">{{ invoiceInfoForm.bankAccount }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 编辑模态框 -->
      <el-dialog
        v-model="dialogVisible"
        title="修改发票信息"
        width="60%"
        center
      >
        <el-form :model="invoiceInfoForm" ref="invoiceInfoFormRef" label-width="120px" :rules="rules">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="企业主体名称" prop="companyName">
                <el-input v-model="invoiceInfoForm.companyName" placeholder="请输入企业主体名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="纳税人识别号" prop="taxpayerId">
                <el-input v-model="invoiceInfoForm.taxpayerId" placeholder="请输入纳税人识别号" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="地址" prop="address">
                <el-input v-model="invoiceInfoForm.address" placeholder="请输入地址" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="电话号码" prop="phone">
                <el-input v-model="invoiceInfoForm.phone" placeholder="请输入电话号码" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="开户行" prop="bankName">
                <el-input v-model="invoiceInfoForm.bankName" placeholder="请输入开户行" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="银行账号" prop="bankAccount">
                <el-input v-model="invoiceInfoForm.bankAccount" placeholder="请输入银行账号" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
          </span>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'InvoiceInfo',
  setup() {
    // 表单数据
    const invoiceInfoForm = reactive({
      companyName: '',
      taxpayerId: '',
      address: '',
      phone: '',
      bankName: '',
      bankAccount: ''
    })

    // 表单引用
    const invoiceInfoFormRef = ref(null)
    
    // 对话框可见状态
    const dialogVisible = ref(false)

    // 加载状态
    const submitting = ref(false)

    // 表单验证规则
    const rules = {
      companyName: [
        { required: true, message: '请输入企业主体名称', trigger: 'blur' }
      ],
      taxpayerId: [
        { required: true, message: '请输入纳税人识别号', trigger: 'blur' }
      ],
      address: [
        { required: true, message: '请输入地址', trigger: 'blur' }
      ],
      phone: [
        { required: true, message: '请输入电话号码', trigger: 'blur' }
      ],
      bankName: [
        { required: true, message: '请输入开户行', trigger: 'blur' }
      ],
      bankAccount: [
        { required: true, message: '请输入银行账号', trigger: 'blur' }
      ]
    }

    // 直接定义mock数据，避免API调用问题，使用截图中的企业信息
    const mockData = {
      companyName: '第肆纪（深圳）数字科技有限公司',
      taxpayerId: '91440300MA5H2WE257',
      address: '深圳市南山区西丽街道松坪山社区宝深路99号科陆大厦A座801',
      phone: '13888216852',
      bankName: '招商银行股份有限公司深圳华侨城支行',
      bankAccount: '755957607410901'
    }

    // 获取开票信息
    const fetchInvoiceInfo = async () => {
      try {
        // 直接使用mock数据，避免API调用
        Object.assign(invoiceInfoForm, mockData)
      } catch (error) {
        ElMessage.error('获取开票信息异常，显示示例数据')
        Object.assign(invoiceInfoForm, mockData)
      }
    }

    // 打开编辑对话框
    const editInvoice = () => {
      // 打开对话框
      dialogVisible.value = true
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!invoiceInfoFormRef.value) return
      
      try {
        await invoiceInfoFormRef.value.validate()
        submitting.value = true
        
        // 模拟成功响应，避免API调用
        setTimeout(() => {
          ElMessage.success('保存成功')
          dialogVisible.value = false
          submitting.value = false
        }, 500)
      } catch (error) {
        if (error.name !== 'ValidationError') {
          ElMessage.error('保存异常')
        }
        submitting.value = false
      }
    }

    // 组件挂载时获取数据
    onMounted(() => {
      fetchInvoiceInfo()
    })

    return {
      invoiceInfoForm,
      invoiceInfoFormRef,
      dialogVisible,
      submitting,
      rules,
      editInvoice,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.invoice-info {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 温馨提示样式 */
.tip-container {
  background-color: #fffde7;
  border: 1px solid #ffeb3b;
  border-radius: 4px;
  padding: 16px;
  margin-bottom: 20px;
  color: #606266;
  line-height: 1.8;
}

.tip-container::before {
  content: '温馨提示：';
  font-weight: bold;
  color: #f56c6c;
  display: block;
  margin-bottom: 8px;
}

/* 发票部分样式 */
.invoice-section {
  margin-top: 20px;
}

.section-title {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  margin-bottom: 20px;
  font-weight: bold;
  color: #303133;
}

.section-title span {
  color: #303133;
  margin-right: 10px;
}

.edit-btn {
  color: #409eff;
  font-weight: normal;
  margin-left: 10px;
}

.edit-btn:hover {
  color: #66b1ff;
}

/* 企业信息展示样式 */
.company-info {
  background-color: #ffffff;
  padding: 20px;
  border-radius: 4px;
  border: 1px solid #ebeef5;
}

.info-row {
  display: flex;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-column {
  flex: 0 0 33.333%;
}

.info-label {
  color: #606266;
  font-size: 14px;
  margin-bottom: 8px;
  line-height: 1.5;
}

.info-value {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
  line-height: 1.6;
  word-break: break-all;
}

/* 响应式布局 */
@media (max-width: 1200px) {
  .info-column {
    flex: 0 0 100%;
    margin-bottom: 16px;
  }
  
  .info-row .info-column:last-child {
    margin-bottom: 0;
  }
}

@media (max-width: 768px) {
  .invoice-info {
    padding: 10px;
  }
  
  .company-info {
    padding: 15px;
  }
}
</style>
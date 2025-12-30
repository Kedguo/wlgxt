<template>
  <div class="company-register">
    <el-card class="register-card">
      <template #header>
        <div class="card-header">
          <h2>企业入驻申请</h2>
          <p>请填写以下信息完成企业入驻申请</p>
        </div>
      </template>
      
      <el-form
        :model="form"
        label-width="120px"
        :rules="rules"
        ref="formRef"
        class="register-form"
      >
        <!-- 基本信息 -->
        <div class="form-section">
          <h3>一、基本信息</h3>
        </div>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="企业名称" prop="companyName">
              <el-input v-model="form.companyName" placeholder="请输入企业名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="统一社会信用代码" prop="unifiedSocialCreditCode">
              <el-input v-model="form.unifiedSocialCreditCode" placeholder="请输入统一社会信用代码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="法定代表人" prop="legalPerson">
              <el-input v-model="form.legalPerson" placeholder="请输入法定代表人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="法人身份证号" prop="legalPersonIdCard">
              <el-input v-model="form.legalPersonIdCard" placeholder="请输入法定代表人身份证号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="form.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="企业地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入企业地址" type="textarea" rows="2" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开户银行" prop="bankName">
              <el-input v-model="form.bankName" placeholder="请输入开户银行" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="银行账号" prop="bankAccount">
              <el-input v-model="form.bankAccount" placeholder="请输入银行账号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="开户支行" prop="bankBranch">
          <el-input v-model="form.bankBranch" placeholder="请输入开户支行" />
        </el-form-item>
        
        <!-- 营业执照和开户许可证 -->
        <div class="form-section">
          <h3>二、资质文件</h3>
        </div>
        <el-form-item label="营业执照">
          <el-upload
            class="upload-demo"
            action="#"
            :on-change="handleBusinessLicenseChange"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :file-list="businessLicenseFiles"
            list-type="picture"
            :auto-upload="false"
            accept=".jpg,.jpeg,.png,.pdf"
          >
            <el-button type="primary">
              <el-icon><upload /></el-icon>
              上传营业执照
            </el-button>
          </el-upload>
          <el-button 
            type="success" 
            size="small" 
            style="margin-left: 10px;" 
            @click="handleOCRRecognition"
            :disabled="businessLicenseFiles.length === 0"
          >
            <el-icon><MagicStick /></el-icon>
            自动识别
          </el-button>
        </el-form-item>
        
        <el-form-item label="开户许可证">
          <el-upload
            class="upload-demo"
            action="#"
            :on-change="handleOpeningLicenseChange"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :file-list="openingLicenseFiles"
            list-type="picture"
            :auto-upload="false"
            accept=".jpg,.jpeg,.png,.pdf"
          >
            <el-button type="primary">
              <el-icon><upload /></el-icon>
              上传开户许可证
            </el-button>
          </el-upload>
          <el-button 
            type="success" 
            size="small" 
            style="margin-left: 10px;" 
            @click="handleOpeningLicenseOCR"
            :disabled="openingLicenseFiles.length === 0"
          >
            <el-icon><MagicStick /></el-icon>
            自动识别
          </el-button>
        </el-form-item>
        
        <!-- 公司信息 -->
        <div class="form-section">
          <h3>三、公司信息</h3>
        </div>
        <el-form-item label="公司介绍" prop="companyIntroduction">
          <el-input 
            v-model="form.companyIntroduction" 
            placeholder="请输入公司介绍，支持文字和PDF识别"
            type="textarea" 
            rows="4"
          />
          <el-upload
            class="upload-demo"
            action="#"
            :on-change="handleIntroductionPDFChange"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :file-list="introductionPdfFiles"
            :auto-upload="false"
            accept=".pdf"
            style="margin-top: 10px;"
          >
            <el-button type="primary">
              <el-icon><upload /></el-icon>
              上传PDF文件
            </el-button>
          </el-upload>
          <el-button 
            type="success" 
            size="small" 
            style="margin-left: 10px;" 
            @click="handleIntroductionPDFRecognition"
            :disabled="introductionPdfFiles.length === 0"
          >
            <el-icon><MagicStick /></el-icon>
            自动识别
          </el-button>
        </el-form-item>
        
        <el-form-item label="灵活用工场景" prop="flexibleEmploymentScenario">
          <el-input 
            v-model="form.flexibleEmploymentScenario" 
            placeholder="请输入灵活用工场景，例如：我司从事XX行业，我司需要将XX业务进行外包，现在需要一批从业者为我司提供服务。我司单人结算规则为什么时间节点，以什么金额或者范围或者比例进行结算。"
            type="textarea" 
            rows="4"
          />
          <el-alert
            title="填写提示"
            type="info"
            :closable="false"
            style="margin-top: 10px;"
          >
            我司从事XX行业，我司需要将XX业务进行外包，现在需要一批从业者为我司提供服务。我司单人结算规则为什么时间节点，以什么金额或者范围或者比例进行结算。
          </el-alert>
        </el-form-item>
        
        <el-form-item label="门头照片">
          <el-upload
            class="upload-demo"
            action="#"
            :on-change="handleStoreFrontPhotoChange"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :file-list="storeFrontPhotoFiles"
            list-type="picture-card"
            :auto-upload="false"
            accept=".jpg,.jpeg,.png"
            :limit="3"
          >
            <el-button type="primary">
              <el-icon><upload /></el-icon>
              上传门头照片（1-3张）
            </el-button>
          </el-upload>
        </el-form-item>
        
        <el-form-item label="办公场景照片">
          <el-upload
            class="upload-demo"
            action="#"
            :on-change="handleOfficePhotoChange"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :file-list="officePhotoFiles"
            list-type="picture-card"
            :auto-upload="false"
            accept=".jpg,.jpeg,.png"
            :limit="3"
          >
            <el-button type="primary">
              <el-icon><upload /></el-icon>
              上传办公场景照片（1-3张）
            </el-button>
          </el-upload>
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="社保人数" prop="socialSecurityNumber">
              <el-input v-model.number="form.socialSecurityNumber" placeholder="请输入社保人数" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="半年内上下游发票">
          <el-upload
            class="upload-demo"
            action="#"
            :on-change="handleInvoicePhotoChange"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :file-list="invoicePhotoFiles"
            list-type="picture-card"
            :auto-upload="false"
            accept=".jpg,.jpeg,.png"
          >
            <el-button type="primary">
              <el-icon><upload /></el-icon>
              上传发票图片
            </el-button>
          </el-upload>
        </el-form-item>
        
        <el-form-item label="半年内上下游合同">
          <el-upload
            class="upload-demo"
            action="#"
            :on-change="handleContractPDFChange"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :file-list="contractPdfFiles"
            :auto-upload="false"
            accept=".pdf"
          >
            <el-button type="primary">
              <el-icon><upload /></el-icon>
              上传合同PDF文件
            </el-button>
          </el-upload>
        </el-form-item>
        
        <!-- 系统操作人信息 -->
        <div class="form-section">
          <h3>四、系统操作人信息</h3>
        </div>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="系统操作人电话" prop="operatorPhone">
              <el-input v-model="form.operatorPhone" placeholder="请输入系统操作人电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="系统操作人手机" prop="operatorMobile">
              <el-input v-model="form.operatorMobile" placeholder="请输入系统操作人手机" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="系统操作人邮箱" prop="operatorEmail">
          <el-input v-model="form.operatorEmail" placeholder="请输入系统操作人邮箱" />
        </el-form-item>
        
        <!-- 票目需求 -->
        <div class="form-section">
          <h3>五、票目需求</h3>
        </div>
        <el-form-item label="票目需求" prop="invoiceItemDemand">
          <el-input 
            v-model="form.invoiceItemDemand" 
            placeholder="请输入票目需求"
            type="textarea" 
            rows="3"
          />
        </el-form-item>
        
        <el-form-item label="发票类型" prop="invoiceType">
          <el-checkbox-group v-model="form.invoiceType">
            <el-checkbox label="1">专票</el-checkbox>
            <el-checkbox label="2">普票</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <!-- 人员要求 -->
        <div class="form-section">
          <h3>六、人员要求</h3>
        </div>
        <el-form-item label="是否需要资质" prop="needQualification">
          <el-radio-group v-model="form.needQualification">
            <el-radio label="0">不需要</el-radio>
            <el-radio label="1">需要</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item 
          label="人员资质要求" 
          prop="qualificationRequirements"
          v-if="form.needQualification === '1'"
        >
          <el-input 
            v-model="form.qualificationRequirements" 
            placeholder="请输入人员资质要求"
            type="textarea" 
            rows="3"
          />
        </el-form-item>
        
        <!-- 业务预计体量 -->
        <div class="form-section">
          <h3>七、业务预计体量</h3>
        </div>
        <el-form-item label="月度总体量" prop="monthlyTotalVolume">
          <el-input v-model="form.monthlyTotalVolume" placeholder="请输入月度总体量" />
        </el-form-item>
        
        <el-form-item label="每人每月收入区间" prop="perPersonMonthlyIncome">
          <el-input v-model="form.perPersonMonthlyIncome" placeholder="请输入每人每月收入区间，例如：5000-8000元" />
        </el-form-item>
        
        <!-- 承诺书 -->
        <div class="form-section">
          <h3>八、承诺书</h3>
        </div>
        <el-form-item prop="promise">
          <el-checkbox v-model="form.promise">
            本公司郑重承诺，上述填写内容均真实有效，并愿意承担由此产生的一切法律责任。
          </el-checkbox>
        </el-form-item>
        
        <el-form-item label="申请日期" prop="applicationDate">
          <el-input v-model="form.applicationDate" readonly placeholder="自动生成" />
        </el-form-item>
        
        <div class="form-actions">
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            <el-icon><Check /></el-icon>
            提交申请
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshRight /></el-icon>
            重置
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, UploadFilled, MagicStick } from '@element-plus/icons-vue'
import axios from 'axios'
import { useRoute } from 'vue-router'

const formRef = ref()

// 获取路由
const route = useRoute()

// 初始化表单数据
const form = reactive({
  id: null,
  companyName: '',
  unifiedSocialCreditCode: '',
  legalPerson: '',
  legalPersonIdCard: '',
  contactPerson: '',
  contactPhone: '',
  address: '',
  bankName: '',
  bankAccount: '',
  bankBranch: '',
  // 新增字段
  companyIntroduction: '',
  flexibleEmploymentScenario: '',
  socialSecurityNumber: null,
  operatorPhone: '',
  operatorMobile: '',
  operatorEmail: '',
  invoiceItemDemand: '',
  invoiceType: [],
  needQualification: '0',
  qualificationRequirements: '',
  monthlyTotalVolume: '',
  perPersonMonthlyIncome: '',
  promise: false,
  applicationDate: ''
})

// 编辑模式标志
const isEditMode = ref(false)

// 文件列表
const businessLicenseFiles = ref([])
const openingLicenseFiles = ref([])
const introductionPdfFiles = ref([])
const storeFrontPhotoFiles = ref([])
const officePhotoFiles = ref([])
const invoicePhotoFiles = ref([])
const contractPdfFiles = ref([])

// 验证规则
const rules = reactive({
  companyName: [
    { required: true, message: '请输入企业名称', trigger: 'blur' }
  ],
  unifiedSocialCreditCode: [
    { required: true, message: '请输入统一社会信用代码', trigger: 'blur' }
  ],
  legalPerson: [
    { required: true, message: '请输入法定代表人', trigger: 'blur' }
  ],
  legalPersonIdCard: [
    { required: true, message: '请输入法定代表人身份证号', trigger: 'blur' }
  ],
  contactPerson: [
    { required: true, message: '请输入联系人', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入企业地址', trigger: 'blur' }
  ],
  bankName: [
    { required: true, message: '请输入开户银行', trigger: 'blur' }
  ],
  bankAccount: [
    { required: true, message: '请输入银行账号', trigger: 'blur' }
  ],
  bankBranch: [
    { required: true, message: '请输入开户支行', trigger: 'blur' }
  ],
  // 新增字段验证
  companyIntroduction: [
    { required: true, message: '请输入公司介绍', trigger: 'blur' }
  ],
  flexibleEmploymentScenario: [
    { required: true, message: '请输入灵活用工场景', trigger: 'blur' }
  ],
  socialSecurityNumber: [
    { required: true, message: '请输入社保人数', trigger: 'blur' },
    { type: 'number', message: '社保人数必须是数字', trigger: 'blur' }
  ],
  operatorPhone: [
    { required: true, message: '请输入系统操作人电话', trigger: 'blur' }
  ],
  operatorMobile: [
    { required: true, message: '请输入系统操作人手机', trigger: 'blur' }
  ],
  operatorEmail: [
    { required: true, message: '请输入系统操作人邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  invoiceItemDemand: [
    { required: true, message: '请输入票目需求', trigger: 'blur' }
  ],
  invoiceType: [
    { required: true, message: '请至少选择一种发票类型', trigger: 'change' }
  ],
  monthlyTotalVolume: [
    { required: true, message: '请输入月度总体量', trigger: 'blur' }
  ],
  perPersonMonthlyIncome: [
    { required: true, message: '请输入每人每月收入区间', trigger: 'blur' }
  ],
  promise: [
    { required: true, message: '请阅读并同意承诺书', trigger: 'change' }
  ]
})

const submitting = ref(false)

// 文件上传处理方法
const handleBusinessLicenseChange = (file, fileList) => {
  businessLicenseFiles.value = fileList
}

const handleOpeningLicenseChange = (file, fileList) => {
  openingLicenseFiles.value = fileList
}

const handleIntroductionPDFChange = (file, fileList) => {
  introductionPdfFiles.value = fileList
}

const handleStoreFrontPhotoChange = (file, fileList) => {
  storeFrontPhotoFiles.value = fileList
}

const handleOfficePhotoChange = (file, fileList) => {
  officePhotoFiles.value = fileList
}

const handleInvoicePhotoChange = (file, fileList) => {
  invoicePhotoFiles.value = fileList
}

const handleContractPDFChange = (file, fileList) => {
  contractPdfFiles.value = fileList
}

const handlePreview = (uploadFile) => {
  // 预览文件
  console.log('preview file:', uploadFile)
}

const handleRemove = (uploadFile, uploadFiles) => {
  console.log('remove file:', uploadFile)
}

// OCR识别方法
const handleOCRRecognition = () => {
  // 营业执照OCR识别
  if (businessLicenseFiles.value.length === 0) {
    ElMessage.warning('请先上传营业执照')
    return
  }
  
  // 模拟OCR识别过程
  ElMessage.info('正在识别营业执照信息...')
  
  // 这里应该调用OCR识别API
  setTimeout(() => {
    ElMessage.success('营业执照识别成功')
    // 模拟识别结果
    form.companyName = '示例企业有限公司'
    form.unifiedSocialCreditCode = '911100001234567890'
    form.legalPerson = '张三'
    form.address = '北京市朝阳区示例街道123号'
  }, 1500)
}

const handleOpeningLicenseOCR = () => {
  // 开户许可证OCR识别
  if (openingLicenseFiles.value.length === 0) {
    ElMessage.warning('请先上传开户许可证')
    return
  }
  
  // 模拟OCR识别过程
  ElMessage.info('正在识别开户许可证信息...')
  
  // 这里应该调用OCR识别API
  setTimeout(() => {
    ElMessage.success('开户许可证识别成功')
    // 模拟识别结果
    form.bankName = '中国工商银行'
    form.bankAccount = '1234567890123456789'
    form.bankBranch = '北京市分行朝阳支行'
  }, 1500)
}

const handleIntroductionPDFRecognition = () => {
  // 公司介绍PDF识别
  if (introductionPdfFiles.value.length === 0) {
    ElMessage.warning('请先上传PDF文件')
    return
  }
  
  // 模拟PDF识别过程
  ElMessage.info('正在识别PDF内容...')
  
  // 这里应该调用PDF识别API
  setTimeout(() => {
    ElMessage.success('PDF识别成功')
    // 模拟识别结果
    form.companyIntroduction += '\n\n（来自PDF识别）我公司是一家专业从事XX行业的企业，成立于2010年，拥有丰富的行业经验和专业的团队...'
  }, 1500)
}

// 表单提交处理
const handleSubmit = () => {
  if (!formRef.value) return
  formRef.value.validate((valid) => {
    if (valid) {
      submitting.value = true
      
      // 处理文件上传
      const formData = new FormData()
      
      // 添加表单数据
      Object.keys(form).forEach(key => {
        // 处理数组类型
        if (Array.isArray(form[key])) {
          formData.append(key, JSON.stringify(form[key]))
        } else {
          formData.append(key, form[key])
        }
      })
      
      // 添加文件
      businessLicenseFiles.value.forEach((file, index) => {
        formData.append('businessLicenseFiles', file.raw, file.name)
      })
      
      openingLicenseFiles.value.forEach((file, index) => {
        formData.append('openingLicenseFiles', file.raw, file.name)
      })
      
      introductionPdfFiles.value.forEach((file, index) => {
        formData.append('introductionPdfFiles', file.raw, file.name)
      })
      
      storeFrontPhotoFiles.value.forEach((file, index) => {
        formData.append('storeFrontPhotoFiles', file.raw, file.name)
      })
      
      officePhotoFiles.value.forEach((file, index) => {
        formData.append('officePhotoFiles', file.raw, file.name)
      })
      
      invoicePhotoFiles.value.forEach((file, index) => {
        formData.append('invoicePhotoFiles', file.raw, file.name)
      })
      
      contractPdfFiles.value.forEach((file, index) => {
        formData.append('contractPdfFiles', file.raw, file.name)
      })
      
      // 根据模式选择请求方式
      const config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
      
      const request = isEditMode.value 
        ? axios.put(`/api/company/update/${form.id}`, formData, config)
        : axios.post('/api/company/register', formData, config)
      
      request
        .then(response => {
          const message = isEditMode.value ? '企业资料更新成功！' : '企业入驻申请提交成功！'
          ElMessage.success(message)
          
          if (!isEditMode.value) {
            // 重置表单
            formRef.value.resetFields()
            // 清空文件列表
            businessLicenseFiles.value = []
            openingLicenseFiles.value = []
            introductionPdfFiles.value = []
            storeFrontPhotoFiles.value = []
            officePhotoFiles.value = []
            invoicePhotoFiles.value = []
            contractPdfFiles.value = []
          }
        })
        .catch(error => {
          const message = isEditMode.value ? '更新失败，请检查输入信息' : '提交失败，请检查输入信息'
          ElMessage.error(message)
        })
        .finally(() => {
          submitting.value = false
        })
    } else {
      ElMessage.error('请检查并填写所有必填项')
      return false
    }
  })
}

const handleReset = () => {
  if (!formRef.value) return
  formRef.value.resetFields()
  // 清空文件列表
  businessLicenseFiles.value = []
  openingLicenseFiles.value = []
  introductionPdfFiles.value = []
  storeFrontPhotoFiles.value = []
  officePhotoFiles.value = []
  invoicePhotoFiles.value = []
  contractPdfFiles.value = []
}

// 加载企业数据
const loadCompanyData = async (id) => {
  try {
    submitting.value = true
    // 这里应该调用企业详情API
    // const response = await axios.get(`/api/company/${id}`)
    // const data = response.data
    
    // 模拟API响应
    const data = {
      id: id,
      companyName: '示例企业有限公司',
      unifiedSocialCreditCode: '911100001234567890',
      legalPerson: '张三',
      legalPersonIdCard: '110101199001011234',
      contactPerson: '李四',
      contactPhone: '13800138000',
      address: '北京市朝阳区示例街道123号',
      bankName: '中国工商银行',
      bankAccount: '1234567890123456789',
      bankBranch: '北京市分行朝阳支行',
      companyIntroduction: '示例企业简介',
      flexibleEmploymentScenario: '示例灵活用工场景',
      socialSecurityNumber: 50,
      operatorPhone: '010-88888888',
      operatorMobile: '13900139000',
      operatorEmail: 'example@company.com',
      invoiceItemDemand: '示例票目需求',
      invoiceType: ['1', '2'],
      needQualification: '1',
      qualificationRequirements: '示例资质要求',
      monthlyTotalVolume: '1000000',
      perPersonMonthlyIncome: '5000-8000元',
      promise: true,
      applicationDate: '2023-01-01'
    }
    
    // 更新表单数据
    Object.assign(form, data)
    
    // 更新文件列表（实际应用中应从API获取文件URL）
    businessLicenseFiles.value = [{ name: '营业执照.jpg', url: '#' }]
    openingLicenseFiles.value = [{ name: '开户许可证.jpg', url: '#' }]
    storeFrontPhotoFiles.value = [{ name: '门头照片.jpg', url: '#' }]
    officePhotoFiles.value = [{ name: '办公场景.jpg', url: '#' }]
    invoicePhotoFiles.value = [{ name: '发票.jpg', url: '#' }]
    contractPdfFiles.value = [{ name: '合同.pdf', url: '#' }]
    
    ElMessage.success('企业数据加载成功')
  } catch (error) {
    ElMessage.error('企业数据加载失败')
  } finally {
    submitting.value = false
  }
}

// 自动生成申请日期并检查编辑模式
onMounted(() => {
  const today = new Date()
  const year = today.getFullYear()
  const month = String(today.getMonth() + 1).padStart(2, '0')
  const day = String(today.getDate()).padStart(2, '0')
  form.applicationDate = `${year}-${month}-${day}`
  
  // 检查是否有企业ID参数，如有则进入编辑模式
  const id = route.params.id
  if (id) {
    isEditMode.value = true
    loadCompanyData(id)
  }
})
</script>

<style scoped>
.company-register {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  padding: 20px;
}

.register-card {
  width: 100%;
  max-width: 900px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  border-radius: 12px;
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 0 0 10px 0;
  color: #303133;
}

.card-header p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.register-form {
  margin-top: 30px;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 40px;
}

@media (max-width: 768px) {
  .register-form {
    margin-top: 20px;
  }
  
  .form-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .form-actions .el-button {
    width: 100%;
    max-width: 200px;
  }
}
</style>
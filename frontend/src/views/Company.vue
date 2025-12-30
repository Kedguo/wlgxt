<template>
  <div class="company-management">
    <div class="tabs-wrapper">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange">
        <el-tab-pane label="企业信息管理" name="companyList"></el-tab-pane>
        <el-tab-pane label="AI数据标准管理" name="riskStandard"></el-tab-pane>
        <el-tab-pane label="数据接口配置" name="riskInterface"></el-tab-pane>
      </el-tabs>
    </div>

    <!-- 企业列表视图 -->
    <el-card class="search-filter" shadow="never">
      <el-form :model="searchForm" label-width="120px" :inline="true">
        <el-form-item label="企业名称：">
          <el-input v-model="searchForm.companyName" placeholder="请输入企业名称"></el-input>
        </el-form-item>
        <el-form-item label="统一社会信用代码：">
          <el-input v-model="searchForm.unifiedSocialCreditCode" placeholder="请输入统一社会信用代码"></el-input>
        </el-form-item>
        <el-form-item label="状态：">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="待审核" value="0"></el-option>
            <el-option label="审核通过" value="1"></el-option>
            <el-option label="审核拒绝" value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="销售人员：">
          <el-input v-model="searchForm.salesPerson" placeholder="请输入销售人员"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button icon="RefreshRight" @click="handleReset">重置</el-button>
          <el-button type="success" icon="Plus" @click="handleAdd">新增企业</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="data-table" shadow="never">
      <el-table 
        v-loading="loading" 
        :data="companyList" 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="companyName" label="企业名称" min-width="180"></el-table-column>
        <el-table-column prop="unifiedSocialCreditCode" label="统一社会信用代码" min-width="180"></el-table-column>
        <el-table-column prop="legalPerson" label="法定代表人" min-width="100"></el-table-column>
        <el-table-column prop="contactPerson" label="联系人" min-width="100"></el-table-column>
        <el-table-column prop="contactPhone" label="联系电话" min-width="120"></el-table-column>
        <el-table-column prop="address" label="企业地址" min-width="200"></el-table-column>
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="150"></el-table-column>
        <el-table-column prop="salesPerson" label="销售人员" min-width="100"></el-table-column>
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" text @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" text @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-wrapper">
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
    </el-card>

    <!-- 企业详情对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <!-- 账户配置相关字段 -->
        <el-form-item label="所属企业：">
          <el-input v-model="currentCompany" disabled></el-input>
        </el-form-item>
        <el-form-item label="登录账号：" prop="loginAccount">
          <el-input v-model="form.loginAccount" placeholder="请输入登录账号"></el-input>
        </el-form-item>
        <el-form-item label="姓名：" prop="userName">
          <el-input v-model="form.userName" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item label="手机号：" prop="userPhone">
          <el-input v-model="form.userPhone" placeholder="请输入手机号"></el-input>
          <div class="el-form-item__help">用户登录系统后可在右上角个人中心修改密码</div>
        </el-form-item>
        <el-form-item label="登录密码：" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入登录密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="确认密码：" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请确认登录密码" show-password />
        </el-form-item>
        <el-form-item label="角色：" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色">
            <el-option
              v-for="option in roleOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态：" prop="userStatus">
          <el-select v-model="form.userStatus">
            <el-option
              v-for="option in statusOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        
        <!-- 账户配置完成，移除企业信息字段 -->
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Document, Plus, RefreshRight, View, Edit, Delete, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'

// 搜索表单
const searchForm = reactive({
  companyName: '',
  unifiedSocialCreditCode: '',
  status: '',
  salesPerson: ''
})

// 企业列表
const companyList = ref([])
const selectedCompanies = ref([])
const loading = ref(false)

// 分页信息
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增企业')
const formRef = ref(null)

// 表单数据 - 只保留账户配置相关字段
const form = reactive({
  id: null,
  // 账户配置相关字段
  loginAccount: '',
  userName: '',
  userPhone: '',
  role: '',
  userStatus: 1, // 默认有效
  // 密码字段
  password: '',
  confirmPassword: ''
})

// 角色选项
const roleOptions = ref([
  { label: '管理员', value: 'admin' },
  { label: '财务', value: 'finance' },
  { label: '操作员', value: 'operator' }
])

// 状态选项
const statusOptions = ref([
  { label: '有效', value: 1 },
  { label: '无效', value: 0 }
])

// 当前所属企业（从现有数据或登录用户获取）
const currentCompany = ref('第肆纪（深圳）数字科技有限公司')

// 表单验证规则
const rules = reactive({
  // 账户配置验证规则
  loginAccount: [
    { required: true, message: '请输入登录账号', trigger: 'blur' },
    { min: 4, max: 20, message: '登录账号长度在 4 到 20 个字符之间', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '登录账号只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  userName: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符之间', trigger: 'blur' }
  ],
  userPhone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入登录密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
    { pattern: /^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,20}$/, message: '密码必须包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  userStatus: [{ required: true, message: '请选择状态', trigger: 'change' }]
})

// 模拟数据
const mockCompanyList = [
  {
    id: 1,
    companyName: '科技有限公司',
    unifiedSocialCreditCode: '91110000MA00123456',
    legalPerson: '张三',
    legalPersonIdCard: '110101198001011234',
    contactPerson: '李四',
    contactPhone: '13800138000',
    address: '北京市朝阳区科技园路1号',
    status: 1,
    createTime: '2024-01-15 10:30:00',
    salesPerson: 'salesA'
  },
  {
    id: 2,
    companyName: '贸易有限公司',
    unifiedSocialCreditCode: '91110000MA00654321',
    legalPerson: '王五',
    legalPersonIdCard: '110101198505055678',
    contactPerson: '赵六',
    contactPhone: '13900139000',
    address: '上海市浦东新区贸易大道2号',
    status: 1,
    createTime: '2024-01-16 14:20:00',
    salesPerson: 'salesB'
  },
  {
    id: 3,
    companyName: '制造有限公司',
    unifiedSocialCreditCode: '91110000MA00789012',
    legalPerson: '钱七',
    legalPersonIdCard: '110101199010107890',
    contactPerson: '孙八',
    contactPhone: '13700137000',
    address: '广州市天河区制造路3号',
    status: 1,
    createTime: '2024-01-17 09:15:00',
    salesPerson: 'salesC'
  },
  {
    id: 4,
    companyName: '服务有限公司',
    unifiedSocialCreditCode: '91110000MA00345678',
    legalPerson: '周九',
    legalPersonIdCard: '110101198808083456',
    contactPerson: '吴十',
    contactPhone: '13600136000',
    address: '深圳市南山区服务路4号',
    status: 0,
    createTime: '2024-01-18 16:45:00',
    salesPerson: 'salesA'
  }
]

// 获取企业列表
const getCompanyList = async () => {
  try {
    loading.value = true
    // 模拟数据 - 添加筛选逻辑
    let filteredList = [...mockCompanyList]
    
    // 企业名称筛选
    if (searchForm.companyName) {
      filteredList = filteredList.filter(item => 
        item.companyName.includes(searchForm.companyName)
      )
    }
    
    // 统一社会信用代码筛选
    if (searchForm.unifiedSocialCreditCode) {
      filteredList = filteredList.filter(item => 
        item.unifiedSocialCreditCode.includes(searchForm.unifiedSocialCreditCode)
      )
    }
    
    // 状态筛选
    if (searchForm.status) {
      filteredList = filteredList.filter(item => 
        item.status === parseInt(searchForm.status)
      )
    }
    
    // 销售人员筛选
    if (searchForm.salesPerson) {
      filteredList = filteredList.filter(item => 
        item.salesPerson === searchForm.salesPerson
      )
    }
    
    companyList.value = filteredList
    pagination.total = filteredList.length
  } catch (error) {
    console.error('获取企业列表失败:', error)
    ElMessage.error('获取企业列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  getCompanyList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    companyName: '',
    unifiedSocialCreditCode: '',
    status: '',
    salesPerson: ''
  })
  pagination.currentPage = 1
  getCompanyList()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.pageSize = size
  getCompanyList()
}

// 当前页码变化
const handleCurrentChange = (current) => {
  pagination.currentPage = current
  getCompanyList()
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedCompanies.value = selection
}

// 新增企业
const handleAdd = () => {
  dialogTitle.value = '新增'
  // 重置表单所有字段 - 只保留账户配置字段
  Object.assign(form, {
    id: null,
    loginAccount: '',
    userName: '',
    userPhone: '',
    role: '',
    userStatus: 1, // 默认有效
    password: '',
    confirmPassword: ''
  })
  // 清空表单验证状态
  if (formRef.value) {
    formRef.value.resetFields()
  }
  dialogVisible.value = true
}

// 编辑企业
const handleEdit = (row) => {
  dialogTitle.value = '编辑账户'
  // 只保留账户配置字段的处理
  Object.assign(form, {
    id: row.id,
    // 账户配置字段保持为空或默认值
    loginAccount: '',
    userName: '',
    userPhone: '',
    role: '',
    userStatus: 1,
    password: '',
    confirmPassword: ''
  })
  dialogVisible.value = true
}

// 删除企业
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该企业吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('删除成功')
    getCompanyList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除企业失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 根据状态值获取状态名称
const getStatusName = (status) => {
  switch (status) {
    case 0: return '待审核'
    case 1: return '审核通过'
    case 2: return '审核拒绝'
    default: return '未知状态'
  }
}

// 根据状态值获取标签类型
const getStatusType = (status) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'success'
    case 2: return 'danger'
    default: return ''
  }
}

// 操作列已移除重置密码功能

// 子菜单相关
const activeTab = ref('companyList')
const router = useRouter()

// 处理标签页切换
const handleTabChange = (tabName) => {
  activeTab.value = tabName
  // 根据选中的标签页进行路由跳转
  if (tabName !== 'companyList') {
    router.push(`/company/${tabName}`)
  } else {
    router.push('/company')
  }
}

// 初始化时根据路由设置激活的标签页
const initActiveTab = () => {
  const currentPath = router.currentRoute.value.path
  if (currentPath.includes('risk-standard')) {
    activeTab.value = 'riskStandard'
  } else if (currentPath.includes('risk-interface')) {
    activeTab.value = 'riskInterface'
  } else {
    activeTab.value = 'companyList'
  }
}

// 检查账号是否已存在（模拟）
const checkAccountExists = async (account) => {
  // 模拟异步检查
  return new Promise((resolve) => {
    setTimeout(() => {
      // 模拟不存在（实际应调用API）
      resolve(false)
    }, 500)
  })
}

// 密码相关处理已改为用户输入

// 模拟发送密码到手机
const sendPasswordToPhone = async (phone, password) => {
  // 模拟异步发送
  return new Promise((resolve) => {
    setTimeout(() => {
      console.log(`密码 ${password} 已发送至 ${phone}`)
      resolve(true)
    }, 1000)
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    // 新增模式下检查账号是否已存在
    if (!form.id) {
      const exists = await checkAccountExists(form.loginAccount)
      if (exists) {
        ElMessage.error('登录账号已存在，请更换账号')
        return
      }
    }
    
    // 构建提交数据对象 - 包含账户配置数据和密码字段
    const submitData = {
      // 账户配置数据
      loginAccount: form.loginAccount,
      userName: form.userName,
      userPhone: form.userPhone,
      role: form.role,
      userStatus: form.userStatus,
      parentCompany: currentCompany.value,
      password: form.password // 包含密码字段
    }
    
    // 新增模式下检查密码
    if (!form.id) {
      // 模拟发送密码
      const sendSuccess = await sendPasswordToPhone(form.userPhone, form.password)
      if (!sendSuccess) {
        ElMessage.error('密码发送失败，请稍后重试')
        return
      }
      
      ElMessage.info(`密码已发送至手机号: ${form.userPhone}`)
    } else {
      // 编辑模式添加ID
      submitData.id = form.id
    }
    
    console.log('提交数据:', submitData)
    
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 800))
    
    ElMessage.success(form.id ? '编辑成功' : '新增成功')
    
    // 关闭对话框并刷新列表
    dialogVisible.value = false
    getCompanyList()
  } catch (error) {
    // 处理错误情况
    if (error !== 'cancel') {
      console.error('提交失败:', error)
      ElMessage.error('提交失败，请稍后重试')
    }
  }
}

// 组件挂载时执行
onMounted(() => {
  initActiveTab()
  getCompanyList()
})
</script>

<style scoped>
.company-management {
  padding: 20px;
}

.tabs-wrapper {
  margin-bottom: 20px;
}

.search-filter {
  margin-bottom: 20px;
}

.data-table {
  margin-bottom: 20px;
}

.pagination-wrapper {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .company-management {
    padding: 10px;
  }
  
  .el-form {
    --el-form-item-margin-bottom: 15px;
  }
  
  .el-table {
    font-size: 12px;
  }
  
  .el-dialog {
    width: 90% !important;
  }
}
</style>

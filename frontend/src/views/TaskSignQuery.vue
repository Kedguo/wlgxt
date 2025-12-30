<template>
  <div class="task-sign-query">
    <h2>签约信息查询</h2>
    
    <el-card>
      <div class="filter-bar">
        <h3>查询条件</h3>
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="任务编号">
            <el-input v-model="searchForm.taskId" placeholder="请输入任务编号" clearable style="width: 250px;"></el-input>
          </el-form-item>
          <el-form-item label="姓名">
            <el-input v-model="searchForm.freelancerName" placeholder="请输入姓名" clearable style="width: 150px;"></el-input>
          </el-form-item>
          <el-form-item label="身份证号">
            <el-input v-model="searchForm.idNumber" placeholder="请输入身份证号" clearable style="width: 200px;"></el-input>
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="searchForm.phoneNumber" placeholder="请输入手机号" clearable style="width: 150px;"></el-input>
          </el-form-item>
          <el-form-item label="签约状态">
            <el-select v-model="searchForm.signStatus" placeholder="请选择签约状态" clearable style="width: 150px;">
              <el-option label="待签约" value="0"></el-option>
              <el-option label="已签约" value="1"></el-option>
              <el-option label="已过期" value="2"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
            <el-button type="success" @click="handleExport">导出数据</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="sign-info">
        <h3>签约信息列表</h3>
        <el-table :data="signInfoList" style="width: 100%">
          <el-table-column prop="createTime" label="创单时间" width="150"></el-table-column>
          <el-table-column prop="freelancerName" label="姓名" width="120"></el-table-column>
          <el-table-column prop="idNumber" label="身份证号" width="180">
            <template #default="scope">
              {{ maskIdNumber(scope.row.idNumber) }}
            </template>
          </el-table-column>
          <el-table-column prop="phoneNumber" label="手机号" width="150">
            <template #default="scope">
              {{ maskPhoneNumber(scope.row.phoneNumber) }}
            </template>
          </el-table-column>
          <el-table-column prop="paymentAccount" label="支付账号" width="180"></el-table-column>
          <el-table-column prop="bankCardNumber" label="银行卡号" width="180">
            <template #default="scope">
              {{ maskBankCardNumber(scope.row.bankCardNumber) }}
            </template>
          </el-table-column>
          <el-table-column prop="defaultContactMethod" label="默认联系方式" width="150">
            <template #default="scope">
              <el-tag :type="getContactMethodType(scope.row.defaultContactMethod)">
                {{ getContactMethodName(scope.row.defaultContactMethod) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="signStatus" label="签约状态" width="120">
            <template #default="scope">
              <el-tag :type="getSignStatusColor(scope.row.signStatus)">
                {{ getSignStatusName(scope.row.signStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="companyName" label="企业名称" width="180"></el-table-column>
          <el-table-column prop="serviceProviderName" label="服务商名称" width="180"></el-table-column>
          <el-table-column prop="businessType" label="业务类型" width="120"></el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="scope">
              <el-button
                type="primary"
                size="small"
                @click="viewSignDetail(scope.row)"
              >
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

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

    <!-- 签约详情对话框 -->
    <el-dialog
      title="签约详情"
      v-model="detailDialogVisible"
      width="800px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="创单时间">{{ selectedSignInfo?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ selectedSignInfo?.freelancerName }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ selectedSignInfo?.idNumber }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ selectedSignInfo?.phoneNumber }}</el-descriptions-item>
        <el-descriptions-item label="支付账号">{{ selectedSignInfo?.paymentAccount }}</el-descriptions-item>
        <el-descriptions-item label="银行卡号">{{ selectedSignInfo?.bankCardNumber }}</el-descriptions-item>
        <el-descriptions-item label="银行名称">{{ selectedSignInfo?.bankName }}</el-descriptions-item>
        <el-descriptions-item label="默认联系方式">{{ getContactMethodName(selectedSignInfo?.defaultContactMethod) }}</el-descriptions-item>
        <el-descriptions-item label="签约状态">{{ getSignStatusName(selectedSignInfo?.signStatus) }}</el-descriptions-item>
        <el-descriptions-item label="企业名称">{{ selectedSignInfo?.companyName }}</el-descriptions-item>
        <el-descriptions-item label="服务商名称">{{ selectedSignInfo?.serviceProviderName }}</el-descriptions-item>
        <el-descriptions-item label="业务类型">{{ selectedSignInfo?.businessType }}</el-descriptions-item>
        <el-descriptions-item label="任务名称">{{ selectedSignInfo?.taskName }}</el-descriptions-item>
        <el-descriptions-item label="任务金额">{{ selectedSignInfo?.taskAmount }} 元</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import axios from '../utils/axios'
import * as XLSX from 'xlsx'

// 搜索表单
const searchForm = ref({
  taskId: '',
  freelancerName: '',
  idNumber: '',
  phoneNumber: '',
  signStatus: ''
})

// 签约信息列表数据
const signInfoList = ref([])

// 分页数据
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框状态
const detailDialogVisible = ref(false)

// 选中的签约信息
const selectedSignInfo = ref(null)

// 模拟数据
const mockSignInfoList = [
  {
    id: 1,
    createTime: '2025-12-05 11:21:06',
    freelancerName: '张三',
    idNumber: '320103199001011234',
    phoneNumber: '16600005555',
    paymentAccount: '6231021002759082',
    bankCardNumber: '6231021002759082',
    bankName: '中国银行',
    defaultContactMethod: '0',
    signStatus: '0',
    companyName: '南京江宁开发区产业发展中心',
    serviceProviderName: '丛马互联网人力资源有限公司',
    businessType: '委托任务',
    taskName: '数据录入任务',
    taskAmount: 1000
  },
  {
    id: 2,
    createTime: '2025-12-04 08:41:07',
    freelancerName: '李四',
    idNumber: '320121199502025678',
    phoneNumber: '13800006666',
    paymentAccount: '62177017000424349',
    bankCardNumber: '62177017000424349',
    bankName: '建设银行',
    defaultContactMethod: '1',
    signStatus: '1',
    companyName: '南京江宁开发区产业发展中心',
    serviceProviderName: '丛马互联网人力资源有限公司',
    businessType: '委托任务',
    taskName: '客服支持任务',
    taskAmount: 2000
  }
]

// 获取签约信息列表
const getSignInfoList = async () => {
  try {
    // 实际项目中调用API获取签约信息列表
    // const res = await axios.get('/task/sign/query', {
    //   params: {
    //     page: pagination.currentPage,
    //     pageSize: pagination.pageSize,
    //     ...searchForm.value
    //   }
    // })
    // signInfoList.value = res.data.records
    // pagination.total = res.data.total
    
    // 模拟数据过滤
    let filteredList = [...mockSignInfoList]
    
    // 根据搜索条件过滤数据
    if (searchForm.value.taskId) {
      // 实际项目中应该根据任务ID过滤
    }
    if (searchForm.value.freelancerName) {
      filteredList = filteredList.filter(item => 
        item.freelancerName.includes(searchForm.value.freelancerName)
      )
    }
    if (searchForm.value.idNumber) {
      filteredList = filteredList.filter(item => 
        item.idNumber.includes(searchForm.value.idNumber)
      )
    }
    if (searchForm.value.phoneNumber) {
      filteredList = filteredList.filter(item => 
        item.phoneNumber.includes(searchForm.value.phoneNumber)
      )
    }
    if (searchForm.value.signStatus) {
      filteredList = filteredList.filter(item => 
        item.signStatus === searchForm.value.signStatus
      )
    }
    
    signInfoList.value = filteredList
    pagination.total = signInfoList.value.length
  } catch (error) {
    console.error('获取签约信息列表失败:', error)
    ElMessage.error('获取数据失败，请稍后重试')
  }
}

// 查询处理
const handleSearch = () => {
  pagination.currentPage = 1
  getSignInfoList()
}

// 重置处理
const handleReset = () => {
  searchForm.value = {
    taskId: '',
    freelancerName: '',
    idNumber: '',
    phoneNumber: '',
    signStatus: ''
  }
  getSignInfoList()
}

// 导出数据
const handleExport = async () => {
  const loading = ElLoading.service({
    lock: true,
    text: '正在导出数据，请稍候...',
    background: 'rgba(0, 0, 0, 0.7)'
  })

  try {
    // 实际项目中调用API获取导出数据
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 准备导出数据
    const exportData = signInfoList.value.map(item => ({
      '序号': item.id,
      '灵工姓名': item.freelancerName,
      '身份证号': item.idNumber,
      '手机号': item.phoneNumber,
      '支付账号': item.paymentAccount,
      '银行卡号': item.bankCardNumber,
      '银行名称': item.bankName,
      '联系方式': getContactMethodName(item.defaultContactMethod),
      '签约状态': getSignStatusName(item.signStatus),
      '企业名称': item.companyName,
      '服务商名称': item.serviceProviderName,
      '业务类型': item.businessType,
      '任务名称': item.taskName,
      '任务金额': item.taskAmount
    }))
    
    // 生成工作簿和工作表
    const ws = XLSX.utils.json_to_sheet(exportData)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '签约信息')
    
    // 导出Excel文件
    XLSX.writeFile(wb, `签约信息_${new Date().getTime()}.xlsx`)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请稍后重试')
  } finally {
    loading.close()
  }
}

// 查看详情
const viewSignDetail = (row) => {
  selectedSignInfo.value = { ...row }
  detailDialogVisible.value = true
}

// 分页处理
const handleSizeChange = (val) => {
  pagination.pageSize = val
  getSignInfoList()
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
  getSignInfoList()
}

// 工具函数
const maskIdNumber = (idNumber) => {
  if (!idNumber) return ''
  return idNumber.replace(/(\d{6})\d{8}(\d{4})/, '$1********$2')
}

const maskPhoneNumber = (phoneNumber) => {
  if (!phoneNumber) return ''
  return phoneNumber.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const maskBankCardNumber = (bankCardNumber) => {
  if (!bankCardNumber) return ''
  const len = bankCardNumber.length
  if (len > 8) {
    const prefix = bankCardNumber.substring(0, 4)
    const suffix = bankCardNumber.substring(len - 4)
    return `${prefix} **** **** ${suffix}`
  }
  return bankCardNumber
}

const getContactMethodType = (type) => {
  const typeMap = {
    '0': 'primary',
    '1': 'success'
  }
  return typeMap[type] || 'default'
}

const getContactMethodName = (type) => {
  const nameMap = {
    '0': '短信',
    '1': '邮件'
  }
  return nameMap[type] || '未知'
}

const getSignStatusColor = (status) => {
  const colorMap = {
    '0': 'warning',
    '1': 'success',
    '2': 'danger'
  }
  return colorMap[status] || 'default'
}

const getSignStatusName = (status) => {
  const nameMap = {
    '0': '待签约',
    '1': '已签约',
    '2': '已过期'
  }
  return nameMap[status] || '未知'
}

// 组件挂载时获取数据
onMounted(() => {
  getSignInfoList()
})
</script>

<style scoped>
.task-sign-query {
  padding: 20px;
}

.filter-bar {
  margin-bottom: 20px;
}

.filter-bar h3 {
  margin-bottom: 10px;
  font-size: 16px;
  color: #333;
}

.sign-info h3 {
  margin-bottom: 10px;
  font-size: 16px;
  color: #333;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.dialog-footer {
  text-align: right;
}
</style>
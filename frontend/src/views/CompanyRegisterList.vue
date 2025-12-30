<template>
<div class="company-register-list">
  <el-card class="list-card">
    <template #header>
      <div class="card-header">
        <h2>企业入驻申请管理</h2>
        <el-button type="primary" @click="handleAddNew">
          <el-icon><Plus /></el-icon>
          新增入驻申请
        </el-button>
      </div>
    </template>
    
    <!-- 筛选区域 -->
    <el-form :model="filterForm" label-width="80px" inline>
      <el-form-item label="企业名称">
        <el-input v-model="filterForm.companyName" placeholder="请输入企业名称" clearable />
      </el-form-item>
      <el-form-item label="统一社会信用代码">
        <el-input v-model="filterForm.unifiedSocialCreditCode" placeholder="请输入信用代码" clearable />
      </el-form-item>
      <el-form-item label="申请状态">
        <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
          <el-option label="待审核" value="pending" />
          <el-option label="已通过" value="approved" />
          <el-option label="已拒绝" value="rejected" />
          <el-option label="资料不全" value="incomplete" />
        </el-select>
      </el-form-item>
      <el-form-item label="申请日期">
        <el-date-picker
          v-model="filterForm.applicationDate"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          format="YYYY-MM-DD"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button @click="handleResetFilter">重置</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 统计卡片 -->
    <div class="stats-container">
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-number">{{ totalCount }}</div>
          <div class="stat-label">总申请数</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-number pending">{{ pendingCount }}</div>
          <div class="stat-label">待审核</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-number approved">{{ approvedCount }}</div>
          <div class="stat-label">已通过</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-number rejected">{{ rejectedCount }}</div>
          <div class="stat-label">已拒绝</div>
        </div>
      </el-card>
    </div>
    
    <!-- 数据表格 -->
    <el-table :data="companyList" stripe style="width: 100%" v-loading="loading">
      <el-table-column type="index" width="50" />
      <el-table-column prop="companyName" label="企业名称" min-width="180" />
      <el-table-column prop="unifiedSocialCreditCode" label="统一社会信用代码" min-width="180" />
      <el-table-column prop="legalPerson" label="法定代表人" width="120" />
      <el-table-column prop="contactPerson" label="联系人" width="100" />
      <el-table-column prop="contactPhone" label="联系电话" width="120" />
      <el-table-column prop="status" label="申请状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="applicationDate" label="申请日期" width="150" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleView(scope.row)">
            <el-icon><View /></el-icon>
            查看
          </el-button>
          <el-button type="success" size="small" @click="handleEdit(scope.row)" :disabled="scope.row.status !== 'pending' && scope.row.status !== 'incomplete'">
            <el-icon><Edit /></el-icon>
            修改
          </el-button>
          <el-button type="danger" size="small" @click="handleDelete(scope.row)">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalCount"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </el-card>
  
  <!-- 查看详情对话框 -->
  <el-dialog
    v-model="detailVisible"
    title="企业入驻申请详情"
    width="800px"
    :close-on-click-modal="false"
  >
    <div v-if="currentCompany" class="company-detail">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="企业名称">{{ currentCompany.companyName }}</el-descriptions-item>
        <el-descriptions-item label="统一社会信用代码">{{ currentCompany.unifiedSocialCreditCode }}</el-descriptions-item>
        <el-descriptions-item label="法定代表人">{{ currentCompany.legalPerson }}</el-descriptions-item>
        <el-descriptions-item label="法人身份证号">{{ currentCompany.legalPersonIdCard }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentCompany.contactPerson }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentCompany.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="企业地址" :span="2">{{ currentCompany.address }}</el-descriptions-item>
        <el-descriptions-item label="开户银行">{{ currentCompany.bankName }}</el-descriptions-item>
        <el-descriptions-item label="银行账号">{{ currentCompany.bankAccount }}</el-descriptions-item>
        <el-descriptions-item label="开户支行">{{ currentCompany.bankBranch }}</el-descriptions-item>
        <el-descriptions-item label="申请状态">{{ getStatusText(currentCompany.status) }}</el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ currentCompany.applicationDate }}</el-descriptions-item>
        <el-descriptions-item label="公司介绍" :span="2">{{ currentCompany.companyIntroduction }}</el-descriptions-item>
        <el-descriptions-item label="灵活用工场景" :span="2">{{ currentCompany.flexibleEmploymentScenario }}</el-descriptions-item>
      </el-descriptions>
    </div>
  </el-dialog>
</div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, View, Edit, Delete } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()

// 筛选表单
const filterForm = reactive({
  companyName: '',
  unifiedSocialCreditCode: '',
  status: '',
  applicationDate: []
})

// 数据表格
const companyList = ref([])
const loading = ref(false)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)

// 统计数据
const pendingCount = ref(0)
const approvedCount = ref(0)
const rejectedCount = ref(0)

// 详情对话框
const detailVisible = ref(false)
const currentCompany = ref(null)

// 模拟数据
const mockData = [
  {
    id: 1,
    companyName: '示例公司1',
    unifiedSocialCreditCode: '911100001234567890',
    legalPerson: '张三',
    legalPersonIdCard: '110101199001011234',
    contactPerson: '李四',
    contactPhone: '13800138000',
    address: '北京市朝阳区示例街道123号',
    bankName: '中国工商银行',
    bankAccount: '1234567890123456789',
    bankBranch: '北京市分行朝阳支行',
    companyIntroduction: '示例公司1的介绍',
    flexibleEmploymentScenario: '示例场景1',
    status: 'pending',
    applicationDate: '2023-05-15'
  },
  {
    id: 2,
    companyName: '示例公司2',
    unifiedSocialCreditCode: '911100009876543210',
    legalPerson: '王五',
    legalPersonIdCard: '110101198505055678',
    contactPerson: '赵六',
    contactPhone: '13900139000',
    address: '上海市浦东新区示例路456号',
    bankName: '中国建设银行',
    bankAccount: '9876543210987654321',
    bankBranch: '上海市分行浦东支行',
    companyIntroduction: '示例公司2的介绍',
    flexibleEmploymentScenario: '示例场景2',
    status: 'approved',
    applicationDate: '2023-05-16'
  },
  {
    id: 3,
    companyName: '示例公司3',
    unifiedSocialCreditCode: '911100005678901234',
    legalPerson: '孙七',
    legalPersonIdCard: '110101199510109012',
    contactPerson: '周八',
    contactPhone: '13700137000',
    address: '广州市天河区示例大道789号',
    bankName: '中国农业银行',
    bankAccount: '5678901234567890123',
    bankBranch: '广州市分行天河支行',
    companyIntroduction: '示例公司3的介绍',
    flexibleEmploymentScenario: '示例场景3',
    status: 'rejected',
    applicationDate: '2023-05-17'
  },
  {
    id: 4,
    companyName: '示例公司4',
    unifiedSocialCreditCode: '911100004321098765',
    legalPerson: '吴九',
    legalPersonIdCard: '110101198008083456',
    contactPerson: '郑十',
    contactPhone: '13600136000',
    address: '深圳市南山区示例南路321号',
    bankName: '中国银行',
    bankAccount: '4321098765432109876',
    bankBranch: '深圳市分行南山支行',
    companyIntroduction: '示例公司4的介绍',
    flexibleEmploymentScenario: '示例场景4',
    status: 'incomplete',
    applicationDate: '2023-05-18'
  },
  {
    id: 5,
    companyName: '示例公司5',
    unifiedSocialCreditCode: '911100007890123456',
    legalPerson: '冯十一',
    legalPersonIdCard: '110101197503037890',
    contactPerson: '陈十二',
    contactPhone: '13500135000',
    address: '杭州市西湖区示例北路654号',
    bankName: '交通银行',
    bankAccount: '7890123456789012345',
    bankBranch: '杭州市分行西湖支行',
    companyIntroduction: '示例公司5的介绍',
    flexibleEmploymentScenario: '示例场景5',
    status: 'pending',
    applicationDate: '2023-05-19'
  }
]

// 加载数据
const loadData = () => {
  loading.value = true
  // 模拟API请求延迟
  setTimeout(() => {
    // 应用筛选条件
    let filteredData = [...mockData]
    if (filterForm.companyName) {
      filteredData = filteredData.filter(item => item.companyName.includes(filterForm.companyName))
    }
    if (filterForm.unifiedSocialCreditCode) {
      filteredData = filteredData.filter(item => item.unifiedSocialCreditCode.includes(filterForm.unifiedSocialCreditCode))
    }
    if (filterForm.status) {
      filteredData = filteredData.filter(item => item.status === filterForm.status)
    }
    if (filterForm.applicationDate && filterForm.applicationDate.length === 2) {
      const startDate = new Date(filterForm.applicationDate[0])
      const endDate = new Date(filterForm.applicationDate[1])
      filteredData = filteredData.filter(item => {
        const itemDate = new Date(item.applicationDate)
        return itemDate >= startDate && itemDate <= endDate
      })
    }
    
    // 计算分页
    const startIndex = (currentPage.value - 1) * pageSize.value
    const endIndex = startIndex + pageSize.value
    companyList.value = filteredData.slice(startIndex, endIndex)
    totalCount.value = filteredData.length
    
    // 更新统计数据
    pendingCount.value = filteredData.filter(item => item.status === 'pending').length
    approvedCount.value = filteredData.filter(item => item.status === 'approved').length
    rejectedCount.value = filteredData.filter(item => item.status === 'rejected').length
    
    loading.value = false
  }, 500)
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'danger',
    'incomplete': 'info'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    'pending': '待审核',
    'approved': '已通过',
    'rejected': '已拒绝',
    'incomplete': '资料不全'
  }
  return textMap[status] || '未知状态'
}

// 查看详情
const handleView = (row) => {
  currentCompany.value = { ...row }
  detailVisible.value = true
}

// 修改
const handleEdit = (row) => {
  router.push({ path: '/register/form', params: { id: row.id } })
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 模拟删除操作
    const index = mockData.findIndex(item => item.id === row.id)
    if (index !== -1) {
      mockData.splice(index, 1)
      loadData()
      ElMessage.success('删除成功')
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 新增
const handleAddNew = () => {
  router.push('/register/form')
}

// 查询
const handleSearch = () => {
  currentPage.value = 1
  loadData()
}

// 重置筛选条件
const handleResetFilter = () => {
  filterForm.companyName = ''
  filterForm.unifiedSocialCreditCode = ''
  filterForm.status = ''
  filterForm.applicationDate = []
  currentPage.value = 1
  loadData()
}

// 分页大小变化
const handleSizeChange = (newSize) => {
  pageSize.value = newSize
  currentPage.value = 1
  loadData()
}

// 当前页变化
const handleCurrentChange = (newPage) => {
  currentPage.value = newPage
  loadData()
}

// 初始化加载数据
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.company-register-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-container {
  display: flex;
  gap: 20px;
  margin: 20px 0;
  flex-wrap: wrap;
}

.stat-card {
  flex: 1;
  min-width: 200px;
  cursor: pointer;
}

.stat-content {
  text-align: center;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 10px;
}

.stat-number.pending {
  color: #e6a23c;
}

.stat-number.approved {
  color: #67c23a;
}

.stat-number.rejected {
  color: #f56c6c;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.company-detail {
  margin-top: 20px;
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .stats-container {
    flex-direction: column;
  }
  
  .stat-card {
    min-width: 100%;
  }
}
</style>
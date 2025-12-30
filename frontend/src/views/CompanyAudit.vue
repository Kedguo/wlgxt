<template>
  <div class="company-audit-container">
    <div class="page-header">
      <h2>企业审核</h2>
      <div class="header-actions">
        <el-button type="primary" @click="batchAudit" :disabled="!selectedCompanies.length">
          <el-icon><Check /></el-icon> 批量审核
        </el-button>
      </div>
    </div>

    <div class="filter-section">
      <el-form :model="filterForm" inline>
        <el-form-item label="企业名称">
          <el-input v-model="filterForm.companyName" placeholder="请输入企业名称" clearable />
        </el-form-item>
        <el-form-item label="来源渠道">
          <el-select v-model="filterForm.sourceChannel" placeholder="请选择来源渠道" clearable>
            <el-option v-for="channel in sourceChannels" :key="channel" :label="channel" :value="channel" />
          </el-select>
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="filterForm.status" placeholder="请选择审核状态" clearable>
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-section">
      <el-table
        :data="companyList"
        border
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="企业ID" width="100" />
        <el-table-column prop="companyName" label="企业名称" min-width="180" />
        <el-table-column prop="unifiedSocialCreditCode" label="统一社会信用代码" min-width="200" /> <!-- 与入驻页面字段一致 -->
        <el-table-column prop="sourceChannel" label="来源渠道" min-width="150" /> <!-- 企业来源渠道 -->
        <el-table-column prop="legalPerson" label="法定代表人" min-width="120" />
        <el-table-column prop="contactPerson" label="联系人" min-width="100" />
        <el-table-column prop="contactPhone" label="联系电话" min-width="120" />
        <el-table-column prop="registerTime" label="注册时间" min-width="150" />
        <el-table-column prop="status" label="审核状态" width="120">
          <template #default="scope">
            <el-tag
              :type="scope.row.status === 'approved' ? 'success' : scope.row.status === 'rejected' ? 'danger' : 'warning'"
            >
              {{ scope.row.status === 'pending' ? '待审核' : scope.row.status === 'approved' ? '已通过' : '已拒绝' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button-group>
              <el-button type="primary" size="small" @click="viewDetail(scope.row)">
                <el-icon><View /></el-icon> 查看详情
              </el-button>
              <el-button type="success" size="small" @click="approveCompany(scope.row)" :disabled="scope.row.status !== 'pending'">
                <el-icon><Check /></el-icon> 审核通过
              </el-button>
              <el-button type="danger" size="small" @click="rejectCompany(scope.row)" :disabled="scope.row.status !== 'pending'">
                <el-icon><Delete /></el-icon> 驳回修改
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-section">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 企业详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="企业详情"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-if="currentCompany" class="company-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="企业ID">{{ currentCompany.id }}</el-descriptions-item>
        <el-descriptions-item label="企业名称">{{ currentCompany.companyName }}</el-descriptions-item>
        <el-descriptions-item label="统一社会信用代码">{{ currentCompany.unifiedSocialCreditCode }}</el-descriptions-item>
        <el-descriptions-item label="企业来源渠道">{{ currentCompany.sourceChannel }}</el-descriptions-item>
          <el-descriptions-item label="法定代表人">{{ currentCompany.legalPerson }}</el-descriptions-item>
          <el-descriptions-item label="注册地址">{{ currentCompany.registerAddress }}</el-descriptions-item>
          <el-descriptions-item label="成立时间">{{ currentCompany.establishmentTime }}</el-descriptions-item>
          <el-descriptions-item label="联系人">{{ currentCompany.contactPerson }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentCompany.contactPhone }}</el-descriptions-item>
          <el-descriptions-item label="联系人邮箱">{{ currentCompany.contactEmail }}</el-descriptions-item>
          <el-descriptions-item label="经营范围">{{ currentCompany.businessScope }}</el-descriptions-item>
          <el-descriptions-item label="营业执照" span="2">
            <el-link type="primary" @click="viewLicense(currentCompany)">{{ currentCompany.businessLicense }}</el-link>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ currentCompany.registerTime }}</el-descriptions-item>
          <el-descriptions-item label="审核状态">
            <el-tag
              :type="currentCompany.status === 'approved' ? 'success' : currentCompany.status === 'rejected' ? 'danger' : 'warning'"
            >
              {{ currentCompany.status === 'pending' ? '待审核' : currentCompany.status === 'approved' ? '已通过' : '已拒绝' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog
      v-model="auditVisible"
      :title="auditType === 'approve' ? '准予入驻' : '拒绝入驻'"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="auditForm" label-width="80px">
        <el-form-item label="审核意见">
          <el-input
            v-model="auditForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入审核意见"
          />
        </el-form-item>
        <!-- 审核通过时需要输入密码 -->
        <el-form-item 
          label="审核密码" 
          v-if="auditType === 'approve'"
          prop="password"
        >
          <el-input
            v-model="auditForm.password"
            type="password"
            placeholder="请输入6位数字审核密码"
            maxlength="6"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAudit" :loading="confirming">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Check, 
  Search, 
  View, 
  Delete 
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 分页数据
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 筛选表单
const filterForm = reactive({
  companyName: '',
  status: '',
  sourceChannel: '' // 添加来源渠道筛选
})

// 添加筛选表单的来源渠道选项
const sourceChannels = ref(['官网申请', '合作伙伴推荐', '线下推广', '其他'])

// 企业列表数据
const companyList = ref([])

// 选中的企业
const selectedCompanies = ref([])

// 详情对话框
const detailVisible = ref(false)
const currentCompany = ref(null)

// 审核对话框
const auditVisible = ref(false)
const auditType = ref('')
const confirming = ref(false)
const auditForm = reactive({
  comment: '',
  password: ''
})

// 模拟数据 - 实际项目中应从API获取
const mockCompanies = [
  {
    id: '1001',
    companyName: '北京科技有限公司',
    unifiedSocialCreditCode: '91110105MA01234567', // 与入驻页面字段一致
    sourceChannel: '官网申请', // 企业来源渠道
    legalPerson: '张三',
    registerAddress: '北京市朝阳区建国路1号',
    establishmentTime: '2020-01-01',
    contactPerson: '李四',
    contactPhone: '13800138001',
    contactEmail: 'lisi@example.com',
    businessScope: '技术开发、技术咨询、技术服务',
    businessLicense: 'business_license_001.jpg',
    registerTime: '2024-01-15 10:30:00',
    status: 'pending'
  },
  {
    id: '1002',
    companyName: '上海贸易有限公司',
    unifiedSocialCreditCode: '91310105MA76543210', // 与入驻页面字段一致
    sourceChannel: '合作伙伴推荐', // 企业来源渠道
    legalPerson: '王五',
    registerAddress: '上海市浦东新区陆家嘴环路1000号',
    establishmentTime: '2018-05-10',
    contactPerson: '赵六',
    contactPhone: '13900139002',
    contactEmail: 'zhaoliu@example.com',
    businessScope: '货物进出口、技术进出口',
    businessLicense: 'business_license_002.jpg',
    registerTime: '2024-01-16 14:20:00',
    status: 'pending'
  },
  {
    id: '1003',
    companyName: '广州制造有限公司',
    unifiedSocialCreditCode: '91440105MA11223344', // 与入驻页面字段一致
    sourceChannel: '线下推广', // 企业来源渠道
    legalPerson: '孙七',
    registerAddress: '广州市天河区天河路385号',
    establishmentTime: '2015-03-20',
    contactPerson: '周八',
    contactPhone: '13700137003',
    contactEmail: 'zhouba@example.com',
    businessScope: '制造、加工、销售：电子产品',
    businessLicense: 'business_license_003.jpg',
    registerTime: '2024-01-17 09:45:00',
    status: 'approved'
  }
]

// 初始化数据
onMounted(() => {
  loadCompanyList()
})

// 加载企业列表
const loadCompanyList = () => {
  // 模拟API请求 - 实际项目中应替换为真实API调用
  setTimeout(() => {
    let filtered = [...mockCompanies]
    
    // 筛选条件
  if (filterForm.companyName) {
    filtered = filtered.filter(item => item.companyName.includes(filterForm.companyName))
  }
  if (filterForm.sourceChannel) {
    filtered = filtered.filter(item => item.sourceChannel === filterForm.sourceChannel)
  }
  if (filterForm.status) {
    filtered = filtered.filter(item => item.status === filterForm.status)
  }
    
    total.value = filtered.length
    companyList.value = filtered.slice((currentPage.value - 1) * pageSize.value, currentPage.value * pageSize.value)
  }, 500)
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadCompanyList()
}

// 重置筛选条件
const resetFilter = () => {
  filterForm.companyName = ''
  filterForm.status = ''
  filterForm.sourceChannel = '' // 重置来源渠道筛选
  currentPage.value = 1
  loadCompanyList()
}

// 选择企业
const handleSelectionChange = (selection) => {
  selectedCompanies.value = selection
}

// 查看详情
const viewDetail = (row) => {
  currentCompany.value = row
  detailVisible.value = true
}

// 查看营业执照
const viewLicense = (row) => {
  ElMessage.info(`查看营业执照：${row.businessLicense}`)
  // 实际项目中可以打开新窗口显示营业执照图片
}

// 审核通过
const approveCompany = (row) => {
  currentCompany.value = row
  auditType.value = 'approve'
  auditVisible.value = true
}

// 驳回修改
const rejectCompany = (row) => {
  currentCompany.value = row
  auditType.value = 'reject'
  auditVisible.value = true
}

// 确认审核
const confirmAudit = () => {
  // 审核通过时需要验证密码
  if (auditType.value === 'approve') {
    // 验证密码格式（6位数字）
    const passwordRegex = /^\d{6}$/
    if (!passwordRegex.test(auditForm.password)) {
      ElMessage.error('请输入6位数字审核密码')
      return
    }
    
    // 模拟密码验证 - 实际项目中应替换为真实的密码验证逻辑
    if (auditForm.password !== '123456') { // 这里使用固定密码作为示例
      ElMessage.error('审核密码错误')
      return
    }
  }
  
  confirming.value = true
  
  // 模拟API请求 - 实际项目中应替换为真实API调用
  setTimeout(() => {
    // 更新本地数据
    const index = mockCompanies.findIndex(item => item.id === currentCompany.value.id)
    if (index !== -1) {
      mockCompanies[index].status = auditType.value === 'approve' ? 'approved' : 'rejected'
      mockCompanies[index].auditComment = auditForm.comment
      mockCompanies[index].auditTime = new Date().toLocaleString()
    }
    
    // 重新加载数据
    loadCompanyList()
    
    // 关闭对话框
    auditVisible.value = false
    auditForm.comment = ''
    auditForm.password = ''
    confirming.value = false
    
    ElMessage.success(`${auditType.value === 'approve' ? '审核通过' : '驳回修改'}操作成功`)
  }, 500)
}

// 批量审核
const batchAudit = () => {
  ElMessage.info('批量审核功能开发中')
}

// 分页事件
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadCompanyList()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadCompanyList()
}
</script>

<style scoped>
.company-audit-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.table-section {
  flex: 1;
  overflow: hidden;
  margin-bottom: 20px;
}

.pagination-section {
  display: flex;
  justify-content: flex-end;
}

.company-detail {
  margin-top: 10px;
}

.header-actions {
  display: flex;
  gap: 10px;
}
</style>
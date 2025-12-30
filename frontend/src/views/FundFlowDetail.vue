<template>
  <div class="fund-flow-detail">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>资金流水管理</span>
        </div>
      </template>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input
              v-model="searchForm.flowNo"
              placeholder="流水编号"
              clearable
            />
          </el-col>
          <el-col :span="6">
            <el-select
              v-model="searchForm.flowType"
              placeholder="流水类型"
              clearable
            >
              <el-option label="收入" value="1" />
              <el-option label="支出" value="2" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-select
              v-model="searchForm.status"
              placeholder="流水状态"
              clearable
            >
              <el-option label="待处理" value="0" />
              <el-option label="已完成" value="1" />
              <el-option label="失败" value="2" />
              <el-option label="取消" value="3" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <div class="filter-buttons">
              <el-button type="primary" @click="handleSearch" icon="Search">搜索</el-button>
              <el-button @click="handleReset">重置</el-button>
            </div>
          </el-col>
        </el-row>
      </div>
      
      <!-- 数据表格 -->
      <div class="table-container">
        <el-table
          v-loading="loading"
          :data="flowList"
          style="width: 100%"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="flowNo" label="流水编号" />
          <el-table-column prop="amount" label="金额" />
          <el-table-column prop="flowType" label="流水类型">
            <template #default="{ row }">
              {{ row.flowType === 1 ? '收入' : '支出' }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)">{{ getStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" />
          <el-table-column prop="remark" label="备注" />
          <el-table-column fixed="right" label="操作" width="100">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleViewDetail(row)">查看</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 分页区域 -->
      <div class="pagination-container">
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
      
      <!-- 详情对话框 -->
      <el-dialog
        v-model="detailDialogVisible"
        title="流水详情"
        width="600px"
      >
        <el-descriptions :column="1" border>
          <el-descriptions-item label="流水编号">{{ currentFlow.flowNo }}</el-descriptions-item>
          <el-descriptions-item label="金额">{{ currentFlow.amount }}</el-descriptions-item>
          <el-descriptions-item label="流水类型">{{ currentFlow.flowType === 1 ? '收入' : '支出' }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ getStatusText(currentFlow.status) }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentFlow.createTime }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentFlow.remark }}</el-descriptions-item>
        </el-descriptions>
        <template #footer>
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'FundFlowDetail',
  setup() {
    const loading = ref(false)
    const flowList = ref([])
    const searchForm = reactive({
      flowNo: '',
      flowType: '',
      status: ''
    })
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    const detailDialogVisible = ref(false)
    const currentFlow = reactive({})
    
    // 模拟数据
    const mockData = [
      {
        id: 1,
        flowNo: 'LS202401010001',
        amount: 10000.00,
        flowType: 1,
        status: 1,
        createTime: '2024-01-01 10:00:00',
        remark: '企业充值'
      },
      {
        id: 2,
        flowNo: 'LS202401020002',
        amount: 5000.00,
        flowType: 2,
        status: 1,
        createTime: '2024-01-02 14:00:00',
        remark: '任务结算'
      },
      {
        id: 3,
        flowNo: 'LS202401030003',
        amount: 8000.00,
        flowType: 1,
        status: 1,
        createTime: '2024-01-03 09:30:00',
        remark: '企业充值'
      }
    ]
    
    // 获取状态文本
    const getStatusText = (status) => {
      const statusMap = {
        0: '待处理',
        1: '已完成',
        2: '失败',
        3: '取消'
      }
      return statusMap[status] || '未知'
    }
    
    // 获取状态标签类型
    const getStatusTagType = (status) => {
      const typeMap = {
        0: 'info',
        1: 'success',
        2: 'danger',
        3: 'warning'
      }
      return typeMap[status] || 'default'
    }
    
    // 加载数据
    const loadData = () => {
      loading.value = true
      // 模拟API请求
      setTimeout(() => {
        let filteredData = [...mockData]
        
        // 应用筛选条件
        if (searchForm.flowNo) {
          filteredData = filteredData.filter(item => item.flowNo.includes(searchForm.flowNo))
        }
        if (searchForm.flowType) {
          filteredData = filteredData.filter(item => item.flowType === searchForm.flowType)
        }
        if (searchForm.status) {
          filteredData = filteredData.filter(item => item.status === searchForm.status)
        }
        
        // 分页处理
        const start = (pagination.currentPage - 1) * pagination.pageSize
        const end = start + pagination.pageSize
        flowList.value = filteredData.slice(start, end)
        pagination.total = filteredData.length
        
        loading.value = false
      }, 500)
    }
    
    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      loadData()
    }
    
    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        flowNo: '',
        flowType: '',
        status: ''
      })
      pagination.currentPage = 1
      loadData()
    }
    
    // 分页大小变化
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      loadData()
    }
    
    // 当前页码变化
    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      loadData()
    }
    
    // 选择变化
    const handleSelectionChange = (selection) => {
      console.log('选中的记录:', selection)
    }
    
    // 查看详情
    const handleViewDetail = (row) => {
      Object.assign(currentFlow, row)
      detailDialogVisible.value = true
    }
    
    onMounted(() => {
      loadData()
    })
    
    return {
      loading,
      flowList,
      searchForm,
      pagination,
      detailDialogVisible,
      currentFlow,
      getStatusText,
      getStatusTagType,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      handleViewDetail
    }
  }
}
</script>

<style scoped>
.fund-flow-detail {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-filter {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.filter-buttons {
  display: flex;
  gap: 10px;
}

.table-container {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
}
</style>

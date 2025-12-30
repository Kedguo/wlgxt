<template>
  <div class="contract">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>合同管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增合同
          </el-button>
        </div>
      </template>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :lg="6">
            <el-input
              v-model="searchForm.contractName"
              placeholder="合同名称"
              prefix-icon="Search"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-select
              v-model="searchForm.contractType"
              placeholder="合同类型"
              clearable
            >
              <el-option label="灵活用工确认单" value="1" />
              <el-option label="自动生成合同" value="2" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-select
              v-model="searchForm.status"
              placeholder="合同状态"
              clearable
            >
              <el-option label="待确认" value="0" />
              <el-option label="已确认" value="1" />
              <el-option label="已完成" value="2" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <div class="filter-buttons">
              <el-button type="primary" @click="handleSearch">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
              <el-button @click="handleReset">
                <el-icon><RefreshRight /></el-icon>
                重置
              </el-button>
            </div>
          </el-col>
        </el-row>
      </div>
      
      <!-- 数据表格 -->
      <div class="table-container">
        <el-table
          :data="contractList"
          stripe
          style="width: 100%"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="contractName" label="合同名称" min-width="180" />
          <el-table-column prop="contractType" label="合同类型" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.contractType === 1 ? 'success' : 'info'">
                {{ scope.row.contractType === 1 ? '灵活用工确认单' : '自动生成合同' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="enterpriseName" label="企业名称" min-width="180" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusName(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                <el-icon><View /></el-icon>
                查看
              </el-button>
              <el-button type="success" size="small" @click="handleExport(scope.row)">
                <el-icon><Download /></el-icon>
                导出
              </el-button>
              <el-button 
                v-if="scope.row.status === 0" 
                type="warning" 
                size="small" 
                @click="handleConfirm(scope.row)"
              >
                <el-icon><Check /></el-icon>
                确认
              </el-button>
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
    </el-card>
    
    <!-- 合同详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
    >
      <el-form
        :model="form"
        label-width="120px"
        :rules="rules"
        ref="formRef"
      >
        <el-form-item label="合同名称" prop="contractName">
          <el-input v-model="form.contractName" placeholder="请输入合同名称" />
        </el-form-item>
        <el-form-item label="合同类型" prop="contractType">
          <el-radio-group v-model="form.contractType">
            <el-radio label="1">灵活用工确认单</el-radio>
            <el-radio label="2">自动生成合同</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="合同内容" prop="contractContent">
          <el-input v-model="form.contractContent" placeholder="请输入合同内容" type="textarea" rows="10" />
        </el-form-item>
        <el-form-item label="合同状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="0">待确认</el-radio>
            <el-radio label="1">已确认</el-radio>
            <el-radio label="2">已完成</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="企业ID" prop="enterpriseId">
          <el-input v-model="form.enterpriseId" placeholder="请输入企业ID" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { Search, Plus, RefreshRight, View, Edit, Delete, Upload, Download, Check } from '@element-plus/icons-vue'
import axios from '../utils/axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Contract',
  components: {
    Search,
    Plus,
    RefreshRight,
    View,
    Edit,
    Delete,
    Upload,
    Download,
    Check
  },
  setup() {
    const searchForm = reactive({
      contractName: '',
      contractType: '',
      status: ''
    })

    const contractList = ref([])
    const selectedContracts = ref([])
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    const dialogVisible = ref(false)
    const dialogTitle = ref('新增合同')
    const formRef = ref(null)
    const form = reactive({
      id: null,
      contractName: '',
      contractType: '1',
      contractContent: '',
      status: '0',
      enterpriseId: '',
      fileUrl: '',
      finalFileUrl: ''
    })

    const rules = reactive({
      contractName: [{ required: true, message: '请输入合同名称', trigger: 'blur' }],
      contractType: [{ required: true, message: '请选择合同类型', trigger: 'change' }],
      contractContent: [{ required: true, message: '请输入合同内容', trigger: 'blur' }],
      enterpriseId: [{ required: true, message: '请输入企业ID', trigger: 'blur' }]
    })

    // 模拟数据
    const mockContractList = [
      {
        id: 1,
        contractName: '灵活用工确认单 - 科技有限公司',
        contractType: 1,
        enterpriseName: '科技有限公司',
        status: 0,
        createTime: '2024-01-15 10:30:00'
      },
      {
        id: 2,
        contractName: '自动生成合同 - 科技有限公司',
        contractType: 2,
        enterpriseName: '科技有限公司',
        status: 0,
        createTime: '2024-01-15 10:30:00'
      },
      {
        id: 3,
        contractName: '灵活用工确认单 - 贸易有限公司',
        contractType: 1,
        enterpriseName: '贸易有限公司',
        status: 1,
        createTime: '2024-01-16 14:20:00'
      }
    ]

    // 获取合同列表
    const getContractList = async () => {
      try {
        // 实际项目中调用API
        // const response = await axios.get('/contract/page', {
        //   params: {
        //     pageNum: pagination.currentPage,
        //     pageSize: pagination.pageSize,
        //     ...searchForm
        //   }
        // })
        // contractList.value = response.data.records
        // pagination.total = response.data.total
        
        // 模拟数据
        contractList.value = mockContractList
        pagination.total = mockContractList.length
      } catch (error) {
        console.error('获取合同列表失败:', error)
      }
    }

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      getContractList()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        contractName: '',
        contractType: '',
        status: ''
      })
      pagination.currentPage = 1
      getContractList()
    }

    // 分页大小变化
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      getContractList()
    }

    // 当前页码变化
    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      getContractList()
    }

    // 选择变化
    const handleSelectionChange = (selection) => {
      selectedContracts.value = selection
    }

    // 新增合同
    const handleAdd = () => {
      dialogTitle.value = '新增合同'
      Object.assign(form, {
        id: null,
        contractName: '',
        contractType: '1',
        contractContent: '',
        status: '0',
        enterpriseId: '',
        fileUrl: '',
        finalFileUrl: ''
      })
      dialogVisible.value = true
    }

    // 查看合同
    const handleView = (row) => {
      dialogTitle.value = '查看合同'
      Object.assign(form, row)
      dialogVisible.value = true
    }

    // 导出合同
    const handleExport = async (row) => {
      try {
        // 实际项目中调用API
        // const response = await axios.get(`/contract/export/${row.id}`, {
        //   responseType: 'blob'
        // })
        // const url = window.URL.createObjectURL(new Blob([response.data]))
        // const link = document.createElement('a')
        // link.href = url
        // link.setAttribute('download', `${row.contractName}.pdf`)
        // document.body.appendChild(link)
        // link.click()
        // link.remove()
        ElMessage.success('导出成功')
      } catch (error) {
        console.error('导出合同失败:', error)
        ElMessage.error('导出失败')
      }
    }

    // 确认合同
    const handleConfirm = async (row) => {
      try {
        await ElMessageBox.confirm('确定要确认该合同吗？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        // 实际项目中调用API
        // await axios.put(`/contract/confirm/${row.id}`)
        ElMessage.success('确认成功')
        getContractList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('确认合同失败:', error)
          ElMessage.error('确认失败')
        }
      }
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      try {
        await formRef.value.validate()
        
        // 实际项目中调用API
        if (form.id) {
          // 更新合同
          // await axios.put('/contract', form)
          ElMessage.success('更新成功')
        } else {
          // 新增合同
          // await axios.post('/contract', form)
          ElMessage.success('新增成功')
        }
        
        dialogVisible.value = false
        getContractList()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败')
      }
    }
    
    // 根据状态值获取状态名称
    const getStatusName = (status) => {
      switch (status) {
        case 0: return '待确认'
        case 1: return '已确认'
        case 2: return '已完成'
        default: return '未知状态'
      }
    }
    
    // 根据状态值获取标签类型
    const getStatusType = (status) => {
      switch (status) {
        case 0: return 'warning'
        case 1: return 'success'
        case 2: return 'info'
        default: return ''
      }
    }

    onMounted(() => {
      getContractList()
    })

    return {
      searchForm,
      contractList,
      selectedContracts,
      pagination,
      dialogVisible,
      dialogTitle,
      formRef,
      form,
      rules,
      getStatusName,
      getStatusType,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      handleAdd,
      handleView,
      handleExport,
      handleConfirm,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.contract {
  padding: 0;
}

.search-filter {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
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
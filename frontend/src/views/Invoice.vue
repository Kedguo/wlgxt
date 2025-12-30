<template>
  <div class="invoice">
    <!-- 子路由视图 -->
    <router-view v-if="$route.path.includes('/invoice/info') || $route.path.includes('/invoice/issue')" />
    <!-- 父路由内容 -->
    <template v-else>
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>发票管理</span>
        </div>
      </template>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :lg="6">
            <el-input
              v-model="searchForm.invoiceNo"
              placeholder="结算单号"
              prefix-icon="Document"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-select
              v-model="searchForm.companyId"
              placeholder="企业名称"
              clearable
            >
              <el-option
                v-for="company in companyOptions"
                :key="company.id"
                :label="company.companyName"
                :value="company.id"
              />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-select
              v-model="searchForm.invoiceType"
              placeholder="发票类型"
              clearable
            >
              <el-option label="专票" value="1" />
              <el-option label="普票" value="2" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-select
              v-model="searchForm.status"
              placeholder="发票状态"
              clearable
            >
              <el-option label="未开" value="0" />
              <el-option label="已开" value="1" />
              <el-option label="已作废" value="2" />
              <el-option label="已红冲" value="3" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-date-picker
              v-model="searchForm.invoiceDate"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 100%"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <div class="filter-buttons">
              <el-button type="primary" @click="handleSearch">
                <el-icon><search /></el-icon>
                搜索
              </el-button>
              <el-button @click="handleReset">
                <el-icon><refresh-right /></el-icon>
                重置
              </el-button>
            </div>
          </el-col>
        </el-row>
      </div>
      
      <!-- 数据表格 -->
      <div class="table-container">
        <el-table
          :data="invoiceList"
          stripe
          style="width: 100%"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="invoiceNo" label="结算单号" min-width="180">
            <template #default="scope">
              {{ scope.row.settlementNo || scope.row.invoiceNo }}
            </template>
          </el-table-column>
          <el-table-column prop="companyName" label="企业名称" min-width="180" />
          <el-table-column prop="invoiceType" label="发票类型" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.invoiceType === 1 ? 'success' : 'warning'">
                {{ scope.row.invoiceType === 1 ? '专票' : '普票' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="invoiceCategory" label="开票类目" min-width="150" />
          <el-table-column prop="invoiceAmount" label="发票金额" width="120">
            <template #default="scope">
              {{ scope.row.invoiceAmount.toFixed(2) }} 元
            </template>
          </el-table-column>
          <el-table-column prop="taxRate" label="税率" width="100">
            <template #default="scope">
              {{ (scope.row.taxRate * 100).toFixed(0) }}%
            </template>
          </el-table-column>
          <el-table-column prop="taxAmount" label="税额" width="120">
            <template #default="scope">
              {{ scope.row.taxAmount.toFixed(2) }} 元
            </template>
          </el-table-column>
          <el-table-column prop="invoiceDate" label="开票日期" width="180" />
          <el-table-column prop="status" label="发票状态" width="120">
            <template #default="scope">
              <el-tag :type="getStatusColor(scope.row.status)">
                {{ getStatusName(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="300" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handlePreview(scope.row)" style="margin-right: 5px;">
                <el-icon><View /></el-icon>
                预览
              </el-button>
              <el-button type="primary" size="small" @click="handleDownload(scope.row)" style="margin-right: 5px;">
                <el-icon><Download /></el-icon>
                下载
              </el-button>
              <el-button type="primary" size="small" @click="handleUpload(scope.row)" style="margin-right: 5px;">
                <el-icon><Upload /></el-icon>
                上传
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
    
    <!-- 发票详情对话框 -->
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
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发票号码" prop="invoiceNo">
              <el-input v-model="form.invoiceNo" placeholder="自动生成" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="企业名称" prop="companyId">
              <el-select v-model="form.companyId" placeholder="请选择企业名称">
                <el-option
                  v-for="company in companyOptions"
                  :key="company.id"
                  :label="company.companyName"
                  :value="company.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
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
            <el-form-item label="发票状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择发票状态">
                <el-option label="未开" value="0" />
                <el-option label="已开" value="1" />
                <el-option label="已作废" value="2" />
                <el-option label="已红冲" value="3" />
              </el-select>
            </el-form-item>
          </el-col>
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
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            placeholder="请输入备注"
            type="textarea"
            rows="3"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 发票上传对话框 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传发票"
      width="600px"
    >
      <!-- 结算单号关联提示 -->
      <div v-if="uploadForm.currentSettlementNo" class="association-tip" style="margin-bottom: 15px; padding: 10px; background-color: #ecf5ff; border-radius: 4px; border-left: 4px solid #409eff;">
        <div style="margin-bottom: 5px;"><strong>当前关联结算单号：</strong>{{ uploadForm.currentSettlementNo }}</div>
        <div v-if="uploadForm.currentInvoiceNo"><strong>原始发票号码：</strong>{{ uploadForm.currentInvoiceNo }}</div>
      </div>
      <el-form
        :model="uploadForm"
        label-width="120px"
        :rules="uploadRules"
        ref="uploadFormRef"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="企业名称" prop="companyId">
              <el-select v-model="uploadForm.companyId" placeholder="请选择企业名称">
                <el-option
                  v-for="company in companyOptions"
                  :key="company.id"
                  :label="company.companyName"
                  :value="company.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="结算单号" prop="settlementId">
              <el-input 
                v-model="uploadForm.settlementId" 
                placeholder="请输入结算单号"
                :disabled="!!uploadForm.currentSettlementNo"
                tooltip="已关联结算单号的情况下不可修改"
              ></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="发票文件" prop="file">
              <el-upload
                v-model:file-list="fileList"
                class="upload-demo"
                action="#"
                :auto-upload="false"
                :on-change="handleFileChange"
                :before-upload="beforeUpload"
                accept=".pdf,.jpg,.jpeg,.png"
              >
                <el-button type="primary">选择文件</el-button>
                <template #tip>
                  <div class="el-upload__tip">
                    请上传PDF或图片格式的发票文件
                  </div>
                </template>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="uploadDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleUploadSubmit">确定上传</el-button>
        </span>
      </template>
    </el-dialog>
    </template>
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch } from 'vue'
import { Document, Plus, RefreshRight, View, Edit, Delete, Download, Upload } from '@element-plus/icons-vue'
import axios from '../utils/axios'
import { ElMessage } from 'element-plus'

export default {
  name: 'Invoice',
  components: {
    Document,
    Plus,
    RefreshRight,
    View,
    Edit,
    Delete,
    Download,
    Upload
  },
  setup() {
    const searchForm = reactive({
      invoiceNo: '',
      companyId: '',
      invoiceType: '',
      status: '',
      invoiceDate: []
    })

    const invoiceList = ref([])
    const selectedInvoices = ref([])
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    const dialogVisible = ref(false)
    const dialogTitle = ref('新增发票')
    const formRef = ref(null)
    const form = reactive({
      id: null,
      invoiceNo: '',
      companyId: '',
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

    const rules = reactive({
      companyId: [{ required: true, message: '请选择企业名称', trigger: 'change' }],
      invoiceType: [{ required: true, message: '请选择发票类型', trigger: 'change' }],
      invoiceCategory: [{ required: true, message: '请选择开票类目', trigger: 'change' }],
      invoiceAmount: [{ required: true, message: '请输入发票金额', trigger: 'blur' }],
      taxRate: [{ required: true, message: '请选择税率', trigger: 'change' }],
      invoiceDate: [{ required: true, message: '请选择开票日期', trigger: 'change' }]
    })

    // 上传相关变量
    const uploadDialogVisible = ref(false)
    const uploadFormRef = ref(null)
    const uploadForm = reactive({
      companyId: '',
      settlementId: '',
      file: null
    })
    const fileList = ref([])
    const uploadRules = reactive({
      companyId: [{ required: true, message: '请选择企业名称', trigger: 'change' }],
      settlementId: [{ required: true, message: '请选择结算单号', trigger: 'change' }]
    })

    // 企业选项（模拟数据）
    const companyOptions = ref([
      { id: 1, companyName: '科技有限公司' },
      { id: 2, companyName: '贸易有限公司' }
    ])

    // 开票类目选项（模拟数据）
    const invoiceCategoryOptions = ref([
      { value: '技术服务费', label: '技术服务费' },
      { value: '咨询服务费', label: '咨询服务费' },
      { value: '劳务服务费', label: '劳务服务费' },
      { value: '信息服务费', label: '信息服务费' }
    ])

    // 结算单选项（模拟数据）
    const settlementOptions = ref([
      { id: 1, settlementNo: 'JS202401150001' },
      { id: 2, settlementNo: 'JS202401160001' }
    ])

    // 模拟数据
    const mockInvoiceList = [
      {
        id: 1,
        invoiceNo: 'FP202401150001',
        settlementNo: 'JS202401150001',
        companyId: 1,
        companyName: '科技有限公司',
        invoiceType: 1,
        invoiceCategory: '技术服务费',
        invoiceAmount: 50100,
        taxRate: 0.03,
        taxAmount: 1503,
        invoiceDate: '2024-01-15',
        status: 1,
        settlementId: 1,
        createTime: '2024-01-15 10:30:00'
      },
      {
        id: 2,
        invoiceNo: 'FP202401160001',
        settlementNo: 'JS202401160001',
        companyId: 2,
        companyName: '贸易有限公司',
        invoiceType: 2,
        invoiceCategory: '劳务服务费',
        invoiceAmount: 100,
        taxRate: 0.03,
        taxAmount: 3,
        invoiceDate: '2024-01-16',
        status: 1,
        settlementId: 2,
        createTime: '2024-01-16 14:20:00'
      }
    ]

    // 监听发票金额和税率变化，自动计算税额
    watch([() => form.invoiceAmount, () => form.taxRate], ([newAmount, newRate]) => {
      if (newAmount && newRate) {
        form.taxAmount = newAmount * parseFloat(newRate)
      }
    })

    // 获取发票列表
    const getInvoiceList = async () => {
      try {
        // 实际项目中调用API
        // const response = await axios.get('/invoice/page', {
        //   params: {
        //     pageNum: pagination.currentPage,
        //     pageSize: pagination.pageSize,
        //     ...searchForm
        //   }
        // })
        // invoiceList.value = response.data.records
        // pagination.total = response.data.total
        
        // 模拟数据
        invoiceList.value = mockInvoiceList
        pagination.total = mockInvoiceList.length
      } catch (error) {
        console.error('获取发票列表失败:', error)
      }
    }

    // 获取状态名称
    const getStatusName = (status) => {
      const statusMap = {
        0: '未开',
        1: '已开',
        2: '已作废',
        3: '已红冲'
      }
      return statusMap[status] || ''
    }

    // 获取状态颜色
    const getStatusColor = (status) => {
      const colorMap = {
        0: 'info',
        1: 'success',
        2: 'danger',
        3: 'warning'
      }
      return colorMap[status] || 'default'
    }

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      getInvoiceList()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        invoiceNo: '',
        companyId: '',
        invoiceType: '',
        status: '',
        invoiceDate: []
      })
      pagination.currentPage = 1
      getInvoiceList()
    }

    // 分页大小变化
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      getInvoiceList()
    }

    // 当前页码变化
    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      getInvoiceList()
    }

    // 选择变化
    const handleSelectionChange = (selection) => {
      selectedInvoices.value = selection
    }

    // 新增发票
    const handleAdd = () => {
      dialogTitle.value = '新增发票'
      Object.assign(form, {
        id: null,
        invoiceNo: '',
        companyId: '',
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
      dialogVisible.value = true
    }

    // 查看发票
    const handleView = (row) => {
      dialogTitle.value = '查看发票'
      Object.assign(form, row)
      dialogVisible.value = true
    }

    // 编辑发票
    const handleEdit = (row) => {
      dialogTitle.value = '编辑发票'
      Object.assign(form, row)
      dialogVisible.value = true
    }

    // 删除发票
    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm('确定要删除该发票吗？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        // 实际项目中调用API
        // await axios.delete(`/invoice/${row.id}`)
        ElMessage.success('删除成功')
        getInvoiceList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除发票失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    // 生成发票
    const handleGenerate = async (row) => {
      try {
        // 实际项目中调用API
        // await axios.post(`/invoice/generate/${row.id}`)
        ElMessage.success('发票生成成功')
        getInvoiceList()
      } catch (error) {
        console.error('生成发票失败:', error)
        ElMessage.error('生成失败')
      }
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      try {
        await formRef.value.validate()
        
        // 实际项目中调用API
        if (form.id) {
          // 更新发票
          // await axios.put('/invoice', form)
          ElMessage.success('更新成功')
        } else {
          // 新增发票
          // await axios.post('/invoice', form)
          ElMessage.success('新增成功')
        }
        
        dialogVisible.value = false
        getInvoiceList()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败')
      }
    }

    onMounted(() => {
      getInvoiceList()
    })

    // 预览发票
    const handlePreview = (row) => {
      ElMessage.info(`预览发票：${row.invoiceNo}`)
      // 实际项目中这里应该调用预览API或打开预览窗口
    }

    // 下载发票
    const handleDownload = (row) => {
      ElMessage.info(`下载发票：${row.invoiceNo}`)
      // 实际项目中这里应该调用下载API
    }

    // 打开上传对话框
    const handleUpload = (row) => {
      // 重置上传表单
      Object.assign(uploadForm, {
        companyId: row?.companyId || '',
        settlementId: row?.settlementId || '',
        file: null,
        // 存储当前行的额外信息用于显示
        currentSettlementNo: row?.settlementNo || '',
        currentInvoiceNo: row?.invoiceNo || ''
      })
      fileList.value = []
      uploadDialogVisible.value = true
    }

    // 文件选择变化处理
    const handleFileChange = (file, fileList) => {
      uploadForm.file = file.raw
    }

    // 上传前验证
    const beforeUpload = (file) => {
      const isPDF = file.type === 'application/pdf'
      const isImage = ['image/jpeg', 'image/jpg', 'image/png'].includes(file.type)
      const isValidType = isPDF || isImage
      
      if (!isValidType) {
        ElMessage.error('只能上传PDF或图片格式的文件！')
        return false
      }
      
      const isLt5M = file.size / 1024 / 1024 < 5
      if (!isLt5M) {
        ElMessage.error('文件大小不能超过5MB！')
        return false
      }
      
      return true
    }

    // 提交上传
    const handleUploadSubmit = async () => {
      if (!uploadFormRef.value) return
      
      try {
        await uploadFormRef.value.validate()
        
        if (!uploadForm.file) {
          ElMessage.error('请选择要上传的文件')
          return
        }
        
        // 实际项目中这里应该调用上传API
        const formData = new FormData()
        formData.append('companyId', uploadForm.companyId)
        // 如果有关联的结算单号，优先使用关联的
        const settlementNo = uploadForm.currentSettlementNo || uploadForm.settlementId
        formData.append('settlementId', settlementNo)
        formData.append('file', uploadForm.file)
        // await axios.post('/invoice/upload', formData, {
        //   headers: {
        //     'Content-Type': 'multipart/form-data'
        //   }
        // })
        
        ElMessage.success(`发票上传成功，已关联结算单号：${settlementNo}`)
        uploadDialogVisible.value = false
        getInvoiceList()
      } catch (error) {
        console.error('上传失败:', error)
        ElMessage.error('上传失败')
      }
    }

    return {
      searchForm,
      invoiceList,
      selectedInvoices,
      pagination,
      dialogVisible,
      dialogTitle,
      formRef,
      form,
      rules,
      companyOptions,
      invoiceCategoryOptions,
      settlementOptions,
      getStatusName,
      getStatusColor,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      handleAdd,
      handlePreview,
      handleDownload,
      handleSubmit,
      // 上传相关
      uploadDialogVisible,
      uploadFormRef,
      uploadForm,
      fileList,
      uploadRules,
      handleUpload,
      handleFileChange,
      beforeUpload,
      handleUploadSubmit
    }
  }
}
</script>

<style scoped>
.invoice {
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

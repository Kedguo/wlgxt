<template>
  <div class="delivery-storage">
    <h2>交付物存储管理</h2>
    <el-card>
      <div class="filter-bar">
        <div class="left-actions">
          <el-button type="primary" @click="handleUpload" size="default">
            <el-icon><Plus /></el-icon>上传交付物
          </el-button>
        </div>
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="交付物名称" size="large">
            <el-input v-model="searchForm.fileName" placeholder="请输入交付物名称" clearable size="large"></el-input>
          </el-form-item>
          <el-form-item label="关联任务" size="large">
            <el-input v-model="searchForm.taskName" placeholder="请输入关联任务名称" clearable size="large"></el-input>
          </el-form-item>
          <el-form-item label="企业名称" size="large">
            <el-input v-model="searchForm.enterpriseName" placeholder="请输入企业名称" clearable size="large"></el-input>
          </el-form-item>
          <el-form-item label="灵工姓名" size="large">
            <el-input v-model="searchForm.freelancerName" placeholder="请输入灵工姓名" clearable size="large"></el-input>
          </el-form-item>
          <el-form-item label="文件类型" size="large">
            <el-select v-model="searchForm.fileType" placeholder="请选择文件类型" clearable size="large">
              <el-option label="PDF" value="pdf"></el-option>
              <el-option label="Word" value="word"></el-option>
              <el-option label="Excel" value="excel"></el-option>
              <el-option label="图片" value="image"></el-option>
              <el-option label="视频" value="video"></el-option>
              <el-option label="压缩包" value="archive"></el-option>
              <el-option label="其他" value="other"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item size="large">
            <el-button-group>
              <el-button type="primary" @click="handleSearch" size="large">查询</el-button>
              <el-button @click="handleReset" size="large">重置</el-button>
            </el-button-group>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="deliveryList" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="fileName" label="交付物名称"></el-table-column>
        <el-table-column prop="fileType" label="文件类型" width="120">
          <template #default="scope">
            <el-tag>{{ getFileTypeLabel(scope.row.fileType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fileSize" label="文件大小" width="120">
          <template #default="scope">
            {{ formatFileSize(scope.row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="taskName" label="关联任务"></el-table-column>
        <el-table-column prop="enterpriseName" label="所属企业" width="180"></el-table-column>
        <el-table-column prop="freelancerName" label="灵工姓名" width="120"></el-table-column>
        <el-table-column prop="uploaderName" label="上传人" width="120"></el-table-column>
        <el-table-column prop="uploadTime" label="上传时间" width="180"></el-table-column>
        <el-table-column prop="version" label="版本" width="80"></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button-group>
              <el-button
                type="primary"
                size="small"
                @click="handleView(scope.row)"
              >
                <el-icon><View /></el-icon>查看
              </el-button>
              <el-button
                size="small"
                @click="handleDownload(scope.row)"
              >
                <el-icon><Download /></el-icon>下载
              </el-button>
              <el-button
                type="danger"
                size="small"
                @click="handleDelete(scope.row)"
              >
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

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

    <!-- 上传交付物对话框 -->
    <el-dialog
      title="上传交付物"
      v-model="uploadDialogVisible"
      width="600px"
    >
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="交付物名称">
          <el-input v-model="uploadForm.fileName" placeholder="请输入交付物名称"></el-input>
        </el-form-item>
        <el-form-item label="选择文件">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :on-change="handleFileChange"
            :file-list="fileList"
            accept=".pdf,.doc,.docx,.xls,.xlsx,.jpg,.jpeg,.png,.gif,.mp4,.avi,.zip,.rar"
          >
            <el-button slot="trigger">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持PDF、Word、Excel、图片、视频、压缩包等格式</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="关联任务">
          <el-select v-model="uploadForm.taskId" placeholder="请选择关联任务" filterable>
            <el-option
              v-for="task in taskOptions"
              :key="task.id"
              :label="task.taskName"
              :value="task.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="所属企业">
          <el-select v-model="uploadForm.enterpriseId" placeholder="请选择所属企业" filterable>
            <el-option
              v-for="enterprise in enterpriseOptions"
              :key="enterprise.id"
              :label="enterprise.name"
              :value="enterprise.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="灵工姓名">
          <el-select v-model="uploadForm.freelancerId" placeholder="请选择灵工姓名" filterable>
            <el-option
              v-for="freelancer in freelancerOptions"
              :key="freelancer.id"
              :label="freelancer.name"
              :value="freelancer.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="uploadForm.description" type="textarea" placeholder="请输入交付物描述" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="uploadDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmUpload">确认上传</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download, View, Delete } from '@element-plus/icons-vue'
import axios from '../utils/axios'

// 搜索表单
const searchForm = ref({
  fileName: '',
  taskName: '',
  enterpriseName: '',
  freelancerName: '',
  fileType: ''
})

// 交付物列表数据
const deliveryList = ref([])

// 分页数据
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 上传对话框
const uploadDialogVisible = ref(false)
const uploadRef = ref(null)
const fileList = ref([])

// 上传表单
const uploadForm = ref({
  fileName: '',
  fileId: '',
  taskId: '',
  enterpriseId: '',
  freelancerId: '',
  description: ''
})

// 关联任务选项
const taskOptions = ref([])

// 企业选项
const enterpriseOptions = ref([])

// 灵工选项
const freelancerOptions = ref([])

// 模拟数据
const mockDeliveryList = [
  {
    id: 1,
    fileName: '项目需求文档.pdf',
    fileType: 'pdf',
    fileSize: 1024000,
    taskName: '网站开发任务',
    taskId: 1,
    enterpriseName: '科技有限公司',
    freelancerName: '李四',
    uploaderName: '张经理',
    uploadTime: '2024-01-15 10:30:00',
    version: 1,
    fileKey: 'project-requirements.pdf'
  },
  {
    id: 2,
    fileName: '设计稿.zip',
    fileType: 'archive',
    fileSize: 5242880,
    taskName: '平面设计任务',
    taskId: 3,
    enterpriseName: '科技有限公司',
    freelancerName: '王五',
    uploaderName: '李设计师',
    uploadTime: '2024-01-16 14:20:00',
    version: 2,
    fileKey: 'design-files.zip'
  },
  {
    id: 3,
    fileName: '数据分析报告.xlsx',
    fileType: 'excel',
    fileSize: 2048000,
    taskName: '数据录入任务',
    taskId: 2,
    enterpriseName: '贸易有限公司',
    freelancerName: '赵六',
    uploaderName: '王分析师',
    uploadTime: '2024-01-17 09:15:00',
    version: 1,
    fileKey: 'data-analysis.xlsx'
  }
]

// 获取交付物列表
const getDeliveryList = () => {
  // 实际项目中调用API
  // const res = await axios.get('/delivery/list', {
  //   params: {
  //     page: pagination.currentPage,
  //     pageSize: pagination.pageSize,
  //     ...searchForm.value
  //   }
  // })
  // deliveryList.value = res.data.records
  // pagination.total = res.data.total
  
  // 模拟数据
  deliveryList.value = mockDeliveryList
  pagination.total = mockDeliveryList.length
}

// 获取关联任务列表
const getTaskOptions = () => {
  // 实际项目中调用API
  // const res = await axios.get('/task/list', {
  //   params: { status: 0 } // 仅显示待认领或进行中的任务
  // })
  // taskOptions.value = res.data.records
  
  // 模拟数据
  taskOptions.value = [
    { id: 1, taskName: '网站开发任务' },
    { id: 2, taskName: '数据录入任务' },
    { id: 3, taskName: '平面设计任务' }
  ]
}

// 获取企业列表
const getEnterpriseOptions = () => {
  // 实际项目中调用API
  // const res = await axios.get('/enterprise/list')
  // enterpriseOptions.value = res.data.records
  
  // 模拟数据
  enterpriseOptions.value = [
    { id: 1, name: '科技有限公司' },
    { id: 2, name: '贸易有限公司' }
  ]
}

// 获取灵工列表
const getFreelancerOptions = () => {
  // 实际项目中调用API
  // const res = await axios.get('/freelancer/list')
  // freelancerOptions.value = res.data.records
  
  // 模拟数据
  freelancerOptions.value = [
    { id: 1, name: '李四' },
    { id: 2, name: '王五' },
    { id: 3, name: '赵六' }
  ]
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  getDeliveryList()
}

// 重置
const handleReset = () => {
  searchForm.value = {
    fileName: '',
    taskName: '',
    enterpriseName: '',
    freelancerName: '',
    fileType: ''
  }
  getDeliveryList()
}

// 分页处理
const handleSizeChange = (size) => {
  pagination.pageSize = size
  getDeliveryList()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  getDeliveryList()
}

// 上传交付物
const handleUpload = () => {
  uploadDialogVisible.value = true
  getTaskOptions()
  getEnterpriseOptions()
  getFreelancerOptions()
}

// 文件选择
const handleFileChange = (file) => {
  fileList.value = [file]
  if (!uploadForm.value.fileName) {
    uploadForm.value.fileName = file.name.replace(/\.[^/.]+$/, '')
  }
}

// 确认上传
const confirmUpload = async () => {
  if (fileList.value.length === 0) {
    ElMessage.warning('请选择文件')
    return
  }
  
  try {
    // 实际项目中调用上传API
    // const formData = new FormData()
    // formData.append('file', fileList.value[0].raw)
    // formData.append('fileName', uploadForm.value.fileName)
    // formData.append('taskId', uploadForm.value.taskId)
    // formData.append('description', uploadForm.value.description)
    // 
    // const res = await axios.post('/delivery/upload', formData, {
    //   headers: {
    //     'Content-Type': 'multipart/form-data'
    //   }
    // })
    
    // 模拟上传成功
    ElMessage.success('交付物上传成功')
    uploadDialogVisible.value = false
    resetUploadForm()
    getDeliveryList()
  } catch (error) {
    ElMessage.error('上传失败，请重试')
  }
}

// 重置上传表单
const resetUploadForm = () => {
  uploadForm.value = {
    fileName: '',
    fileId: '',
    taskId: '',
    enterpriseId: '',
    freelancerId: '',
    description: ''
  }
  fileList.value = []
}

// 下载交付物
const handleDownload = (row) => {
  try {
    // 实际项目中调用下载API
    // window.location.href = `/api/delivery/download?item_id=${row.id}`
    
    // 模拟下载
    ElMessage.success('开始下载交付物...')
  } catch (error) {
    ElMessage.error('下载失败，请重试')
  }
}

// 查看交付物
const handleView = (row) => {
  ElMessage.info('查看功能开发中...')
}

// 删除交付物
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该交付物吗？删除后不可恢复', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 实际项目中调用删除API
      // await axios.delete(`/delivery/${row.id}`)
      
      // 模拟删除
      ElMessage.success('交付物删除成功')
      getDeliveryList()
    } catch (error) {
      ElMessage.error('删除失败，请重试')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 文件类型标签
const getFileTypeLabel = (type) => {
  const typeMap = {
    'pdf': 'PDF',
    'word': 'Word',
    'excel': 'Excel',
    'image': '图片',
    'video': '视频',
    'archive': '压缩包',
    'other': '其他'
  }
  return typeMap[type] || type
}

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 初始化
onMounted(() => {
  getDeliveryList()
})

// 组件卸载时清理引用，防止DOM引用错误
onUnmounted(() => {
  if (uploadRef.value) {
    uploadRef.value = null
  }
  fileList.value = []
  uploadForm.value = {}
})
</script>

<style scoped>
.delivery-storage {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.delivery-storage h2 {
  margin-bottom: 20px;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
}

.delivery-storage .el-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: box-shadow 0.3s ease;
}

.delivery-storage .el-card:hover {
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
}

.filter-bar {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.left-actions {
  display: flex;
  gap: 12px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: center;
}

.search-form .el-form-item {
  margin-bottom: 0;
}

/* 表格样式优化 */
.delivery-storage .el-table {
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
}

.delivery-storage .el-table__header-wrapper th {
  background-color: #fafafa;
  font-weight: 600;
  color: #303133;
  height: 50px;
}

.delivery-storage .el-table__body-wrapper tr {
  transition: background-color 0.2s ease;
  height: 48px;
}

.delivery-storage .el-table__body-wrapper tr:hover {
  background-color: #f5f7fa;
}

/* 按钮组样式优化 */
.delivery-storage .el-button-group {
  display: flex;
  gap: 4px;
}

.delivery-storage .el-button-group .el-button {
  border-radius: 4px;
  transition: all 0.3s ease;
}

.delivery-storage .el-button-group .el-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

/* 分页样式优化 */
.pagination {
  margin-top: 20px;
  text-align: right;
  padding: 16px;
  background-color: #fff;
  border-radius: 0 0 8px 8px;
  border-top: 1px solid #ebeef5;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .delivery-storage {
    padding: 12px;
  }
  
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-form {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-form .el-form-item {
    width: 100%;
  }
  
  .search-form .el-input,
  .search-form .el-select {
    width: 100%;
  }
}

/* 上传对话框样式优化 */
.delivery-storage .el-dialog {
  border-radius: 8px;
  overflow: hidden;
}

.delivery-storage .el-dialog__header {
  background-color: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}

.dialog-footer {
  text-align: right;
  padding: 16px;
  border-top: 1px solid #ebeef5;
  background-color: #fafafa;
}
</style>
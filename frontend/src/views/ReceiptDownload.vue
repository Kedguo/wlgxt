<template>
  <div class="receipt-download">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>回执下载管理</span>
        </div>
      </template>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :lg="6">
            <el-input
              v-model="searchForm.receiptNo"
              placeholder="回执编号"
              prefix-icon="Document"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-select
              v-model="searchForm.receiptType"
              placeholder="回执类型"
              clearable
            >
              <el-option label="充值回执" value="10" />
              <el-option label="提现回执" value="20" />
              <el-option label="结算回执" value="30" />
              <el-option label="退款回执" value="40" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-select
              v-model="searchForm.relatedFlowNo"
              placeholder="关联流水编号"
              clearable
            >
              <!-- 这里可以动态加载关联的流水编号 -->
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-input
              v-model="searchForm.settlementNo"
              placeholder="结算单号"
              prefix-icon="Document"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-date-picker
              v-model="searchForm.createDate"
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
        <el-button type="success" @click="handleUpload">
          上传回执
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
          :data="receiptList"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="settlementNo" label="结算单号" min-width="200" />
          <el-table-column prop="receiptType" label="回执类型" width="120">
            <template #default="scope">
              {{ getReceiptTypeName(scope.row.receiptType) }}
            </template>
          </el-table-column>
          <el-table-column prop="relatedFlowNo" label="关联流水编号" min-width="200" />
          <el-table-column prop="amount" label="金额" width="120">
            <template #default="scope">
              <span class="amount">
                {{ scope.row.amount.toFixed(2) }} 元
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="receiptFileUrl" label="回执文件" width="150">
            <template #default="scope">
              <span v-if="scope.row.receiptFileUrl" class="file-exists">已上传</span>
              <span v-else class="file-not-exists">未上传</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handlePreview(scope.row)" :disabled="!scope.row.receiptFileUrl">
                <el-icon><view /></el-icon>
                预览
              </el-button>
              <el-button type="success" size="small" @click="handleDownload(scope.row)" :disabled="!scope.row.receiptFileUrl">
                <el-icon><download /></el-icon>
                下载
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
    
    <!-- 预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      title="回执预览"
      width="800px"
      destroy-on-close
    >
      <div v-if="previewReceipt && previewReceipt.receiptFileUrl" class="preview-content">
        <!-- 可以根据文件类型显示不同的预览方式 -->
        <div v-if="isPdfFile(previewReceipt.receiptFileUrl)" class="pdf-preview">
          <iframe :src="previewReceipt.receiptFileUrl" width="100%" height="500px" frameborder="0"></iframe>
        </div>
        <div v-else-if="isImageFile(previewReceipt.receiptFileUrl)" class="image-preview">
          <img :src="previewReceipt.receiptFileUrl" alt="回执图片" class="preview-image" />
        </div>
        <div v-else class="other-file">
          <el-alert
            title="无法预览此类型文件，请下载后查看"
            type="warning"
            show-icon
          />
          <el-button type="primary" @click="handleDownload(previewReceipt)" style="margin-top: 20px;">
            <el-icon><download /></el-icon>
            下载文件
          </el-button>
        </div>
      </div>
      <div v-else class="no-preview">
        <el-empty description="暂无回执文件" />
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="previewVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 上传回执对话框 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传回执"
      width="600px"
      destroy-on-close
    >
      <el-form
        :model="uploadForm"
        label-width="120px"
        :rules="uploadRules"
        ref="uploadFormRef"
      >
        <el-form-item label="结算单号" prop="settlementNo">
          <el-input
            v-model="uploadForm.settlementNo"
            placeholder="请输入结算单号"
            clearable
          />
        </el-form-item>
        <el-form-item label="回执类型" prop="receiptType">
          <el-select
            v-model="uploadForm.receiptType"
            placeholder="请选择回执类型"
            clearable
          >
            <el-option label="充值回执" value="10" />
            <el-option label="提现回执" value="20" />
            <el-option label="结算回执" value="30" />
            <el-option label="退款回执" value="40" />
          </el-select>
        </el-form-item>
        <el-form-item label="回执文件" prop="receiptFile">
          <el-upload
            class="upload-demo"
            :file-list="fileList"
            :on-change="handleFileChange"
            :before-upload="beforeUpload"
            :auto-upload="false"
            drag
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">拖拽文件到此处或 <em>点击上传</em></div>
            <template #tip>
              <div class="el-upload__tip">
                支持 PDF、图片格式 (JPG、PNG、GIF)，文件大小不超过 10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="uploadDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitUpload">确认上传</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { Document, RefreshRight, View, Download, UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from '../utils/axios'

export default {
  name: 'ReceiptDownload',
  components: {
    Document,
    RefreshRight,
    View,
    Download
  },
  setup() {
    const searchForm = reactive({
      receiptNo: '',
      receiptType: '',
      relatedFlowNo: '',
      settlementNo: '',
      createDate: []
    })

    const receiptList = ref([])
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    const previewVisible = ref(false)
    const previewReceipt = ref({})
    const uploadDialogVisible = ref(false)
    const uploadFormRef = ref(null)
    const fileList = ref([])
    const uploadForm = reactive({
      settlementNo: '',
      receiptType: '',
      receiptFile: null
    })
    const uploadRules = {
      settlementNo: [
        { required: true, message: '请输入结算单号', trigger: 'blur' }
      ],
      receiptType: [
        { required: true, message: '请选择回执类型', trigger: 'change' }
      ],
      receiptFile: [
        { required: true, message: '请上传回执文件', trigger: 'change' }
      ]
    }

    // 模拟数据
    const mockReceiptList = [
      {
        id: 1,
        receiptNo: 'HZ202401150001',
        receiptType: 10,
        relatedFlowNo: 'LS202401150001',
        settlementNo: 'JS202401150001',
        amount: 10000,
        receiptFileUrl: 'https://www.africau.edu/images/default/sample.pdf',
        createTime: '2024-01-15 10:35:00'
      },
      {
        id: 2,
        receiptNo: 'HZ202401150002',
        receiptType: 20,
        relatedFlowNo: 'LS202401150002',
        settlementNo: 'JS202401150002',
        amount: 5000,
        receiptFileUrl: 'https://picsum.photos/id/1/800/600',
        createTime: '2024-01-15 14:25:00'
      },
      {
        id: 3,
        receiptNo: 'HZ202401150003',
        receiptType: 30,
        relatedFlowNo: 'LS202401150003',
        settlementNo: 'JS202401150001',
        amount: 4900,
        receiptFileUrl: 'https://www.africau.edu/images/default/sample.pdf',
        createTime: '2024-01-15 14:30:00'
      }
    ]

    // 获取回执类型名称
    const getReceiptTypeName = (receiptType) => {
      const receiptTypeMap = {
        10: '充值回执',
        20: '提现回执',
        30: '结算回执',
        40: '退款回执'
      }
      return receiptTypeMap[receiptType] || ''
    }

    // 判断是否为PDF文件
    const isPdfFile = (url) => {
      return /\.pdf$/i.test(url)
    }

    // 判断是否为图片文件
    const isImageFile = (url) => {
      return /\.(jpg|jpeg|png|gif|bmp)$/i.test(url)
    }

    // 获取回执列表
    const getReceiptList = async () => {
      try {
        // 实际项目中调用API
        // const response = await axios.get('/receipt/page', {
        //   params: {
        //     pageNum: pagination.currentPage,
        //     pageSize: pagination.pageSize,
        //     ...searchForm
        //   }
        // })
        // receiptList.value = response.data.records
        // pagination.total = response.data.total
        
        // 模拟数据 - 支持搜索过滤
        let filteredList = [...mockReceiptList]
        
        // 按结算单号过滤
        if (searchForm.settlementNo) {
          filteredList = filteredList.filter(item => 
            item.settlementNo && item.settlementNo.includes(searchForm.settlementNo)
          )
        }
        
        // 按回执编号过滤
        if (searchForm.receiptNo) {
          filteredList = filteredList.filter(item => 
            item.receiptNo && item.receiptNo.includes(searchForm.receiptNo)
          )
        }
        
        // 按回执类型过滤
        if (searchForm.receiptType) {
          filteredList = filteredList.filter(item => 
            item.receiptType === Number(searchForm.receiptType)
          )
        }
        
        // 按关联流水编号过滤
        if (searchForm.relatedFlowNo) {
          filteredList = filteredList.filter(item => 
            item.relatedFlowNo && item.relatedFlowNo.includes(searchForm.relatedFlowNo)
          )
        }
        
        // 按日期范围过滤
        if (searchForm.createDate && searchForm.createDate.length === 2) {
          const startDate = new Date(searchForm.createDate[0])
          const endDate = new Date(searchForm.createDate[1])
          endDate.setHours(23, 59, 59, 999)
          
          filteredList = filteredList.filter(item => {
            const itemDate = new Date(item.createTime)
            return itemDate >= startDate && itemDate <= endDate
          })
        }
        
        receiptList.value = filteredList
        pagination.total = filteredList.length
      } catch (error) {
        console.error('获取回执列表失败:', error)
      }
    }

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      getReceiptList()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        receiptNo: '',
        receiptType: '',
        relatedFlowNo: '',
        settlementNo: '',
        createDate: []
      })
      pagination.currentPage = 1
      getReceiptList()
    }

    // 分页大小变化
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      getReceiptList()
    }

    // 当前页码变化
    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      getReceiptList()
    }

    // 预览回执
    const handlePreview = (row) => {
      Object.assign(previewReceipt, row)
      previewVisible.value = true
    }

    // 下载回执
    const handleDownload = (row) => {
      if (!row.receiptFileUrl) return
      
      try {
        const link = document.createElement('a')
        link.href = row.receiptFileUrl
        
        // 确定文件扩展名
        let extension = '.pdf'
        if (isImageFile(row.receiptFileUrl)) {
          extension = row.receiptFileUrl.match(/\.(jpg|jpeg|png|gif|bmp)$/i)[0]
        } else if (isPdfFile(row.receiptFileUrl)) {
          extension = '.pdf'
        }
        
        link.download = `回执_${row.settlementNo}${extension}`
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        
        // 可以添加下载日志记录
      } catch (error) {
        console.error('下载回执失败:', error)
      }
    }
    
    // 打开上传对话框
    const handleUpload = () => {
      // 重置表单
      if (uploadFormRef.value) {
        uploadFormRef.value.resetFields()
      }
      Object.assign(uploadForm, {
        settlementNo: '',
        receiptType: '',
        receiptFile: null
      })
      fileList.value = []
      uploadDialogVisible.value = true
    }
    
    // 文件选择变化
    const handleFileChange = (file) => {
      // 限制只能上传一个文件
      if (fileList.value.length > 0) {
        fileList.value = [file]
      }
      uploadForm.receiptFile = file.raw
    }
    
    // 上传前校验
    const beforeUpload = (file) => {
      // 检查文件类型
      const isPDF = file.type === 'application/pdf'
      const isImage = /^image\/(jpeg|jpg|png|gif|bmp)$/.test(file.type)
      const isLt10M = file.size / 1024 / 1024 < 10
      
      if (!isPDF && !isImage) {
        ElMessage.error('上传文件只能是 PDF 或图片格式!')
        return false
      }
      if (!isLt10M) {
        ElMessage.error('上传文件大小不能超过 10MB!')
        return false
      }
      
      return true
    }
    
    // 提交上传
    const submitUpload = async () => {
      if (!uploadFormRef.value) return
      
      uploadFormRef.value.validate(async (valid) => {
        if (valid) {
          try {
            // 实际项目中调用API上传文件
            // const formData = new FormData()
            // formData.append('settlementNo', uploadForm.settlementNo)
            // formData.append('receiptType', uploadForm.receiptType)
            // formData.append('receiptFile', uploadForm.receiptFile)
            // 
            // await axios.post('/receipt/upload', formData, {
            //   headers: {
            //     'Content-Type': 'multipart/form-data'
            //   }
            // })
            
            // 模拟上传成功
            ElMessage.success('回执上传成功')
            uploadDialogVisible.value = false
            getReceiptList() // 重新获取列表
          } catch (error) {
            console.error('上传回执失败:', error)
            ElMessage.error('上传失败，请重试')
          }
        }
      })
    }

    onMounted(() => {
      getReceiptList()
    })

    return {
      searchForm,
      receiptList,
      pagination,
      previewVisible,
      previewReceipt,
      uploadDialogVisible,
      uploadFormRef,
      fileList,
      uploadForm,
      uploadRules,
      getReceiptTypeName,
      isPdfFile,
      isImageFile,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handlePreview,
      handleDownload,
      handleUpload,
      handleFileChange,
      beforeUpload,
      submitUpload
    }
  }
}
</script>

<style scoped>
.receipt-download {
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

.amount {
  font-weight: bold;
  color: #409eff;
}

.file-exists {
  color: #67c23a;
  font-weight: bold;
}

.file-not-exists {
  color: #909399;
}

.preview-content {
  padding: 10px 0;
}

.pdf-preview,
.image-preview {
  display: flex;
  justify-content: center;
  align-items: center;
}

.preview-image {
  max-width: 100%;
  max-height: 500px;
  border-radius: 4px;
}

.other-file {
  text-align: center;
  padding: 40px 0;
}

.no-preview {
  padding: 40px 0;
}
</style>
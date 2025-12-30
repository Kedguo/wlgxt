<template>
  <div class="invoice-query-download">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>发票查询下载</span>
        </div>
      </template>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :lg="6">
            <el-date-picker
              v-model="searchForm.applyDateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="申请开始日期"
              end-placeholder="申请结束日期"
              style="width: 100%"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-input-number
              v-model="searchForm.minAmount"
              :min="0"
              :precision="2"
              style="width: 45%"
              placeholder="最小金额"
            />
            <span style="margin: 0 10px">至</span>
            <el-input-number
              v-model="searchForm.maxAmount"
              :min="0"
              :precision="2"
              style="width: 45%"
              placeholder="最大金额"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-select
              v-model="searchForm.invoiceType"
              placeholder="发票类型"
              clearable
              style="width: 100%"
            >
              <el-option label="专票" value="1" />
              <el-option label="普票" value="2" />
            </el-select>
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
              <el-button type="success" @click="handleBatchDownload" :disabled="selectedInvoices.length === 0">
                <el-icon><download /></el-icon>
                批量下载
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
          <el-table-column prop="invoiceNo" label="发票号码" min-width="180" />
          <el-table-column prop="companyName" label="企业名称" min-width="180" />
          <el-table-column prop="invoiceType" label="发票类型" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.invoiceType === 1 ? 'success' : 'warning'">
                {{ scope.row.invoiceType === 1 ? '专票' : '普票' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="invoiceAmount" label="发票金额" width="120">
            <template #default="scope">
              {{ scope.row.invoiceAmount.toFixed(2) }} 元
            </template>
          </el-table-column>
          <el-table-column prop="applyDate" label="申请日期" width="180" />
          <el-table-column prop="uploadDate" label="上传日期" width="180" />
          <el-table-column prop="uploadBy" label="上传人" min-width="120" />
          <el-table-column prop="settlementNo" label="关联结算单" min-width="180" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handlePreview(scope.row)" style="margin-right: 5px;">
                <el-icon><View /></el-icon>
                预览
              </el-button>
              <el-button type="primary" size="small" @click="handleDownload(scope.row)">
                <el-icon><Download /></el-icon>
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
    
    <!-- 上传功能已完全移除 -->
    
    <!-- 预览发票对话框 -->
    <el-dialog
      v-model="showPreviewDialog"
      :title="`预览发票：${previewInvoice.invoiceNo || ''}`"
      width="80%"
      fullscreen-button
    >
      <div class="preview-container">
        <div v-if="previewInvoice.fileUrl && isPdfFile(previewInvoice.fileUrl)" class="pdf-preview">
          <iframe 
            :src="previewInvoice.fileUrl" 
            width="100%" 
            height="600px"
            frameborder="0"
          ></iframe>
        </div>
        <div v-else-if="previewInvoice.fileUrl && isImageFile(previewInvoice.fileUrl)" class="image-preview">
          <img 
            :src="previewInvoice.fileUrl" 
            alt="发票图片"
            class="preview-image"
            @click="showFullscreenImage = true"
          />
        </div>
        <div v-else class="no-preview">
          <el-empty description="暂无预览文件" />
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showPreviewDialog = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 全屏图片预览 -->
    <el-dialog
      v-model="showFullscreenImage"
      title="全屏预览"
      width="90%"
      fullscreen
    >
      <div class="fullscreen-image-container">
        <img 
          :src="previewInvoice.fileUrl" 
          alt="发票图片"
          class="fullscreen-image"
        />
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showFullscreenImage = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { Search, RefreshRight, Download, View } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import axios from '../utils/axios'

export default {
  name: 'InvoiceQueryDownload',
  components: {
    Search,
    RefreshRight,
    Download,
    View
  },
  setup() {
    const router = useRouter()
    
    // 搜索表单
    const searchForm = reactive({
      applyDateRange: null,
      minAmount: null,
      maxAmount: null,
      invoiceType: ''
    })

    // 发票列表
    const invoiceList = ref([])
    // 选中的发票
    const selectedInvoices = ref([])
    // 分页信息
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    // 上传相关功能已完全移除

    // 上传相关功能已移除
    
    // 预览相关
    const showPreviewDialog = ref(false)
    const showFullscreenImage = ref(false)
    const previewInvoice = ref({})
    
    // 上传相关功能已完全移除

    // 模拟发票数据
    const mockInvoiceList = [
      {
        id: 1,
        invoiceNo: 'FP202401150001',
        companyName: '第一科技有限公司',
        invoiceType: 1,
        invoiceAmount: 50100,
        applyDate: '2024-01-15',
        uploadDate: '2024-01-16',
        uploadBy: '张三',
        settlementNo: 'JS202401150001',
        fileUrl: 'https://picsum.photos/id/1/800/600' // 使用示例图片URL
      },
      {
        id: 2,
        invoiceNo: 'FP202401160001',
        companyName: '第二贸易有限公司',
        invoiceType: 2,
        invoiceAmount: 10000,
        applyDate: '2024-01-16',
        uploadDate: '2024-01-17',
        uploadBy: '李四',
        settlementNo: 'JS202401160001',
        fileUrl: 'https://www.africau.edu/images/default/sample.pdf' // 使用示例PDF URL
      },
      {
        id: 3,
        invoiceNo: 'FP202401170001',
        companyName: '第三服务有限公司',
        invoiceType: 2,
        invoiceAmount: 3000,
        applyDate: '2024-01-17',
        uploadDate: '2024-01-18',
        uploadBy: '王五',
        settlementNo: 'JS202401170001',
        fileUrl: 'https://picsum.photos/id/3/800/600' // 使用示例图片URL
      },
      {
        id: 4,
        invoiceNo: 'FP202401180001',
        companyName: '第四技术有限公司',
        invoiceType: 1,
        invoiceAmount: 25000,
        applyDate: '2024-01-18',
        uploadDate: '2024-01-19',
        uploadBy: '赵六',
        settlementNo: 'JS202401180001',
        fileUrl: 'https://www.africau.edu/images/default/sample.pdf' // 使用示例PDF URL
      },
      {
        id: 5,
        invoiceNo: 'FP202401190001',
        companyName: '第五咨询有限公司',
        invoiceType: 2,
        invoiceAmount: 8000,
        applyDate: '2024-01-19',
        uploadDate: '2024-01-20',
        uploadBy: '孙七',
        settlementNo: 'JS202401190001',
        fileUrl: 'https://picsum.photos/id/5/800/600' // 使用示例图片URL
      }
    ]

    // 获取发票列表
    const getInvoiceList = async () => {
      try {
        // 构建查询参数
        const params = {
          pageNum: pagination.currentPage,
          pageSize: pagination.pageSize,
          ...searchForm
        }

        // 实际项目中调用API
        // const response = await axios.get('/invoice/query', {
        //   params
        // })
        // invoiceList.value = response.data.records
        // pagination.total = response.data.total
        
        // 模拟数据过滤和分页
        let filteredData = [...mockInvoiceList]
        
        // 按申请时间过滤
        if (searchForm.applyDateRange && searchForm.applyDateRange.length === 2) {
          const [startDate, endDate] = searchForm.applyDateRange
          filteredData = filteredData.filter(item => {
            const itemDate = new Date(item.applyDate)
            return itemDate >= startDate && itemDate <= endDate
          })
        }
        
        // 按金额范围过滤
        if (searchForm.minAmount !== null) {
          filteredData = filteredData.filter(item => item.invoiceAmount >= searchForm.minAmount)
        }
        if (searchForm.maxAmount !== null) {
          filteredData = filteredData.filter(item => item.invoiceAmount <= searchForm.maxAmount)
        }
        
        // 按发票类型过滤
        if (searchForm.invoiceType) {
          filteredData = filteredData.filter(item => item.invoiceType.toString() === searchForm.invoiceType)
        }
        
        // 模拟分页
        pagination.total = filteredData.length
        const start = (pagination.currentPage - 1) * pagination.pageSize
        const end = start + pagination.pageSize
        invoiceList.value = filteredData.slice(start, end)
        
      } catch (error) {
        console.error('获取发票列表失败:', error)
        ElMessage.error('获取发票列表失败')
      }
    }

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      getInvoiceList()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        applyDateRange: null,
        minAmount: null,
        maxAmount: null,
        invoiceType: ''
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

    // 预览发票
    const handlePreview = (row) => {
      // 实际项目中可能需要先获取文件URL
      // const response = await axios.get(`/invoice/preview/${row.id}`)
      // previewInvoice.value = { ...row, fileUrl: response.data.url }
      
      previewInvoice.value = { ...row }
      showPreviewDialog.value = true
    }

    // 文件下载辅助函数
    const downloadFile = (blob, fileName) => {
      // 创建下载链接
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = fileName
      document.body.appendChild(link)
      link.click()
      
      // 清理
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
    }

    // 单个下载
    const handleDownload = async (row) => {
      try {
        ElMessage.info(`开始下载发票: ${row.invoiceNo}`)
        
        // 实际项目中调用下载API
        // const response = await axios.get(`/invoice/download/${row.id}`, {
        //   responseType: 'blob',
        //   onDownloadProgress: (progressEvent) => {
        //     const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        //     console.log('下载进度:', percentCompleted)
        //     // 可以在这里更新进度条
        //   }
        // })
        // 
        // const contentType = response.headers['content-type']
        // const blob = new Blob([response.data], { type: contentType })
        // const fileName = response.headers['content-disposition'] ? 
        //   decodeURIComponent(response.headers['content-disposition'].split('filename=')[1]) : 
        //   `发票_${row.invoiceNo}.pdf`
        // 
        // downloadFile(blob, fileName)
        
        // 模拟下载过程
        await new Promise(resolve => setTimeout(resolve, 1000))
        
        // 由于是模拟环境，我们使用简单的方式处理下载
        if (row.fileUrl.startsWith('http')) {
          // 对于外部URL，我们可以尝试直接下载或打开新窗口
          const link = document.createElement('a')
          link.href = row.fileUrl
          // 使用文件类型函数确定扩展名
          let extension = '.pdf'
          if (isImageFile(row.fileUrl)) {
            extension = row.fileUrl.match(/\.(jpg|jpeg|png)$/i)[0]
          } else if (isPdfFile(row.fileUrl)) {
            extension = '.pdf'
          }
          link.download = `发票_${row.invoiceNo}${extension}`
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link)
          ElMessage.success(`发票下载成功: ${row.invoiceNo}`)
        } else {
          ElMessage.success(`正在下载发票: ${row.invoiceNo}`)
          console.log('下载发票:', row)
        }
      } catch (error) {
        console.error('下载发票失败:', error)
        ElMessage.error('下载发票失败')
      }
    }

    // 批量下载
    const handleBatchDownload = async () => {
      try {
        if (selectedInvoices.value.length === 0) {
          ElMessage.warning('请先选择要下载的发票')
          return
        }
        
        const ids = selectedInvoices.value.map(item => item.id)
        const count = selectedInvoices.value.length
        
        ElMessage.info(`开始批量下载 ${count} 张发票`)
        
        // 实际项目中调用批量下载API
        // const response = await axios.post('/invoice/batch-download', {
        //   ids
        // }, {
        //   responseType: 'blob',
        //   onDownloadProgress: (progressEvent) => {
        //     const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        //     console.log('批量下载进度:', percentCompleted)
        //     // 可以在这里更新进度条
        //   }
        // })
        // 
        // const contentType = response.headers['content-type']
        // const blob = new Blob([response.data], { type: contentType })
        // const fileName = '发票批量下载.zip'
        // downloadFile(blob, fileName)
        
        // 模拟批量下载过程
        await new Promise(resolve => setTimeout(resolve, 1500))
        
        // 在模拟环境中，我们可以逐个下载文件
        if (count <= 5) {
          // 对于少量文件，逐个下载
          selectedInvoices.value.forEach((invoice, index) => {
            setTimeout(() => {
                if (invoice.fileUrl.startsWith('http')) {
                  const link = document.createElement('a')
                  link.href = invoice.fileUrl
                  // 使用文件类型函数确定扩展名
                  let extension = '.pdf'
                  if (isImageFile(invoice.fileUrl)) {
                    extension = invoice.fileUrl.match(/\.(jpg|jpeg|png)$/i)[0]
                  } else if (isPdfFile(invoice.fileUrl)) {
                    extension = '.pdf'
                  }
                  link.download = `发票_${invoice.invoiceNo}${extension}`
                  document.body.appendChild(link)
                  link.click()
                  document.body.removeChild(link)
                }
              }, index * 300)
          })
          ElMessage.success(`批量下载完成，共 ${count} 张发票`)
        } else {
          // 对于大量文件，提示需要压缩下载（实际应由后端实现）
          ElMessage.success(`批量下载请求已提交，共 ${count} 张发票\n（实际项目中会生成压缩包下载）`)
        }
        
        console.log('批量下载发票IDs:', ids)
      } catch (error) {
        console.error('批量下载发票失败:', error)
        ElMessage.error('批量下载发票失败')
      }
    }

    // 文件类型检查
    const isImageFile = (fileName) => {
      const imageExts = ['.jpg', '.jpeg', '.png']
      const ext = fileName.toLowerCase().substr(fileName.lastIndexOf('.'))
      return imageExts.includes(ext)
    }
    
    // PDF文件检查
    const isPdfFile = (fileName) => {
      return fileName.toLowerCase().endsWith('.pdf')
    }
    
    // 格式化文件大小
    const formatFileSize = (bytes) => {
      if (bytes === 0) return '0 B'
      const k = 1024
      const sizes = ['B', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    }
    
    // 上传相关方法已完全移除

    onMounted(() => {
      getInvoiceList()
    })

    return {
      searchForm,
      invoiceList,
      selectedInvoices,
      pagination,
      showPreviewDialog,
      showFullscreenImage,
      previewInvoice,
      isImageFile,
      isPdfFile,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      handlePreview,
      handleDownload,
      handleBatchDownload
    }
  }
}
</script>

<style scoped>
.invoice-query-download {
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
/* 预览样式 */
  .preview-container {
    padding: 20px;
    background-color: #f5f7fa;
    border-radius: 8px;
    min-height: 600px;
    display: flex;
    justify-content: center;
    align-items: center;
  }

  .pdf-preview,
  .image-preview {
    width: 100%;
    text-align: center;
  }

  .preview-image {
    max-width: 100%;
    max-height: 600px;
    cursor: pointer;
    transition: transform 0.2s;
    border: 1px solid #e0e0e0;
    border-radius: 4px;
  }

  .preview-image:hover {
    transform: scale(1.02);
  }

  .fullscreen-image-container {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
  }

  .fullscreen-image {
    max-width: 100%;
    max-height: calc(100vh - 150px);
  }

  .no-preview {
    width: 100%;
    height: 400px;
    display: flex;
    justify-content: center;
    align-items: center;
  }
  

</style>

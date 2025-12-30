<template>
  <div class="page-container">
    <div class="content-wrapper">
      <el-card shadow="hover">
        <template #header>
          <div class="page-header">
            <span>发票上传</span>
            <el-breadcrumb separator="/">
              <el-breadcrumb-item><router-link to="/invoice/query-download">发票查询下载</router-link></el-breadcrumb-item>
              <el-breadcrumb-item>发票上传</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
        </template>
        
        <!-- 上传说明 -->
        <div class="section">
          <div class="tips-box">
            <h3 class="section-title">上传指南</h3>
            <ul class="upload-guide">
              <li><el-icon><CircleCheck /></el-icon> 支持上传格式：PDF、JPG、PNG</li>
              <li><el-icon><CircleCheck /></el-icon> 单个文件大小不超过10MB</li>
              <li><el-icon><CircleCheck /></el-icon> 请确保上传的发票图像清晰，信息完整</li>
              <li><el-icon><CircleCheck /></el-icon> 上传前请选择正确的关联结算单</li>
            </ul>
          </div>
        </div>
        
        <!-- 上传表单 -->
        <el-form
          :model="uploadForm"
          label-width="150px"
          :rules="uploadRules"
          ref="uploadFormRef"
          class="upload-form upload-form-container"
        >
          <el-form-item label="发票文件" prop="invoiceFile" class="form-item">
            <el-upload
              v-model:file-list="uploadForm.invoiceFile"
              :limit="5"
              accept=".pdf,.jpg,.jpeg,.png"
              :auto-upload="false"
              :on-change="handleFileChange"
              :on-exceed="handleFileExceed"
              :before-upload="beforeUpload"
              class="upload-area"
              drag
            >
              <el-icon class="upload-icon"><UploadFilled /></el-icon>
              <div class="upload-text">点击或拖拽文件到此区域上传</div>
              <div class="upload-hint">
                支持单个或批量上传，最多5个文件，每个不超过10MB
              </div>
              <template #file="{file}">
                <div class="file-preview-item">
                  <div class="file-info">
                    <span class="file-name">{{ file.name }}</span>
                    <span class="file-size">{{ formatFileSize(file.size) }}</span>
                    <el-button 
                      icon="el-icon-delete" 
                      size="small" 
                      type="danger"
                      @click.stop="handleRemoveFile"
                    >删除</el-button>
                  </div>
                  <div v-if="isImageFile(file.name)" class="image-thumbnail">
                    <img :src="file.url" alt="预览" class="thumbnail-img"
                         @click="previewUploadFile(file)" />
                    <span class="preview-hint">点击预览</span>
                  </div>
                  <div v-else-if="isPdfFile(file.name)" class="pdf-thumbnail">
                    <el-icon class="pdf-icon"><Document /></el-icon>
                    <span class="pdf-name">PDF文件</span>
                  </div>
                </div>
              </template>
            </el-upload>
          </el-form-item>
          
          <el-form-item label="结算批次" prop="settlementId" class="form-item">
            <el-select v-model="uploadForm.settlementId" placeholder="请选择结算批次" clearable>
              <el-option
                v-for="settlement in settlementOptions"
                :key="settlement.id"
                :label="settlement.settlementNo"
                :value="settlement.id"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item label="发票号码" prop="invoiceNo">
            <el-input v-model="uploadForm.invoiceNo" placeholder="请输入发票号码" />
          </el-form-item>
          
          <el-form-item label="发票类型" prop="invoiceType">
            <el-radio-group v-model="uploadForm.invoiceType">
              <el-radio :label="1">专票</el-radio>
              <el-radio :label="2">普票</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item label="发票金额" prop="invoiceAmount">
            <el-input-number
              v-model="uploadForm.invoiceAmount"
              :min="0"
              :precision="2"
              style="width: 100%"
              placeholder="请输入发票金额"
            />
          </el-form-item>
          
          <el-form-item label="备注信息" prop="remark" class="form-item">
            <el-input
              v-model="uploadForm.remark"
              placeholder="请输入备注信息（可选）"
              type="textarea"
              rows="3"
            />
          </el-form-item>
          
          <div class="form-buttons submit-section">
            <el-button @click="handleCancel">返回</el-button>
            <el-button type="primary" @click="handleUpload" :loading="uploading" class="submit-button">
              <el-icon v-if="!uploading"><Upload /></el-icon>
              <el-icon v-else><Loading /></el-icon>
              {{ uploading ? '上传中...' : '确认上传' }}
            </el-button>
          </div>
        </el-form>
      </el-card>
    </div>
  </div>
    
    <!-- 上传文件预览对话框 -->
    <el-dialog
      v-model="showUploadPreviewDialog"
      title="预览上传文件"
      width="90%"
      :before-close="handleCloseUploadPreview"
      :close-on-click-modal="false"
    >
      <div v-if="uploadPreviewUrl"
           class="preview-wrapper upload-preview-container"
      >
        <div class="preview-header">
          <span class="preview-title">{{ uploadPreviewFileName }}</span>
        </div>
        <div class="preview-content">
          <div v-if="uploadPreviewType === 'image'" class="image-preview">
            <img 
              :src="uploadPreviewUrl" 
              alt="文件预览"
              class="preview-image"
            />
          </div>
          <div v-else-if="uploadPreviewType === 'pdf'" class="pdf-preview">
            <object :data="uploadPreviewUrl" type="application/pdf" class="preview-pdf">
              <p>该浏览器不支持PDF预览，请下载查看</p>
            </object>
          </div>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showUploadPreviewDialog = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { Upload, UploadFilled, Document, CircleCheck, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import axios from '../utils/axios'

export default {
  name: 'InvoiceUpload',
  components: {
    Upload,
    UploadFilled,
    Document,
    CircleCheck,
    Loading
  },
  setup() {
    const router = useRouter()
    
    // 上传表单
    const uploadFormRef = ref(null)
    const uploadForm = reactive({
      invoiceFile: [],
      settlementId: '',
      invoiceNo: '',
      invoiceType: 1,
      invoiceAmount: null,
      remark: ''
    })
    
    // 上传校验规则
    const uploadRules = reactive({
      invoiceFile: [{ required: true, message: '请选择发票文件', trigger: 'change' }],
      settlementId: [{ required: true, message: '请选择关联结算单', trigger: 'change' }],
      invoiceNo: [{ required: true, message: '请输入发票号码', trigger: 'blur' }],
      invoiceType: [{ required: true, message: '请选择发票类型', trigger: 'change' }],
      invoiceAmount: [{ required: true, message: '请输入发票金额', trigger: 'blur' }]
    })
    
    // 结算单选项（模拟数据）
    const settlementOptions = ref([
      { id: 1, settlementNo: 'JS202401150001' },
      { id: 2, settlementNo: 'JS202401160001' },
      { id: 3, settlementNo: 'JS202401170001' },
      { id: 4, settlementNo: 'JS202401180001' },
      { id: 5, settlementNo: 'JS202401190001' },
      { id: 6, settlementNo: 'JS202401200001' }
    ])
    
    // 上传状态
    const uploading = ref(false)
    
    // 上传预览相关
    const showUploadPreviewDialog = ref(false)
    const uploadPreviewUrl = ref('')
    const uploadPreviewType = ref('')
    const uploadPreviewFileName = ref('')
    const uploadPreviewFileSize = ref('')
    const uploadPreviewFileType = ref('')
    
    // 获取结算单列表（实际项目中应从后端获取）
    const getSettlementList = async () => {
      try {
        // 实际项目中调用API
        // const response = await axios.get('/settlement/list')
        // settlementOptions.value = response.data
        
        // 这里使用模拟数据
      } catch (error) {
        console.error('获取结算单列表失败:', error)
        ElMessage.error('获取结算单列表失败')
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
    
    // 文件选择变化处理
    const handleFileChange = (file, fileList) => {
      console.log('文件变化:', file)
      uploadForm.invoiceFile = fileList
    }
    
    // 文件超出数量限制
    const handleFileExceed = (files, fileList) => {
      ElMessage.warning(`最多只能上传1个文件`)
    }
    
    // 上传前验证
    const beforeUpload = (file) => {
      const validTypes = ['application/pdf', 'image/jpeg', 'image/png', 'image/jpg']
      const isTypeValid = validTypes.includes(file.type)
      const isLt10M = file.size / 1024 / 1024 <= 10
      
      if (!isTypeValid) {
        ElMessage.error('只支持 PDF、JPG、PNG 格式的文件!')
        return false
      }
      if (!isLt10M) {
        ElMessage.error('上传文件大小不能超过 10MB!')
        return false
      }
      
      return true
    }
    
    // 删除文件
    const handleRemoveFile = () => {
      uploadForm.invoiceFile = []
    }
    
    // 预览上传文件
    const previewUploadFile = (file) => {
      // 创建临时URL用于预览
      if (file.raw) {
        // 对于本地选择的文件，创建Blob URL
        uploadPreviewUrl.value = URL.createObjectURL(file.raw)
      } else {
        // 对于已上传的文件，使用已有URL
        uploadPreviewUrl.value = file.url
      }
      
      // 设置文件类型
      if (isImageFile(file.name)) {
        uploadPreviewType.value = 'image'
      } else if (isPdfFile(file.name)) {
        uploadPreviewType.value = 'pdf'
      } else {
        uploadPreviewType.value = 'other'
      }
      
      // 设置文件信息
      uploadPreviewFileName.value = file.name
      uploadPreviewFileSize.value = formatFileSize(file.size || 0)
      uploadPreviewFileType.value = file.type || '未知类型'
      
      showUploadPreviewDialog.value = true
    }
    
    // 关闭上传预览对话框时释放资源
    const handleCloseUploadPreview = () => {
      if (uploadPreviewUrl.value.startsWith('blob:')) {
        URL.revokeObjectURL(uploadPreviewUrl.value)
      }
    }
    
    // 上传发票
    const handleUpload = async () => {
      if (!uploadFormRef.value) return
      
      try {
        await uploadFormRef.value.validate()
        
        uploading.value = true
        
        // 构建FormData
        const formData = new FormData()
        formData.append('invoiceFile', uploadForm.invoiceFile[0].raw)
        formData.append('settlementId', uploadForm.settlementId)
        formData.append('invoiceNo', uploadForm.invoiceNo)
        formData.append('invoiceType', uploadForm.invoiceType)
        formData.append('invoiceAmount', uploadForm.invoiceAmount)
        formData.append('remark', uploadForm.remark)
        
        // 实际项目中调用上传API
        // await axios.post('/invoice/upload', formData, {
        //   headers: {
        //     'Content-Type': 'multipart/form-data'
        //   },
        //   onUploadProgress: (progressEvent) => {
        //     const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        //     console.log('上传进度:', percentCompleted)
        //     // 可以在这里更新进度条
        //   }
        // })
        
        // 模拟上传延迟
        await new Promise(resolve => setTimeout(resolve, 2000))
        
        ElMessage.success('发票上传成功')
        
        // 重置表单
        Object.assign(uploadForm, {
          invoiceFile: [],
          settlementId: '',
          invoiceNo: '',
          invoiceType: 1,
          invoiceAmount: null,
          remark: ''
        })
        
        // 上传成功后返回发票查询下载页面
        setTimeout(() => {
          router.push('/invoice/query-download')
        }, 1000)
        
      } catch (error) {
        console.error('上传发票失败:', error)
        ElMessage.error('上传发票失败，请重试')
      } finally {
        uploading.value = false
      }
    }
    
    // 取消并返回
    const handleCancel = () => {
      router.push('/invoice/query-download')
    }
    
    onMounted(() => {
      getSettlementList()
    })
    
    return {
      uploadFormRef,
      uploadForm,
      uploadRules,
      settlementOptions,
      uploading,
      showUploadPreviewDialog,
      uploadPreviewUrl,
      uploadPreviewType,
      uploadPreviewFileName,
      uploadPreviewFileSize,
      uploadPreviewFileType,
      isImageFile,
      isPdfFile,
      formatFileSize,
      handleFileChange,
      handleFileExceed,
      beforeUpload,
      handleRemoveFile,
      previewUploadFile,
      handleCloseUploadPreview,
      handleUpload,
      handleCancel
    }
  }
}
</script>

<style scoped>
.page-container {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: 100vh;
}

.invoice-upload {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.content-wrapper {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.upload-intro {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #ecf5ff;
  border-left: 3px solid #409eff;
  border-radius: 4px;
}

.upload-intro h3 {
  color: #303133;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 15px;
}

.upload-guide {
  list-style: none;
  padding: 0;
  margin: 0;
}

.upload-guide li {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
}

.upload-guide li .el-icon {
  color: #52c41a;
  margin-right: 10px;
  font-size: 16px;
}

.upload-form-container {
  background-color: #ffffff;
  padding: 0;
}

.upload-form {
  max-width: 800px;
}

.upload-demo {
  border: 2px dashed #dcdfe6;
  border-radius: 4px;
  padding: 30px;
  cursor: pointer;
  transition: all 0.3s;
  background-color: #fafafa;
}

.upload-demo:hover {
  border-color: #409eff;
  background-color: #f5f7fa;
}

.upload-area {
  text-align: center;
}

.upload-icon {
  font-size: 48px;
  color: #409eff;
  margin-bottom: 16px;
}

.upload-text {
  color: #606266;
}

.upload-text > div:first-child {
  font-size: 16px;
  margin-bottom: 8px;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
}

.file-preview-item {
  margin-top: 20px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.file-preview-item:hover {
  background-color: #ecf5ff;
}

.file-info {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 15px;
}

.file-name {
  font-weight: 500;
  color: #303133;
  word-break: break-all;
  max-width: 400px;
}

.file-size {
  color: #909399;
  font-size: 12px;
}

.image-thumbnail {
  text-align: center;
  margin-top: 15px;
}

.thumbnail-img {
  max-width: 100%;
  max-height: 300px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.2s;
}

.thumbnail-img:hover {
  transform: scale(1.02);
}

.preview-hint {
  display: block;
  margin-top: 8px;
  font-size: 12px;
  color: #409eff;
}

.pdf-thumbnail {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 30px;
  border: 1px dashed #e0e0e0;
  border-radius: 4px;
  background-color: #fafafa;
  margin-top: 15px;
}

.pdf-icon {
  font-size: 48px;
  color: #ff6b6b;
  margin-bottom: 15px;
}

.pdf-name {
  color: #909399;
  font-size: 16px;
}

.form-buttons {
  margin-top: 30px;
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.form-buttons .el-button {
  min-width: 120px;
  margin: 0 10px;
}

/* 预览样式 */
.upload-preview-container {
  text-align: center;
  padding: 0;
  display: flex;
  flex-direction: column;
  height: 80vh;
}

.image-preview .preview-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.pdf-preview .preview-pdf {
  width: 100%;
  height: 600px;
  border: 1px solid #e0e0e0;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .page-container {
    padding: 10px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .upload-form {
    max-width: 100%;
  }
  
  .upload-demo {
    padding: 20px;
  }
  
  .file-name {
    max-width: 200px;
  }
  
  .form-buttons .el-button {
    width: 100%;
    margin: 10px 0;
  }
}
</style>
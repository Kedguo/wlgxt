<template>
  <div class="page-container">
    <div class="section-card">
      <h2 class="section-title">回执上传</h2>
      
      <div class="form-container">
        <el-form :model="uploadForm" label-width="100px" class="upload-form">
          <el-form-item label="结算单号" prop="settlementNo" required>
            <el-input
              v-model="uploadForm.settlementNo"
              placeholder="请输入或选择结算单号"
              readonly
            />
          </el-form-item>
          
          <el-form-item label="结算企业" prop="companyName">
            <el-input
              v-model="uploadForm.companyName"
              placeholder="结算企业名称"
              readonly
            />
          </el-form-item>
          
          <el-form-item label="上传回执" prop="files" class="upload-section">
            <div class="upload-intro">
              <h3>上传指南</h3>
              <div class="tips-box">
                <ul>
                  <li>请上传发送给灵工个人的回执文件</li>
                  <li>支持PDF、图片(JPG、PNG)及压缩包(ZIP、RAR)格式</li>
                  <li>单个文件大小不超过50MB</li>
                  <li>最多可上传5个文件</li>
                </ul>
              </div>
            </div>
            
            <el-upload
              v-model:file-list="fileList"
              class="upload-dragger"
              drag
              multiple
              :limit="5"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :before-upload="beforeUpload"
              :on-success="handleSuccess"
              :on-error="handleError"
              :on-exceed="handleExceed"
              :auto-upload="false"
              :show-file-list="true"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">将文件拖到此处，或 <em>点击上传</em></div>
              <template #tip>
                <div class="el-upload__tip">
                  支持上传 PDF、JPG、PNG、ZIP、RAR 格式文件，单个文件不超过 50MB
                </div>
              </template>
            </el-upload>
          </el-form-item>
          
          <el-form-item class="form-actions">
            <el-button type="primary" @click="submitUpload">上传文件</el-button>
            <el-button @click="cancelUpload">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
    
    <!-- 预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      title="文件预览"
      width="80%"
      :close-on-click-modal="false"
    >
      <div v-if="previewUrl" class="preview-container">
        <img v-if="isImageFile" :src="previewUrl" class="preview-image" alt="预览" />
        <iframe v-else-if="isPdfFile" :src="previewUrl" class="preview-pdf" frameborder="0"></iframe>
        <div v-else class="preview-unsupported">
          <el-icon><document /></el-icon>
          <p>暂不支持该文件类型的预览</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { UploadFilled, Document } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '../utils/axios'

export default {
  name: 'ReceiptUpload',
  components: {
    UploadFilled,
    Document
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    // 上传表单数据
    const uploadForm = reactive({
      settlementNo: '',
      companyName: '',
      settlementId: ''
    })
    
    // 文件列表
    const fileList = ref([])
    
    // 预览相关
    const previewVisible = ref(false)
    const previewUrl = ref('')
    
    // 上传配置
    const uploadUrl = '/api/upload/receipt' // 上传接口
    const uploadHeaders = {
      Authorization: localStorage.getItem('token') || ''
    }
    
    // 判断文件类型
    const isImageFile = computed(() => {
      return /\.(jpg|jpeg|png|gif)$/i.test(previewUrl.value)
    })
    
    const isPdfFile = computed(() => {
      return /\.pdf$/i.test(previewUrl.value)
    })
    
    // 页面挂载时获取参数
    onMounted(() => {
      // 从路由参数获取结算单信息
      const settlementId = route.query.id
      const settlementNo = route.query.settlementNo
      const companyName = route.query.companyName
      
      if (settlementId && settlementNo) {
        uploadForm.settlementId = settlementId
        uploadForm.settlementNo = settlementNo
        uploadForm.companyName = companyName || ''
      }
    })
    
    // 验证文件类型
    const validateFileType = (file) => {
      const validTypes = ['application/pdf', 'image/jpeg', 'image/png', 'application/zip', 'application/x-rar-compressed']
      const validExtensions = ['.pdf', '.jpg', '.jpeg', '.png', '.zip', '.rar']
      
      const fileType = file.type
      const fileName = file.name
      const extension = fileName.substring(fileName.lastIndexOf('.')).toLowerCase()
      
      return validTypes.includes(fileType) || validExtensions.includes(extension)
    }
    
    // 上传前验证
    const beforeUpload = (file) => {
      // 验证文件类型
      if (!validateFileType(file)) {
        ElMessage.error('文件类型不正确，请上传PDF、图片或压缩包格式的文件')
        return false
      }
      
      // 验证文件大小
      const maxSize = 50 * 1024 * 1024 // 50MB
      if (file.size > maxSize) {
        ElMessage.error('文件大小不能超过50MB')
        return false
      }
      
      return true
    }
    
    // 处理上传成功
    const handleSuccess = (response, file, fileList) => {
      if (response.code === 200) {
        ElMessage.success('文件上传成功')
      } else {
        ElMessage.error(`上传失败: ${response.message || '未知错误'}`)
      }
    }
    
    // 处理上传失败
    const handleError = (error, file, fileList) => {
      ElMessage.error('文件上传失败，请重试')
      console.error('上传错误:', error)
    }
    
    // 处理文件超出数量限制
    const handleExceed = (files, fileList) => {
      ElMessage.warning(`最多只能上传5个文件，已自动过滤多余的${files.length}个文件`)
    }
    
    // 提交上传
    const submitUpload = async () => {
      if (!uploadForm.settlementNo) {
        ElMessage.warning('请选择结算单号')
        return
      }
      
      if (fileList.value.length === 0) {
        ElMessage.warning('请选择要上传的文件')
        return
      }
      
      try {
        // 模拟上传
        // 实际项目中应该调用真实的上传接口
        await ElMessageBox.confirm('确定要上传选中的文件吗？', '确认上传', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        })
        
        // 模拟上传延迟
        await new Promise(resolve => setTimeout(resolve, 1000))
        
        // 模拟上传成功
        ElMessage.success('所有文件上传成功')
        
        // 上传成功后清空文件列表
        fileList.value = []
        
        // 询问是否返回列表
        try {
          const result = await ElMessageBox.confirm(
            '文件上传成功，是否返回结算记录列表？',
            '提示',
            {
              confirmButtonText: '返回',
              cancelButtonText: '继续上传',
              type: 'info'
            }
          )
          
          if (result === 'confirm') {
            router.push('/settlement')
          }
        } catch (e) {
          // 用户取消返回
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('上传失败:', error)
          ElMessage.error('上传失败，请重试')
        }
      }
    }
    
    // 取消上传
    const cancelUpload = () => {
      router.push('/settlement')
    }
    
    return {
      uploadForm,
      fileList,
      previewVisible,
      previewUrl,
      uploadUrl,
      uploadHeaders,
      isImageFile,
      isPdfFile,
      beforeUpload,
      handleSuccess,
      handleError,
      handleExceed,
      submitUpload,
      cancelUpload
    }
  }
}
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.section-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  border-left: 4px solid #409eff;
  padding-left: 12px;
}

.form-container {
  background: #f5f7fa;
  border-radius: 6px;
  padding: 20px;
}

.upload-form {
  background: #fff;
  border-radius: 6px;
  padding: 20px;
}

.upload-section {
  margin-top: 20px;
}

.upload-intro {
  margin-bottom: 20px;
}

.upload-intro h3 {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 10px;
}

.tips-box {
  background: #ecf5ff;
  border: 1px solid #d9ecff;
  border-radius: 4px;
  padding: 10px 15px;
}

.tips-box ul {
  margin: 0;
  padding-left: 20px;
}

.tips-box li {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
}

.upload-dragger {
  border: 2px dashed #c0c4cc;
  border-radius: 4px;
  padding: 30px;
  text-align: center;
}

.upload-dragger:hover {
  border-color: #409eff;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

/* 预览样式 */
.preview-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.preview-image {
  max-width: 100%;
  max-height: 500px;
  object-fit: contain;
}

.preview-pdf {
  width: 100%;
  height: 600px;
}

.preview-unsupported {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 14px;
}

.preview-unsupported .el-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .page-container {
    padding: 10px;
  }
  
  .section-card {
    padding: 15px;
  }
  
  .upload-dragger {
    padding: 20px;
  }
}
</style>
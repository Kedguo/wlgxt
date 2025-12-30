<template>
  <div class="settlement-import-container">
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <span>批量导入结算名单</span>
          <el-button @click="goBack" type="default">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
        </div>
      </template>
      
      <el-alert
        title="导入说明"
        type="info"
        :closable="false"
        class="import-info"
      >
        <ul>
          <li>1. 下载Excel模板，按照模板格式填写结算数据</li>
          <li>2. 确保填写的数据格式正确，特别是日期和金额字段</li>
          <li>3. 上传填写好的Excel文件，系统将自动解析并导入数据</li>
          <li>4. 导入完成后，可以在结算管理页面查看导入的结算数据</li>
        </ul>
      </el-alert>
      
      <div class="import-area">
        <el-button type="primary" @click="downloadTemplate" class="download-btn">
          <el-icon><Download /></el-icon> 下载模板
        </el-button>
        
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :on-change="handleFileChange"
          :file-list="fileList"
          accept=".xlsx,.xls"
          class="upload-btn"
        >
          <el-button type="success">
            <el-icon><Upload /></el-icon> 选择文件
          </el-button>
        </el-upload>
        
        <el-button type="warning" @click="clearFile" :disabled="fileList.length === 0">
          <el-icon><Delete /></el-icon> 清空
        </el-button>
        
        <el-button type="primary" @click="handleImport" :disabled="fileList.length === 0">
          <el-icon><Check /></el-icon> 开始导入
        </el-button>
      </div>
      
      <div class="file-info" v-if="fileList.length > 0">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="文件名">{{ fileList[0].name }}</el-descriptions-item>
          <el-descriptions-item label="文件大小">{{ formatFileSize(fileList[0].size) }}</el-descriptions-item>
          <el-descriptions-item label="文件类型">{{ fileList[0].type || 'xlsx' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      
      <el-divider />
      
      <div class="import-result" v-if="importResult">
        <!-- 顶部汇总信息 -->
        <div class="result-summary">
          <div class="summary-text">
            本批次共导入{{ importResult.totalCount }}条，成功{{ importResult.successCount }}条，失败{{ importResult.failureCount }}条。
            <span v-if="importResult.failureCount > 0" class="failure-hint">如上有失败，请点击下载批量打款失败Excel文件。</span>
          </div>
        </div>
        
        <!-- 导入结果统计卡片 -->
        <div class="stat-cards">
          <!-- 批次导入数据汇总 -->
          <div class="stat-card total-stat">
            <div class="stat-title">批次导入数据汇总</div>
            <div class="stat-item">
              <span class="stat-label">打款总笔数</span>
              <span class="stat-value">{{ importResult.totalCount }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">企业支付总金额(元)</span>
              <span class="stat-value">{{ importResult.totalEnterpriseAmount.toFixed(2) }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">总服务费</span>
              <span class="stat-value">{{ importResult.totalServiceFee.toFixed(2) }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">实发到账总金额</span>
              <span class="stat-value">{{ importResult.totalActualAmount.toFixed(2) }}</span>
            </div>
          </div>
          
          <!-- 批次导入成功数据汇总 -->
          <div class="stat-card success-stat">
            <div class="stat-title">批次导入成功数据汇总</div>
            <div class="stat-item">
              <span class="stat-label">导入成功总笔数</span>
              <span class="stat-value">{{ importResult.successCount }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">企业支付总金额(元)</span>
              <span class="stat-value">{{ importResult.successEnterpriseAmount.toFixed(2) }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">总服务费</span>
              <span class="stat-value">{{ importResult.successServiceFee.toFixed(2) }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">实发到账总金额</span>
              <span class="stat-value">{{ importResult.successActualAmount.toFixed(2) }}</span>
            </div>
          </div>
          
          <!-- 批次导入失败数据汇总 -->
          <div v-if="importResult.failureCount > 0" class="stat-card failure-stat">
            <div class="stat-title">批次导入失败数据汇总</div>
            <div class="stat-item">
              <span class="stat-label">导入失败总笔数</span>
              <span class="stat-value">{{ importResult.failureCount }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">企业支付总金额(元)</span>
              <span class="stat-value">{{ importResult.failureEnterpriseAmount.toFixed(2) }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">总服务费</span>
              <span class="stat-value">{{ importResult.failureServiceFee.toFixed(2) }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">实发到账总金额</span>
              <span class="stat-value">{{ importResult.failureActualAmount.toFixed(2) }}</span>
            </div>
          </div>
        </div>
        
        <!-- 导入失败数据列表 -->
        <div v-if="importResult.failureCount > 0" class="failure-data">
          <el-card shadow="never" class="failure-card">
            <template #header>
              <div class="failure-header">
                <span>导入失败({{ importResult.failureData.length }}条)</span>
              </div>
            </template>
            <div class="failure-table-container">
              <el-table :data="importResult.failureData" stripe style="width: 100%">
                <el-table-column prop="name" label="姓名" width="100" />
                <el-table-column prop="idCard" label="身份证号" width="180" />
                <el-table-column prop="phone" label="手机号" width="120" />
                <el-table-column prop="account" label="收款账号" width="180" />
                <el-table-column prop="actualAmount" label="实发到账金额(元)" width="130" />
                <el-table-column prop="accountType" label="收款账号类型" width="120" />
                <el-table-column prop="enterpriseAmount" label="企业支付金额(元)" width="130" />
                <el-table-column prop="serviceFeeSingle" label="服务费(单笔)" width="100" />
                <el-table-column prop="serviceFeeRate" label="服务费(费率)" width="100" />
                <el-table-column prop="remark" label="备注" width="auto">
                  <template #default="scope">
                    <span class="error-text">{{ scope.row.errorMsg }}</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div class="failure-actions">
              <el-button type="primary" @click="downloadFailureData">下载批量打款失败Excel文件</el-button>
            </div>
          </el-card>
        </div>
        
        <!-- 操作按钮 -->
        <div class="result-actions">
          <el-button type="primary" @click="downloadFailureData" v-if="importResult.failureCount > 0">下载批量打款失败Excel文件</el-button>
          <el-button type="primary" @click="handleOneClickSettlement" v-if="importResult.successCount > 0" style="margin-left: 10px;">
            <el-icon><Check /></el-icon> 一键结算
          </el-button>
          <el-button @click="resetImport">返回</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Upload, Delete, Check, ArrowLeft } from '@element-plus/icons-vue'

const uploadRef = ref()
const fileList = ref([])
const importResult = ref(null)

// 下载模板
const downloadTemplate = () => {
  try {
    // 创建一个临时的a标签
    const link = document.createElement('a');
    // 设置模板文件的路径
    link.href = '/templates/settlement_batch_import_template.xlsx';
    // 设置下载的文件名
    link.download = '结算导入模板.xlsx';
    // 将a标签添加到文档中
    document.body.appendChild(link);
    // 触发点击事件
    link.click();
    // 下载完成后移除a标签
    document.body.removeChild(link);
    
    ElMessage.success('模板下载成功')
  } catch (error) {
    console.error('下载模板失败:', error);
    ElMessage.error('下载模板失败，请重试')
  }
}

// 文件选择变化
const handleFileChange = (file) => {
  fileList.value = [file]
}

// 清空文件
const clearFile = () => {
  fileList.value = []
}

// 格式化文件大小
const formatFileSize = (size) => {
  if (size < 1024) {
    return size + ' B'
  } else if (size < 1024 * 1024) {
    return (size / 1024).toFixed(2) + ' KB'
  } else {
    return (size / (1024 * 1024)).toFixed(2) + ' MB'
  }
}

// 开始导入
const handleImport = async () => {
  if (fileList.value.length === 0) {
    ElMessage.warning('请选择要导入的文件')
    return
  }
  
  const file = fileList.value[0]
  
  try {
    // 模拟导入过程
    ElMessage.info('正在导入，请稍候...')
    
    // 实际项目中，这里应该是调用后端接口上传文件
    // 模拟异步操作
    await new Promise(resolve => setTimeout(resolve, 2000))
    
    // 模拟导入结果 - 包含成功和失败的数据
    const successCount = 9
    const failureCount = 1
    const totalCount = successCount + failureCount
    
    importResult.value = {
      // 基本状态信息
      success: true,
      message: '导入完成',
      
      // 数量统计
      totalCount: totalCount,
      successCount: successCount,
      failureCount: failureCount,
      
      // 总金额统计
      totalEnterpriseAmount: 80580.00,
      totalServiceFee: 1580.00,
      totalActualAmount: 79000.00,
      
      // 成功数据统计
      successEnterpriseAmount: 0,
      successServiceFee: 0,
      successActualAmount: 0,
      
      // 失败数据统计
      failureEnterpriseAmount: 80580.00,
      failureServiceFee: 1580.00,
      failureActualAmount: 79000.00,
      
      // 失败详细数据
      failureData: [
        {
          name: '张三',
          idCard: '32010319870906151x',
          phone: '18652929955',
          account: '62302010022750982',
          actualAmount: 79000,
          accountType: '银行卡',
          enterpriseAmount: 80580,
          serviceFeeSingle: 0,
          serviceFeeRate: 1580,
          errorMsg: '身份证号校验失败！'
        }
      ]
    }
    
    ElMessage.success('导入完成！')
  } catch (error) {
    // 错误处理也提供完整的数据结构
    importResult.value = {
      success: false,
      message: error.message || '导入失败，请重试',
      totalCount: 0,
      successCount: 0,
      failureCount: 0,
      totalEnterpriseAmount: 0,
      totalServiceFee: 0,
      totalActualAmount: 0,
      successEnterpriseAmount: 0,
      successServiceFee: 0,
      successActualAmount: 0,
      failureEnterpriseAmount: 0,
      failureServiceFee: 0,
      failureActualAmount: 0,
      failureData: []
    }
    ElMessage.error('导入失败：' + (error.message || '未知错误'))
  }
}

// 重置导入
const resetImport = () => {
  importResult.value = null
  fileList.value = []
}

// 返回上一个界面
const goBack = () => {
  window.history.back()
}

// 下载失败数据
const downloadFailureData = () => {
  try {
    // 实际项目中，这里应该调用后端接口下载失败数据的Excel文件
    // 这里我们模拟下载功能
    ElMessage.info('正在准备下载失败数据...')
    
    // 模拟异步操作
    setTimeout(() => {
      // 模拟下载成功
      ElMessage.success('批量打款失败数据下载成功')
    }, 1000)
  } catch (error) {
    console.error('下载失败数据出错:', error)
    ElMessage.error('下载失败，请重试')
  }
}

// 一键结算功能
const handleOneClickSettlement = async () => {
  try {
    ElMessage.info('正在提交结算审核，请稍候...')
    
    // 模拟提交结算审核到管理后台
    // 实际项目中，这里应该调用后端接口
    await new Promise(resolve => setTimeout(resolve, 2000))
    
    ElMessage.success('结算审核已提交至管理后台，请等待审核')
    
    // 更新导入结果中的数据状态为"支付中"
    // 在实际项目中，这部分会由后端处理并返回更新后的数据
    
    // 显示结算审核已提交的提示
    ElMessageBox.alert(
      '结算审核已成功提交至管理后台！\n管理后台审核通过后，您将收到支付成功的通知。',
      '结算提交成功',
      {
        confirmButtonText: '确定',
        type: 'success'
      }
    )
  } catch (error) {
    console.error('一键结算失败:', error)
    ElMessage.error('结算提交失败，请重试')
  }
}

// 组件卸载时清理DOM引用，防止'Cannot read properties of null (reading 'parentNode')'错误
onUnmounted(() => {
  if (uploadRef.value) {
    uploadRef.value = null
  }
  fileList.value = []
  importResult.value = null
})
</script>

<style scoped>
.settlement-import-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  font-size: 16px;
}

.import-info {
  margin-bottom: 20px;
}

.import-info ul {
  margin: 10px 0 0 20px;
  padding: 0;
}

.import-info li {
  margin-bottom: 5px;
}

.import-area {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  align-items: center;
}

.download-btn, .upload-btn, .import-btn {
  margin-right: 10px;
}

.file-info {
  margin-bottom: 20px;
}

.import-result {
  margin-top: 20px;
}

.result-summary {
  background-color: #f6ffed;
  border: 1px solid #b7eb8f;
  border-radius: 4px;
  padding: 10px 15px;
  margin-bottom: 20px;
}

.summary-text {
  font-size: 14px;
  color: #52c41a;
}

.failure-hint {
  color: #ff4d4f;
  font-weight: bold;
}

.stat-cards {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.stat-card {
  flex: 1;
  min-width: 250px;
  padding: 15px;
  border-radius: 8px;
  color: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.total-stat {
  background-color: #1890ff;
}

.success-stat {
  background-color: #52c41a;
}

.failure-stat {
  background-color: #ff4d4f;
}

.stat-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.3);
}

.stat-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  padding: 5px 0;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

.stat-value {
  font-size: 16px;
  font-weight: bold;
}

.failure-data {
  margin-top: 20px;
}

.failure-table {
  margin-top: 10px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
}

.el-table .error-cell {
  color: #ff4d4f;
  font-weight: bold;
}

.result-actions {
  margin-top: 20px;
  text-align: center;
  padding: 20px 0;
  border-top: 1px solid #ebeef5;
}

.result-actions .el-button {
  margin: 0 10px;
  min-width: 120px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stat-cards {
    flex-direction: column;
  }
  .stat-card {
    min-width: auto;
  }
}
</style>
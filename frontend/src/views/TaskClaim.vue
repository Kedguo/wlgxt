<template>
  <div class="task-claim">
    <h2>任务认领管理</h2>
    <!-- 温馨提示 -->
    <el-alert
      title="温馨提示"
      type="info"
      :closable="false"
      description="
        1.请准确填写真实用工信息，平台会进行身份校验，校验成功才能发起签约。
        2.单次导入上限500条，签约信息提交后，个人将收到短信提醒签约。
      "
    />
    
    <el-card>
      <div class="filter-bar">
        <h3>选择任务</h3>
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="业务类型">
            <el-select v-model="searchForm.businessType" placeholder="请选择业务类型" clearable style="width: 200px;">
              <el-option label="委托服务" value="委托服务"></el-option>
              <el-option label="其他服务" value="其他服务"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="任务列表">
            <el-select v-model="searchForm.taskList" placeholder="请选择任务" clearable style="width: 300px;">
              <el-option label="《S155557601658》房源推广" value="S155557601658"></el-option>
              <el-option label="《S155557601659》数据录入" value="S155557601659"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="签约类型">
            <el-select v-model="searchForm.signType" placeholder="请选择签约类型" clearable style="width: 200px;">
              <el-option label="无感签" value="auto"></el-option>
              <el-option label="有感签" value="manual"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="创单时间">
            <el-date-picker
              v-model="searchForm.createTimeRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              clearable
            ></el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
            <el-button type="success" @click="handleExport">导出签约信息</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 签约方式区域 -->
      <div class="sign-method-section">
        <h3>签约方式</h3>
        <div class="method-content">
          <!-- 方式一：导表签约（仅在无感签时显示） -->
          <div v-if="searchForm.signType === 'auto'" class="method-item">
            <h4 class="method-title">方式一：导表签约</h4>
            <div class="import-section">
              <el-form-item label="签约文件导入：">
                <el-upload
                  class="upload-demo"
                  drag
                  action=""
                  :on-change="handleFileChange"
                  :auto-upload="false"
                  :limit="1"
                >
                  <el-icon class="el-icon--upload">
                    <i-ep-upload-filled />
                  </el-icon>
                  <div class="el-upload__text">
                    将文件拖到此处，或<em>点击上传</em>
                  </div>
                  <div class="el-upload__tip" slot="tip">
                    支持.xls, .xlsx格式文件
                  </div>
                </el-upload>
              </el-form-item>
              <a href="#" @click.prevent="downloadTemplate" class="download-link">下载签约模板.XLS</a>
            </div>
          </div>
          
          <!-- 方式二：H5网页签约（仅在有感签时显示）-->  
          <div v-if="searchForm.signType === 'manual'" class="method-item">
            <h4 class="method-title">方式二：H5网页签约</h4>
            <p class="method-desc">二维码截图发至自由职业者扫码签约</p>
            <div class="qrcode-section">
              <img 
                :src="`https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=${encodeURIComponent(baseUrl + '/mobile/task-sign.html?taskId=' + searchForm.taskList)}`" 
                alt="签约二维码" 
                class="qrcode-img" 
                @click="handleQRCodeClick"
                style="cursor: pointer;"
                title="点击打开签约页面"
              />
              <p class="qrcode-tip">点击二维码或扫码打开签约页面</p>
            </div>
          </div>
          
          <!-- 方式三：短信发送（仅在有感签时显示） -->
          <div v-if="searchForm.signType === 'manual'" class="method-item">
            <h4 class="method-title">方式三：短信发送</h4>
            <p class="method-desc">通过短信方式发送H5签约链接给自由职业者</p>
            <div class="sms-section">
              <el-input
                v-model="smsPhoneNumber"
                placeholder="请输入手机号码"
                maxlength="11"
                show-word-limit
                style="width: 300px; margin-right: 10px;"
              />
              <el-button type="primary" @click="handleSendSMS" :loading="smsSending">确认发送</el-button>
              <p v-if="smsSendStatus" :class="['sms-status', smsSendStatus === 'success' ? 'success' : 'error']">
                {{ smsSendMessage }}
              </p>
            </div>
            
            <!-- 批量发送界面 -->
            <div class="batch-section" style="margin-top: 20px; padding-top: 20px; border-top: 1px solid #ebeef5;">
              <h5 style="margin-bottom: 15px; color: #303133;">批量发送</h5>
              <el-upload
                class="upload-demo"
                drag
                action=""
                :on-change="handleBatchSmsFileChange"
                :auto-upload="false"
                :limit="1"
              >
                <el-icon class="el-icon--upload">
                  <i-ep-upload-filled />
                </el-icon>
                <div class="el-upload__text">
                  将文件拖到此处，或<em>点击上传</em>
                </div>
                <div class="el-upload__tip" slot="tip">
                  支持.xls, .xlsx格式文件
                </div>
              </el-upload>
              <div style="margin-top: 10px; display: flex; align-items: center;">
                <a href="#" @click.prevent="downloadBatchSmsTemplate" class="download-link">下载批量发送模板.XLS</a>
                <el-button 
                  type="primary" 
                  @click="handleBatchSendSMS" 
                  :loading="batchSmsSending"
                  style="margin-left: 15px;"
                  :disabled="!batchSmsFile"
                >批量发送</el-button>
              </div>
              <p v-if="batchSmsSendStatus" :class="['sms-status', batchSmsSendStatus === 'success' ? 'success' : 'error']">
                {{ batchSmsSendMessage }}
              </p>
            </div>
          </div>
          
          <!-- 方式四：微信推送（仅在有感签时显示） -->
          <div v-if="searchForm.signType === 'manual'" class="method-item">
            <h4 class="method-title">方式四：发送微信</h4>
            <p class="method-desc">通过公众号推送H5签约页面给自由职业者</p>
            <div class="wechat-section">
              <el-input
                v-model="wechatAccount"
                placeholder="请输入微信账号/手机号"
                style="width: 300px; margin-right: 10px;"
              />
              <el-button type="primary" @click="handleSendWechat" :loading="wechatSending">推送微信</el-button>
              <p v-if="wechatSendStatus" :class="['wechat-status', wechatSendStatus === 'success' ? 'success' : 'error']">
                {{ wechatSendMessage }}
              </p>
            </div>
            
            <!-- 批量发送界面 -->
            <div class="batch-section" style="margin-top: 20px; padding-top: 20px; border-top: 1px solid #ebeef5;">
              <h5 style="margin-bottom: 15px; color: #303133;">批量发送</h5>
              <el-upload
                class="upload-demo"
                drag
                action=""
                :on-change="handleBatchWechatFileChange"
                :auto-upload="false"
                :limit="1"
              >
                <el-icon class="el-icon--upload">
                  <i-ep-upload-filled />
                </el-icon>
                <div class="el-upload__text">
                  将文件拖到此处，或<em>点击上传</em>
                </div>
                <div class="el-upload__tip" slot="tip">
                  支持.xls, .xlsx格式文件
                </div>
              </el-upload>
              <div style="margin-top: 10px; display: flex; align-items: center;">
                <a href="#" @click.prevent="downloadBatchWechatTemplate" class="download-link">下载批量发送模板.XLS</a>
                <el-button 
                  type="primary" 
                  @click="handleBatchSendWechat" 
                  :loading="batchWechatSending"
                  style="margin-left: 15px;"
                  :disabled="!batchWechatFile"
                >批量推送</el-button>
              </div>
              <p v-if="batchWechatSendStatus" :class="['wechat-status', batchWechatSendStatus === 'success' ? 'success' : 'error']">
                {{ batchWechatSendMessage }}
              </p>
            </div>
          </div>
          

        </div>
      </div>

      <div class="sign-info">
        <h3>签约信息</h3>
        <el-table :data="signInfoList" style="width: 100%">
          <el-table-column prop="createTime" label="创单时间" width="150"></el-table-column>
          <el-table-column prop="freelancerName" label="姓名" width="120"></el-table-column>
          <el-table-column prop="idNumber" label="身份证号" width="180">
            <template #default="scope">
              {{ maskIdNumber(scope.row.idNumber) }}
            </template>
          </el-table-column>
          <el-table-column prop="phoneNumber" label="手机号" width="150">
            <template #default="scope">
              {{ maskPhoneNumber(scope.row.phoneNumber) }}
            </template>
          </el-table-column>
          <el-table-column prop="paymentAccount" label="支付账号" width="180"></el-table-column>
          <el-table-column prop="bankCardNumber" label="银行卡号" width="180">
            <template #default="scope">
              {{ maskBankCardNumber(scope.row.bankCardNumber) }}
            </template>
          </el-table-column>
          <el-table-column prop="defaultContactMethod" label="默认联系方式" width="150">
            <template #default="scope">
              <el-tag :type="getContactMethodType(scope.row.defaultContactMethod)">
                {{ getContactMethodName(scope.row.defaultContactMethod) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="signStatus" label="签约状态" width="120">
            <template #default="scope">
              <el-tag :type="getSignStatusColor(scope.row.signStatus)">
                {{ getSignStatusName(scope.row.signStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="companyName" label="企业名称" width="180"></el-table-column>
          <el-table-column prop="serviceProviderName" label="服务商名称" width="180"></el-table-column>
          <el-table-column prop="businessType" label="业务类型" width="120"></el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="scope">
              <el-button
                type="primary"
                size="small"
                @click="viewSignDetail(scope.row)"
              >
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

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



    <!-- 签约详情对话框 -->
    <el-dialog
      title="签约详情"
      v-model="detailDialogVisible"
      width="800px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="创单时间">{{ selectedSignInfo?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ selectedSignInfo?.freelancerName }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ selectedSignInfo?.idNumber }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ selectedSignInfo?.phoneNumber }}</el-descriptions-item>
        <el-descriptions-item label="支付账号">{{ selectedSignInfo?.paymentAccount }}</el-descriptions-item>
        <el-descriptions-item label="银行卡号">{{ selectedSignInfo?.bankCardNumber }}</el-descriptions-item>
        <el-descriptions-item label="银行名称">{{ selectedSignInfo?.bankName }}</el-descriptions-item>
        <el-descriptions-item label="默认联系方式">{{ getContactMethodName(selectedSignInfo?.defaultContactMethod) }}</el-descriptions-item>
        <el-descriptions-item label="签约状态">{{ getSignStatusName(selectedSignInfo?.signStatus) }}</el-descriptions-item>
        <el-descriptions-item label="企业名称">{{ selectedSignInfo?.companyName }}</el-descriptions-item>
        <el-descriptions-item label="服务商名称">{{ selectedSignInfo?.serviceProviderName }}</el-descriptions-item>
        <el-descriptions-item label="业务类型">{{ selectedSignInfo?.businessType }}</el-descriptions-item>
        <el-descriptions-item label="任务名称">{{ selectedSignInfo?.taskName }}</el-descriptions-item>
        <el-descriptions-item label="任务金额">{{ selectedSignInfo?.taskAmount }} 元</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import axios from '../utils/axios'
import * as XLSX from 'xlsx'

// 确保组件在挂载时执行数据加载
onMounted(() => {
  console.log('TaskClaim组件挂载成功')
  getSignInfoList()
})

// 定义组件名称，便于调试
defineExpose({
  name: 'TaskClaim'
})

// 基础URL - 使用网络IP地址确保移动设备能正确访问
// 开发环境使用固定的网络IP地址，生产环境可以根据实际情况调整
const baseUrl = ref('http://192.168.110.206:3000')

// 搜索表单
const searchForm = ref({
  businessType: '',
  taskList: '',
  signType: '',
  createTimeRange: null
})

// 短信发送相关变量
const smsPhoneNumber = ref('')
const smsSending = ref(false)
const smsSendStatus = ref('')
const smsSendMessage = ref('')

// 批量短信发送相关变量
const batchSmsFile = ref(null)
const batchSmsSending = ref(false)
const batchSmsSendStatus = ref('')
const batchSmsSendMessage = ref('')

// 微信推送相关变量
const wechatAccount = ref('')
const wechatSending = ref(false)
const wechatSendStatus = ref('')
const wechatSendMessage = ref('')

// 批量微信推送相关变量
const batchWechatFile = ref(null)
const batchWechatSending = ref(false)
const batchWechatSendStatus = ref('')
const batchWechatSendMessage = ref('')

// 签约信息列表数据
const signInfoList = ref([])

// 分页数据
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框状态
const detailDialogVisible = ref(false)

// 选中的签约信息
const selectedSignInfo = ref(null)



// 模拟数据
const mockSignInfoList = [
  {
    id: 1,
    createTime: '2025-12-05 11:21:06',
    freelancerName: '张三',
    idNumber: '320103199001011234',
    phoneNumber: '16600005555',
    paymentAccount: '6231021002759082',
    bankCardNumber: '6231021002759082',
    bankName: '中国银行',
    defaultContactMethod: '0',
    signStatus: '0',
    companyName: '南京江宁开发区产业发展中心',
    serviceProviderName: '丛马互联网人力资源有限公司',
    businessType: '委托任务',
    taskName: '数据录入任务',
    taskAmount: 1000
  },
  {
    id: 2,
    createTime: '2025-12-04 08:41:07',
    freelancerName: '李四',
    idNumber: '320121199502025678',
    phoneNumber: '13800006666',
    paymentAccount: '62177017000424349',
    bankCardNumber: '62177017000424349',
    bankName: '建设银行',
    defaultContactMethod: '1',
    signStatus: '1',
    companyName: '南京江宁开发区产业发展中心',
    serviceProviderName: '丛马互联网人力资源有限公司',
    businessType: '委托任务',
    taskName: '客服支持任务',
    taskAmount: 2000
  }
]

// 处理文件上传
const handleFileChange = (file) => {
  // 这里应该有文件类型和大小验证逻辑
  console.log('上传的文件:', file)
  ElMessage.success('文件上传成功，请点击提交按钮')
}

// 下载模板
const downloadTemplate = () => {
  // 实际项目中应该调用API下载模板
  ElMessage.info('正在下载模板...')
  // 模拟下载
  setTimeout(() => {
    ElMessage.success('模板下载成功')
  }, 1000)
}

// axios服务已在上方导入

// 获取任务列表并同步到签约信息
const syncTaskList = async () => {
  try {
    // 实际项目中调用任务服务API获取最新发布的任务
    // const taskResponse = await axios.get('/task/page', {
    //   params: {
    //     pageNum: 1,
    //     pageSize: 100, // 获取足够多的任务以便同步
    //     status: 1 // 获取进行中的任务
    //   }
    // })
    // const taskList = taskResponse.data.records
    
    // 模拟从任务服务获取数据
    console.log('正在从任务服务同步数据...')
    
    // 更新任务列表下拉选项
    // 实际项目中应该从API获取真实数据
    const mockTaskOptions = [
      { label: '《S155557601658》房源推广', value: 'S155557601658' },
      { label: '《S155557601659》数据录入', value: 'S155557601659' },
      { label: '《S155557601660》客服支持', value: 'S155557601660' }
    ]
    
    // 这里可以更新页面上的任务列表下拉选项
    console.log('任务数据同步成功:', mockTaskOptions)
    
    return mockTaskOptions
  } catch (error) {
    console.error('任务数据同步失败:', error)
    ElMessage.error('任务数据同步失败，请稍后重试')
    return []
  }
}

// 获取签约信息列表
const getSignInfoList = async () => {
  try {
    // 首先同步任务数据
    await syncTaskList()
    
    // 实际项目中调用API获取签约信息列表
    // const res = await axios.get('/task/sign/list', {
    //   params: {
    //     page: pagination.currentPage,
    //     pageSize: pagination.pageSize,
    //     ...searchForm.value
    //   }
    // })
    // signInfoList.value = res.data.records
    // pagination.total = res.data.total
    
    // 模拟数据过滤
    signInfoList.value = mockSignInfoList.filter(item => {
      let match = true
      if (searchForm.value.businessType && item.businessType !== searchForm.value.businessType) {
        match = false
      }
      // 添加任务列表过滤
      if (searchForm.value.taskList) {
        // 实际项目中这里应该根据任务ID过滤
        // 现在我们不根据taskList过滤，因为我们想要看到数据
      }
      // 添加签约类型过滤
      if (searchForm.value.signType) {
        // 实际项目中这里应该根据签约类型过滤
        // 现在我们不根据signType过滤，因为我们想要看到数据
      }
      // 时间范围过滤
      if (searchForm.value.createTimeRange && searchForm.value.createTimeRange.length === 2) {
        const itemDate = new Date(item.createTime)
        const startTime = new Date(searchForm.value.createTimeRange[0])
        const endTime = new Date(searchForm.value.createTimeRange[1])
        endTime.setHours(23, 59, 59, 999)
        if (itemDate < startTime || itemDate > endTime) {
          match = false
        }
      }
      return match
    })
    pagination.total = signInfoList.value.length
  } catch (error) {
    console.error('获取签约信息列表失败:', error)
    ElMessage.error('获取数据失败，请稍后重试')
  }
}

// 查询处理
const handleSearch = () => {
  pagination.currentPage = 1
  getSignInfoList()
}

// 重置处理
const handleReset = () => {
  searchForm.value = {
    businessType: '',
    taskList: '',
    signType: '',
    createTimeRange: null
  }
  getSignInfoList()
}

// 导出签约信息
const handleExport = async () => {
  const loading = ElLoading.service({
    lock: true,
    text: '正在导出数据，请稍候...',
    background: 'rgba(0, 0, 0, 0.7)'
  })

  try {
    // 实际项目中调用API获取导出数据
    // const res = await axios.post('/task/sign/export', searchForm.value, {
    //   responseType: 'blob'
    // })
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 准备导出数据
    const exportData = signInfoList.value.map(item => ({
      '序号': item.id,
      '灵工姓名': item.freelancerName,
      '身份证号': item.idNumber,
      '手机号': item.phoneNumber,
      '支付账号': item.paymentAccount,
      '银行卡号': item.bankCardNumber,
      '默认联系方式': getContactMethodName(item.defaultContactMethod),
      '签约状态': getSignStatusName(item.signStatus),
      '企业名称': item.companyName,
      '服务商名称': item.serviceProviderName,
      '业务类型': item.businessType,
      '创单时间': item.createTime
    }))

    // 创建工作簿和工作表
    const ws = XLSX.utils.json_to_sheet(exportData)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '签约信息')

    // 设置列宽
    const colWidths = [
      { wch: 8 },  // 序号
      { wch: 12 }, // 灵工姓名
      { wch: 20 }, // 身份证号
      { wch: 15 }, // 手机号
      { wch: 25 }, // 支付账号
      { wch: 25 }, // 银行卡号
      { wch: 12 }, // 默认联系方式
      { wch: 10 }, // 签约状态
      { wch: 30 }, // 企业名称
      { wch: 30 }, // 服务商名称
      { wch: 15 }, // 业务类型
      { wch: 20 }  // 创单时间
    ]
    ws['!cols'] = colWidths

    // 导出Excel文件
    const fileName = `签约信息_${new Date().toLocaleDateString().replace(/\//g, '-')}.xlsx`
    XLSX.writeFile(wb, fileName)
    
    ElMessage.success('签约信息导出成功！')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('签约信息导出失败，请重试')
  } finally {
    loading.close()
  }
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.pageSize = size
  getSignInfoList()
}

// 当前页码变化
const handleCurrentChange = (current) => {
  pagination.currentPage = current
  getSignInfoList()
}

// 查看签约详情
const viewSignDetail = (signInfo) => {
  selectedSignInfo.value = signInfo
  detailDialogVisible.value = true
}

// 处理二维码点击事件
const handleQRCodeClick = () => {
  if (!searchForm.value.taskList) {
    ElMessage.warning('请先选择任务')
    return
  }
  
  if (typeof window !== 'undefined') {
    const url = `${baseUrl.value}/mobile/task-sign.html?taskId=${searchForm.value.taskList}`
    window.open(url, '_blank')
  }
}

// 处理短信发送
const handleSendSMS = async () => {
  if (!searchForm.value.taskList) {
    ElMessage.warning('请先选择任务')
    return
  }
  
  if (!smsPhoneNumber.value) {
    ElMessage.warning('请输入手机号码')
    return
  }
  
  // 简单的手机号验证
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(smsPhoneNumber.value)) {
    ElMessage.warning('请输入有效的手机号码')
    return
  }
  
  smsSending.value = true
  smsSendStatus.value = ''
  
  try {
    // 构建H5签约链接
    const signUrl = `${baseUrl.value}/mobile/task-sign.html?taskId=${searchForm.value.taskList}`
    
    // 实际项目中调用短信发送API
    // const res = await axios.post('/task/sign/send-sms', {
    //   phoneNumber: smsPhoneNumber.value,
    //   taskId: searchForm.value.taskList,
    //   signUrl: signUrl
    // })
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 1500))
    
    // 模拟成功响应
    smsSendStatus.value = 'success'
    smsSendMessage.value = `短信已成功发送至 ${smsPhoneNumber.value}，请查收并点击链接完成签约`
    ElMessage.success('短信发送成功')
    
    // 3秒后清除状态
    setTimeout(() => {
      smsSendStatus.value = ''
      smsSendMessage.value = ''
    }, 3000)
  } catch (error) {
    console.error('短信发送失败:', error)
    smsSendStatus.value = 'error'
    smsSendMessage.value = '短信发送失败，请稍后重试'
    ElMessage.error('短信发送失败')
  } finally {
    smsSending.value = false
  }
}

// 处理批量短信文件上传
const handleBatchSmsFileChange = (file) => {
  // 检查文件类型
  const isValidType = file.name.endsWith('.xls') || file.name.endsWith('.xlsx')
  if (!isValidType) {
    ElMessage.warning('请上传.xls或.xlsx格式的文件')
    return
  }
  
  // 检查文件大小（5MB限制）
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('文件大小不能超过5MB')
    return
  }
  
  batchSmsFile.value = file
  ElMessage.success('文件上传成功')
}

// 下载批量短信发送模板
const downloadBatchSmsTemplate = () => {
  ElMessage.info('正在下载批量发送模板...')
  
  // 模拟下载
  setTimeout(() => {
    ElMessage.success('批量发送模板下载成功')
  }, 1000)
}

// 批量发送短信
const handleBatchSendSMS = async () => {
  if (!searchForm.value.taskList) {
    ElMessage.warning('请先选择任务')
    return
  }
  
  if (!batchSmsFile.value) {
    ElMessage.warning('请先上传批量发送文件')
    return
  }
  
  batchSmsSending.value = true
  batchSmsSendStatus.value = ''
  
  try {
    // 构建H5签约链接
    const signUrl = `${baseUrl.value}/mobile/task-sign.html?taskId=${searchForm.value.taskList}`
    
    // 实际项目中调用批量短信发送API
    // const formData = new FormData()
    // formData.append('file', batchSmsFile.value)
    // formData.append('taskId', searchForm.value.taskList)
    // formData.append('signUrl', signUrl)
    // const res = await axios.post('/task/sign/batch-send-sms', formData)
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 2000))
    
    // 模拟成功响应
    batchSmsSendStatus.value = 'success'
    batchSmsSendMessage.value = `批量短信发送成功，已根据上传文件向目标用户发送签约链接`
    ElMessage.success('批量短信发送成功')
    
    // 5秒后清除状态
    setTimeout(() => {
      batchSmsSendStatus.value = ''
      batchSmsSendMessage.value = ''
      batchSmsFile.value = null
    }, 5000)
  } catch (error) {
    console.error('批量短信发送失败:', error)
    batchSmsSendStatus.value = 'error'
    batchSmsSendMessage.value = '批量短信发送失败，请稍后重试'
    ElMessage.error('批量短信发送失败')
  } finally {
    batchSmsSending.value = false
  }
}

// 处理批量微信文件上传
const handleBatchWechatFileChange = (file) => {
  // 检查文件类型
  const isValidType = file.name.endsWith('.xls') || file.name.endsWith('.xlsx')
  if (!isValidType) {
    ElMessage.warning('请上传.xls或.xlsx格式的文件')
    return
  }
  
  // 检查文件大小（5MB限制）
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('文件大小不能超过5MB')
    return
  }
  
  batchWechatFile.value = file
  ElMessage.success('文件上传成功')
}

// 下载批量微信推送模板
const downloadBatchWechatTemplate = () => {
  ElMessage.info('正在下载批量推送模板...')
  
  // 模拟下载
  setTimeout(() => {
    ElMessage.success('批量推送模板下载成功')
  }, 1000)
}

// 批量推送微信
const handleBatchSendWechat = async () => {
  if (!searchForm.value.taskList) {
    ElMessage.warning('请先选择任务')
    return
  }
  
  if (!batchWechatFile.value) {
    ElMessage.warning('请先上传批量推送文件')
    return
  }
  
  batchWechatSending.value = true
  batchWechatSendStatus.value = ''
  
  try {
    // 构建H5签约链接
    const signUrl = `${baseUrl.value}/mobile/task-sign.html?taskId=${searchForm.value.taskList}`
    
    // 实际项目中调用批量微信推送API
    // const formData = new FormData()
    // formData.append('file', batchWechatFile.value)
    // formData.append('taskId', searchForm.value.taskList)
    // formData.append('signUrl', signUrl)
    // const res = await axios.post('/task/sign/batch-send-wechat', formData)
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 2000))
    
    // 模拟成功响应
    batchWechatSendStatus.value = 'success'
    batchWechatSendMessage.value = `批量微信推送成功，已根据上传文件向目标用户推送签约链接`
    ElMessage.success('批量微信推送成功')
    
    // 5秒后清除状态
    setTimeout(() => {
      batchWechatSendStatus.value = ''
      batchWechatSendMessage.value = ''
      batchWechatFile.value = null
    }, 5000)
  } catch (error) {
    console.error('批量微信推送失败:', error)
    batchWechatSendStatus.value = 'error'
    batchWechatSendMessage.value = '批量微信推送失败，请稍后重试'
    ElMessage.error('批量微信推送失败')
  } finally {
    batchWechatSending.value = false
  }
}

// 处理微信推送
const handleSendWechat = async () => {
  if (!searchForm.value.taskList) {
    ElMessage.warning('请先选择任务')
    return
  }
  
  if (!wechatAccount.value) {
    ElMessage.warning('请输入微信账号或手机号')
    return
  }
  
  wechatSending.value = true
  wechatSendStatus.value = ''
  
  try {
    // 构建H5签约链接
    const signUrl = `${baseUrl.value}/mobile/task-sign.html?taskId=${searchForm.value.taskList}`
    
    // 实际项目中调用微信推送API
    // const res = await axios.post('/task/sign/send-wechat', {
    //   wechatAccount: wechatAccount.value,
    //   taskId: searchForm.value.taskList,
    //   signUrl: signUrl
    // })
    
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 1500))
    
    // 模拟成功响应
    wechatSendStatus.value = 'success'
    wechatSendMessage.value = `已成功推送至微信账号 ${wechatAccount.value}，请查收并点击链接完成签约`
    ElMessage.success('微信推送成功')
    
    // 3秒后清除状态
    setTimeout(() => {
      wechatSendStatus.value = ''
      wechatSendMessage.value = ''
    }, 3000)
  } catch (error) {
    console.error('微信推送失败:', error)
    wechatSendStatus.value = 'error'
    wechatSendMessage.value = '微信推送失败，请稍后重试'
    ElMessage.error('微信推送失败')
  } finally {
    wechatSending.value = false
  }
}



// 获取联系方式名称
const getContactMethodName = (method) => {
  const methodMap = {
    '0': '银行卡',
    '1': '支付宝'
  }
  return methodMap[method] || '未知'
}

// 获取签约状态名称
const getSignStatusName = (status) => {
  const statusMap = {
    'pending': '待签约',
    'signed': '已签约',
    'invalid': '已失效',
    '0': '待签约',
    '1': '已签约',
    '2': '已失效',
    0: '待签约',
    1: '已签约',
    2: '已完成',
    3: '已取消'
  }
  return statusMap[status] || '未知'
}

// 获取联系方式类型
const getContactMethodType = (method) => {
  const typeMap = {
    '0': 'primary',
    '1': 'success'
  }
  return typeMap[method] || 'info'
}

// 获取签约状态颜色
const getSignStatusColor = (status) => {
  const colorMap = {
    0: 'warning',
    1: 'primary',
    2: 'success',
    3: 'danger'
  }
  return colorMap[status] || 'info'
}

// 身份证号脱敏
const maskIdNumber = (idNumber) => {
  if (!idNumber) return ''
  return idNumber.replace(/(\d{6})\d{8}(\d{4})/, '$1********$2')
}

// 手机号脱敏
const maskPhoneNumber = (phoneNumber) => {
  if (!phoneNumber) return ''
  return phoneNumber.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// 银行卡号脱敏
const maskBankCardNumber = (bankCardNumber) => {
  if (!bankCardNumber) return ''
  return bankCardNumber.replace(/(\d{4})\d*(\d{4})/, '$1**********$2')
}

// 页面加载时获取签约信息列表
onMounted(async () => {
  // 保持使用网络IP地址，不再使用window.location.origin
  // 这样移动设备扫描二维码时才能正确访问
  baseUrl.value = 'http://192.168.110.206:3000'
  
  // 初始加载时同步任务数据并获取签约信息列表
  await getSignInfoList()
  
  // 设置定时刷新，确保数据实时同步
  const refreshInterval = setInterval(() => {
    console.log('定时同步任务数据...')
    getSignInfoList()
  }, 300000) // 每5分钟自动刷新一次
  
  // 组件卸载时清除定时器和引用
  onUnmounted(() => {
    clearInterval(refreshInterval)
    // 清理文件上传相关引用，防止DOM引用错误
    fileList.value = []
    smsContent.value = ''
    wechatContent.value = ''
    baseUrl.value = ''
  })
})
</script>

<style scoped>
.task-claim {
  padding: 20px;
}

.filter-bar {
  margin-bottom: 20px;
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
}

.sign-method-section {
  margin-bottom: 20px;
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
}

.filter-bar h3,
.sign-method-section h3,
.sign-info h3 {
  margin: 0 0 15px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 500;
}

.method-content {
  display: flex;
  flex-wrap: wrap;
  gap: 30px;
}

.method-item {
  flex: 1;
  min-width: 300px;
  padding: 15px;
  background-color: #fafafa;
  border-radius: 4px;
  border-left: 3px solid #409EFF;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.method-item:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.sms-section,
.wechat-section {
  margin-top: 15px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

.sms-status,
.wechat-status {
  margin-top: 10px;
  padding: 8px 12px;
  border-radius: 4px;
  font-size: 14px;
  width: 100%;
}

.sms-status.success,
.wechat-status.success {
  background-color: #f0f9eb;
  color: #67c23a;
  border: 1px solid #e1f3d8;
}

.sms-status.error,
.wechat-status.error {
  background-color: #fef0f0;
  color: #f56c6c;
  border: 1px solid #fde2e2;
}

.method-title {
  color: #f56c6c;
  font-size: 16px;
  margin-bottom: 20px;
  font-weight: 500;
}

.method-desc {
  margin-bottom: 20px;
  color: #606266;
}

.import-section {
  text-align: center;
}

.download-link {
  color: #409eff;
  text-decoration: none;
  font-size: 14px;
  display: inline-block;
  margin-top: 10px;
}

.download-link:hover {
  text-decoration: underline;
}

.qrcode-section {
  text-align: center;
  margin-top: 20px;
}

.qrcode-img {
  width: 200px;
  height: 200px;
  border: 1px solid #ebeef5;
  padding: 10px;
}

.sign-info {
  margin-top: 20px;
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

:deep(.el-alert__description) {
  white-space: pre-line;
}

:deep(.el-table) {
  margin-top: 10px;
}

:deep(.el-table__header th) {
  background-color: #f5f7fa;
  font-weight: 500;
}

:deep(.el-button--primary) {
  background-color: #409eff;
}

:deep(.el-date-editor) {
  width: 240px;
}

:deep(.el-upload-dragger) {
  width: 100% !important;
  max-width: 400px;
  margin: 0 auto;
}
</style>
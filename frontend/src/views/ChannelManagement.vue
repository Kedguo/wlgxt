<template>
  <div class="channel-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>渠道管理</h2>
          <div class="header-buttons">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> 新增渠道
            </el-button>
            <el-button @click="handleBatchImport">
              <el-icon><Upload /></el-icon> 批量导入
            </el-button>
            <el-button @click="handleApproveList">
              <el-icon><Check /></el-icon> 注册审核
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 渠道列表 -->
      <el-table :data="channelList" style="width: 100%">
        <el-table-column prop="id" label="渠道ID" width="80" />
        <el-table-column prop="name" label="渠道名称" />
        <el-table-column prop="channelType" label="渠道类型" width="120">
          <template #default="scope">
            <el-tag :type="getChannelTypeTag(scope.row.channelType)">
              {{ getChannelTypeText(scope.row.channelType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="渠道编码" width="120" />
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="settlementPrice" label="结算价格" width="120">
          <template #default="scope">
            {{ scope.row.settlementPrice.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="profitRatio" label="利润比例" width="120">
          <template #default="scope">
            {{ scope.row.profitRatio.toFixed(2) }}%
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status ? 'success' : 'danger'">
              {{ scope.row.status ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enterpriseCount" label="归属企业数" width="120" />
        <el-table-column prop="totalCommission" label="累计佣金(元)" width="120">
          <template #default="scope">
            {{ scope.row.totalCommission.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button-group>
              <el-button type="primary" size="small" @click="handleEdit(scope.row)">
                <el-icon><Edit /></el-icon> 编辑
              </el-button>
              <el-button type="warning" size="small" @click="handleAssignEnterprise(scope.row)">
                <el-icon><User /></el-icon> 企业归属
              </el-button>
              <el-button :type="scope.row.allowRegister ? 'warning' : 'info'" size="small" @click="toggleRegister(scope.row)">
                <el-icon><SwitchButton /></el-icon> {{ scope.row.allowRegister ? '关闭注册' : '开放注册' }}
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row)">
                <el-icon><Delete /></el-icon> 删除
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 新增/编辑渠道弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑渠道' : '新增渠道'"
      width="500px"
    >
      <el-form :model="channelForm" :rules="rules" ref="channelFormRef" label-width="100px">
        <el-form-item label="渠道名称" prop="name">
          <el-input v-model="channelForm.name" placeholder="请输入渠道名称" />
        </el-form-item>
        <el-form-item label="渠道类型" prop="channelType">
          <el-select v-model="channelForm.channelType" placeholder="请选择渠道类型">
            <el-option label="代理商" value="agent" />
            <el-option label="BD" value="bd" />
            <el-option label="合作方" value="partner" />
          </el-select>
        </el-form-item>
        <el-form-item label="渠道编码" prop="code">
          <el-input v-model="channelForm.code" placeholder="请输入渠道编码" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="channelForm.contactPerson" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="channelForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="channelForm.email" placeholder="请输入邮箱地址" />
        </el-form-item>
        <el-form-item label="结算价格" prop="settlementPrice">
          <el-input-number v-model="channelForm.settlementPrice" :min="0" :step="0.01" placeholder="请输入结算价格" style="width: 100%" />
        </el-form-item>
        <el-form-item label="利润比例(%)" prop="profitRatio">
          <el-input-number v-model="channelForm.profitRatio" :min="0" :max="100" :step="0.01" placeholder="请输入利润比例" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="channelForm.status" />
        </el-form-item>
        <el-form-item label="是否开放注册">
          <el-switch v-model="channelForm.allowRegister" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 企业归属分配弹窗 -->
    <el-dialog
      v-model="assignDialogVisible"
      title="企业归属分配"
      width="800px"
    >
      <div class="assign-container">
        <div class="assign-header">
          <h3>渠道：{{ selectedChannel?.name }}</h3>
          <div class="assign-header-buttons">
            <el-button type="primary" @click="handleBatchImportEnterprise">
              <el-icon><Upload /></el-icon> 批量导入企业
            </el-button>
            <el-button @click="handleBatchExportEnterprise">
              <el-icon><Download /></el-icon> 导出已分配企业
            </el-button>
          </div>
        </div>
        
        <div class="assign-content">
          <el-transfer
            v-model="transferValue"
            :data="enterpriseOptions"
            :titles="['可选企业', '已分配企业']"
            :props="{
              key: 'id',
              label: 'name'
            }"
            :filterable="true"
            filter-placeholder="请输入企业名称"
            style="width: 100%"
          />
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="assignDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleConfirmAssign">确定分配</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 渠道注册审核弹窗 -->
    <el-dialog
      v-model="approveDialogVisible"
      title="渠道注册审核"
      width="700px"
    >
      <el-table :data="pendingChannels" style="width: 100%">
        <el-table-column prop="id" label="申请ID" width="80" />
        <el-table-column prop="name" label="渠道名称" />
        <el-table-column prop="channelType" label="渠道类型" width="120">
          <template #default="scope">
            {{ getChannelTypeText(scope.row.channelType) }}
          </template>
        </el-table-column>
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="applyTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button-group>
              <el-button type="success" size="small" @click="handleApprove(scope.row)">
                <el-icon><Check /></el-icon> 审核通过
              </el-button>
              <el-button type="danger" size="small" @click="handleReject(scope.row)">
                <el-icon><Delete /></el-icon> 拒绝
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
    
    <!-- 批量导入弹窗 -->
    <el-dialog
      v-model="batchImportDialogVisible"
      title="批量导入渠道"
      width="500px"
    >
      <el-upload
        ref="uploadRef"
        action="/api/upload/channel"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :file-list="fileList"
        :auto-upload="false"
        accept=".xlsx, .xls"
      >
        <el-button type="primary" slot="trigger">
          <el-icon><Upload /></el-icon> 选择文件
        </el-button>
        <template #tip>
          <div class="el-upload__tip">
            请上传Excel文件，支持.xlsx和.xls格式
            <el-button type="text" size="small" @click="handleDownloadTemplate">下载模板</el-button>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="batchImportDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="uploadRef.submit()">开始上传</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onUnmounted } from 'vue'
import { Plus, Edit, Delete, Upload, User, Check, Download, SwitchButton } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 模拟渠道数据
const channelList = ref([
  { id: 1, name: '渠道A', channelType: 'agent', code: 'CHANNEL_A', contactPerson: '张三', contactPhone: '13800138000', email: 'zhangsan@example.com', settlementPrice: 100.00, profitRatio: 20.00, status: true, allowRegister: true, createTime: '2023-01-01 10:00:00', enterpriseCount: 15, totalCommission: 58000.50 },
  { id: 2, name: '渠道B', channelType: 'bd', code: 'CHANNEL_B', contactPerson: '李四', contactPhone: '13800138001', email: 'lisi@example.com', settlementPrice: 150.00, profitRatio: 15.00, status: true, allowRegister: false, createTime: '2023-01-02 11:00:00', enterpriseCount: 8, totalCommission: 32000.75 },
  { id: 3, name: '渠道C', channelType: 'partner', code: 'CHANNEL_C', contactPerson: '王五', contactPhone: '13800138002', email: 'wangwu@example.com', settlementPrice: 200.00, profitRatio: 25.00, status: false, allowRegister: false, createTime: '2023-01-03 12:00:00', enterpriseCount: 0, totalCommission: 0.00 }
])

// 弹窗相关
const dialogVisible = ref(false)
const assignDialogVisible = ref(false)
const approveDialogVisible = ref(false)
const batchImportDialogVisible = ref(false)
const isEdit = ref(false)
const channelFormRef = ref()
const selectedChannel = ref(null)
const uploadRef = ref()
const fileList = ref([])

// 渠道表单
const channelForm = reactive({
  id: null,
  name: '',
  channelType: 'agent',
  code: '',
  contactPerson: '',
  contactPhone: '',
  email: '',
  settlementPrice: 0,
  profitRatio: 0,
  status: true,
  allowRegister: false
})

// 表单验证规则
const rules = reactive({
  name: [
    { required: true, message: '请输入渠道名称', trigger: 'blur' },
    { min: 2, max: 20, message: '渠道名称长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  channelType: [
    { required: true, message: '请选择渠道类型', trigger: 'change' }
  ],
  code: [
    { required: true, message: '请输入渠道编码', trigger: 'blur' },
    { pattern: /^[A-Z_]+$/, message: '渠道编码只能包含大写字母和下划线', trigger: 'blur' }
  ],
  contactPerson: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  settlementPrice: [
    { required: true, message: '请输入结算价格', trigger: 'blur' },
    { type: 'number', message: '结算价格必须为数字', trigger: 'change' },
    { min: 0, message: '结算价格不能小于0', trigger: 'change' }
  ],
  profitRatio: [
    { required: true, message: '请输入利润比例', trigger: 'blur' },
    { type: 'number', message: '利润比例必须为数字', trigger: 'change' },
    { min: 0, max: 100, message: '利润比例必须在0-100之间', trigger: 'change' }
  ]
})

// 企业归属相关
const enterpriseOptions = ref([
  { id: 1, name: '企业1', key: 1 },
  { id: 2, name: '企业2', key: 2 },
  { id: 3, name: '企业3', key: 3 },
  { id: 4, name: '企业4', key: 4 },
  { id: 5, name: '企业5', key: 5 }
])

const transferValue = ref([])

// 待审核渠道
const pendingChannels = ref([
  { id: 1001, name: '渠道D', channelType: 'agent', contactPerson: '赵六', contactPhone: '13800138003', email: 'zhaoliu@example.com', settlementPrice: 120.00, profitRatio: 18.00, applyTime: '2023-01-10 14:30:00' },
  { id: 1002, name: '渠道E', channelType: 'partner', contactPerson: '孙七', contactPhone: '13800138004', email: 'sunqi@example.com', settlementPrice: 180.00, profitRatio: 22.00, applyTime: '2023-01-11 10:20:00' }
])

// 新增渠道
const handleAdd = () => {
  isEdit.value = false
  channelForm.id = null
  channelForm.name = ''
  channelForm.channelType = 'agent'
  channelForm.code = ''
  channelForm.contactPerson = ''
  channelForm.contactPhone = ''
  channelForm.email = ''
  channelForm.settlementPrice = 0
  channelForm.profitRatio = 0
  channelForm.status = true
  channelForm.allowRegister = false
  dialogVisible.value = true
}

// 编辑渠道
const handleEdit = (row) => {
  isEdit.value = true
  selectedChannel.value = row
  channelForm.id = row.id
  channelForm.name = row.name
  channelForm.channelType = row.channelType
  channelForm.code = row.code
  channelForm.contactPerson = row.contactPerson
  channelForm.contactPhone = row.contactPhone
  channelForm.email = row.email
  channelForm.settlementPrice = row.settlementPrice
  channelForm.profitRatio = row.profitRatio
  channelForm.status = row.status
  channelForm.allowRegister = row.allowRegister
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = () => {
  channelFormRef.value.validate((valid) => {
    if (valid) {
      if (isEdit.value) {
        // 编辑渠道
        const index = channelList.value.findIndex(item => item.id === channelForm.id)
        if (index !== -1) {
          channelList.value[index] = { ...channelList.value[index], ...channelForm }
          ElMessage.success('渠道编辑成功')
        }
      } else {
        // 新增渠道
        const newChannel = {
          ...channelForm,
          id: Date.now(),
          createTime: new Date().toISOString().slice(0, 19).replace('T', ' '),
          enterpriseCount: 0,
          totalCommission: 0.00
        }
        channelList.value.push(newChannel)
        ElMessage.success('渠道新增成功')
      }
      dialogVisible.value = false
    }
  })
}

// 企业归属分配
const handleAssignEnterprise = (row) => {
  selectedChannel.value = row
  // 模拟已分配的企业
  transferValue.value = [1, 3] // 假设渠道已有企业1和企业3
  assignDialogVisible.value = true
}

// 确认分配企业
const handleConfirmAssign = () => {
  // 这里可以处理企业分配逻辑
  ElMessage.success('企业分配成功')
  // 更新渠道的归属企业数
  if (selectedChannel.value) {
    selectedChannel.value.enterpriseCount = transferValue.value.length
  }
  assignDialogVisible.value = false
}

// 批量导入企业
const handleBatchImportEnterprise = () => {
  ElMessage.info('批量导入企业功能开发中')
}

// 批量导出企业
const handleBatchExportEnterprise = () => {
  ElMessage.info('批量导出企业功能开发中')
}

// 批量导入渠道
const handleBatchImport = () => {
  batchImportDialogVisible.value = true
}

// 上传成功
const handleUploadSuccess = (response, file, fileList) => {
  ElMessage.success('文件上传成功')
  // 处理导入结果
  if (response.success) {
    ElMessage.success(`成功导入${response.successCount}条渠道数据`)
    if (response.failedCount > 0) {
      ElMessage.warning(`有${response.failedCount}条数据导入失败，请查看日志`)
    }
    // 刷新渠道列表
    // refreshChannelList()
  } else {
    ElMessage.error('导入失败：' + response.message)
  }
  batchImportDialogVisible.value = false
}

// 上传失败
const handleUploadError = (error, file, fileList) => {
  ElMessage.error('文件上传失败')
}

// 下载模板
const handleDownloadTemplate = () => {
  ElMessage.info('下载模板功能开发中')
}

// 切换注册状态
const toggleRegister = (row) => {
  row.allowRegister = !row.allowRegister
  ElMessage.success(`已${row.allowRegister ? '开放' : '关闭'}渠道${row.name}的自助注册`)
}

// 注册审核列表
const handleApproveList = () => {
  approveDialogVisible.value = true
}

// 审核通过
const handleApprove = (row) => {
  ElMessageBox.confirm(
    `确定要审核通过渠道「${row.name}」的注册申请吗？`,
    '审核确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(() => {
    // 移除待审核列表
    const index = pendingChannels.value.findIndex(item => item.id === row.id)
    if (index !== -1) {
      pendingChannels.value.splice(index, 1)
    }
    // 添加到渠道列表
     const newChannel = {
       ...row,
       id: Date.now(),
       code: 'CHANNEL_' + Math.random().toString(36).substr(2, 9).toUpperCase(),
       status: true,
       allowRegister: false,
       createTime: new Date().toISOString().slice(0, 19).replace('T', ' '),
       enterpriseCount: 0,
       totalCommission: 0.00
     }
    channelList.value.push(newChannel)
    ElMessage.success('渠道审核通过')
  }).catch(() => {
    ElMessage.info('已取消审核')
  })
}

// 拒绝申请
const handleReject = (row) => {
  ElMessageBox.confirm(
    `确定要拒绝渠道「${row.name}」的注册申请吗？`,
    '拒绝确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 移除待审核列表
    const index = pendingChannels.value.findIndex(item => item.id === row.id)
    if (index !== -1) {
      pendingChannels.value.splice(index, 1)
    }
    ElMessage.success('渠道申请已拒绝')
  }).catch(() => {
    ElMessage.info('已取消拒绝')
  })
}

// 删除渠道
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除渠道「${row.name}」吗？删除后无法恢复。`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    const index = channelList.value.findIndex(item => item.id === row.id)
    if (index !== -1) {
      channelList.value.splice(index, 1)
      ElMessage.success('渠道删除成功')
    }
  }).catch(() => {
    ElMessage.info('已取消删除')
  })
}

// 获取渠道类型标签
const getChannelTypeTag = (type) => {
  switch(type) {
    case 'agent': return 'primary'
    case 'bd': return 'success'
    case 'partner': return 'warning'
    default: return ''
  }
}

// 获取渠道类型文本
const getChannelTypeText = (type) => {
  switch(type) {
    case 'agent': return '代理商'
    case 'bd': return 'BD'
    case 'partner': return '合作方'
    default: return ''
  }
}

// 组件卸载时清理引用，防止DOM引用错误
onUnmounted(() => {
  if (uploadRef.value) {
    uploadRef.value = null
  }
  fileList.value = []
  selectedChannel.value = null
})
</script>

<style scoped>
.channel-management-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: bold;
}

.header-buttons {
  display: flex;
  gap: 10px;
}

.assign-container {
  padding: 10px 0;
}

.assign-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.assign-header-buttons {
  display: flex;
  gap: 10px;
}

.assign-header h3 {
  margin: 0;
  font-size: 16px;
}

.el-upload__tip {
  margin-top: 10px;
}
</style>
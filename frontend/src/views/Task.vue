<template>
  <div class="task">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>灵工任务管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><plus /></el-icon>
            发布任务
          </el-button>
        </div>
      </template>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-filter">
        <el-form :model="searchForm" label-width="80px">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :lg="6">
              <el-form-item label="创建时间:" prop="startTime">
                <el-date-picker
                  v-model="searchForm.startTime"
                  type="datetime"
                  placeholder="请选择开始时间"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  clearable
                />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
              <el-form-item label="" prop="endTime">
                <el-date-picker
                  v-model="searchForm.endTime"
                  type="datetime"
                  placeholder="请选择结束时间"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  clearable
                />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
              <el-form-item label="任务编号:" prop="taskId">
                <el-input
                  v-model="searchForm.taskId"
                  placeholder="请输入任务编号"
                  clearable
                />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
              <el-form-item label="任务标题:" prop="taskTitle">
                <el-input
                  v-model="searchForm.taskTitle"
                  placeholder="请输入任务标题"
                  clearable
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :xs="24" :sm="12" :lg="6">
              <el-form-item label="任务状态:" prop="status">
                <el-select
                  v-model="searchForm.status"
                  placeholder="请选择任务状态"
                  clearable
                >
                  <el-option label="待发布" value="0" />
                  <el-option label="进行中" value="1" />
                  <el-option label="已完成" value="2" />
                  <el-option label="已取消" value="3" />
                  <el-option label="已下架" value="4" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
              <div class="filter-buttons">
                <el-button type="primary" @click="handleFormSubmit('search')">
                  <el-icon><search /></el-icon>
                  查询
                </el-button>
                <el-button @click="handleReset">
                  <el-icon><refresh-right /></el-icon>
                  重置
                </el-button>
              </div>
            </el-col>
          </el-row>
        </el-form>
      </div>
      
      <!-- 数据表格 -->
      <div class="table-container">
        <el-table
          :data="taskList"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column prop="taskName" label="任务名称" min-width="180" />
          <el-table-column prop="taskType" label="任务类型" min-width="100">
            <template #default="scope">
              {{ getStatusName(scope.row.taskType, 'taskType') || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="taskAmount" label="任务金额" width="120">
            <template #default="scope">
              {{ scope.row.taskAmount || 0 }}
            </template>
          </el-table-column>
          <el-table-column prop="companyName" label="发布企业" min-width="180" />
          <el-table-column prop="settlementCycle" label="结算周期" min-width="120">
            <template #default="scope">
              {{ scope.row.settlementCycle || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="任务状态" width="100">
            <template #default="scope">
              {{ getStatusName(scope.row.status, 'taskStatus') || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                详情
              </el-button>
              <el-button type="danger" size="small" @click="handleDownTask(scope.row)">
                下架
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 继续执行任务对话框 -->
      <el-dialog 
        v-model="continueDialogVisible" 
        title="继续执行任务" 
        width="700px"
        :close-on-click-modal="false"
      >
        <div class="task-info-summary">
          <h3>当次任务发布内容（已固定，无需重新填写）</h3>
          <el-alert 
            title="任务内容已固定，仅需上传新的任务认领单" 
            type="info" 
            show-icon
            :closable="false"
            style="margin-bottom: 20px;"
          ></el-alert>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="任务名称">{{ currentTask.taskName }}</el-descriptions-item>
            <el-descriptions-item label="任务类型">{{ getStatusName(currentTask.taskType, 'taskType') }}</el-descriptions-item>
            <el-descriptions-item label="发布企业">{{ currentTask.companyName }}</el-descriptions-item>
            <el-descriptions-item label="任务金额">{{ currentTask.taskAmount }} 元</el-descriptions-item>
            <el-descriptions-item label="结算周期">{{ currentTask.settlementCycle }}</el-descriptions-item>
            <el-descriptions-item label="任务描述">{{ currentTask.taskDescription }}</el-descriptions-item>
            <el-descriptions-item label="开始时间">{{ currentTask.startTime }}</el-descriptions-item>
            <el-descriptions-item label="结束时间">{{ currentTask.endTime }}</el-descriptions-item>
            <el-descriptions-item label="验收时间">{{ currentTask.acceptanceTime }}</el-descriptions-item>
            <el-descriptions-item label="灵工人员">{{ currentTask.freelancerName }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="upload-section">
          <h3>上传新任务认领单（结算单）</h3>
          <el-alert 
            title="重要提示：任务认领单和结算单为同一个表格，必须包含完整的结算信息" 
            type="warning" 
            show-icon
            :closable="false"
            style="margin-bottom: 15px;"
          ></el-alert>
          <el-card shadow="hover" style="margin-bottom: 15px;">
            <template #header>
              <div class="card-header">
                <span>表格格式要求</span>
              </div>
            </template>
            <ul style="margin: 0; padding-left: 20px;">
              <li style="margin-bottom: 5px;">必须包含以下列：姓名、身份证号、手机号、收款账号、实发金额(元)、收款类型</li>
              <li style="margin-bottom: 5px;">实发金额(元)字段必须保留2位小数，如：79000.00</li>
              <li style="margin-bottom: 5px;">收款类型支持：支付宝/银行卡</li>
              <li style="margin-bottom: 5px;">所有信息必须完整填写，不可留空</li>
            </ul>
          </el-card>
          <el-upload
            class="upload-demo"
            :action="''"
            :on-preview="handleFilePreview"
            :on-remove="handleFileRemove"
            :on-change="handleFileChange"
            :before-upload="beforeFileUpload"
            :auto-upload="false"
            accept=".xlsx,.xls"
            ref="uploadRef"
            drag
          >
            <div class="el-upload__dragger">
              <el-icon class="el-icon--upload"><upload-filled></upload-filled></el-icon>
              <p class="el-upload__text">点击或拖拽文件到此区域上传</p>
              <p class="el-upload__hint">支持单个 xlsx/xls 文件上传，文件大小不超过2MB</p>
            </div>
          </el-upload>
        </div>
        <template #footer>
          <el-button @click="continueDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitContinueTask">提交认领单</el-button>
        </template>
      </el-dialog>
      
      <!-- 分页区域 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="pagination.pageSizes"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 任务详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
    >
      <el-form
        :model="form"
        label-width="120px"
        :rules="validationRules"
        ref="formRef"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="任务名称" prop="taskName">
              <el-input v-model="form.taskName" placeholder="请输入任务名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务类型" prop="taskType">
              <el-select v-model="form.taskType" placeholder="请选择任务类型">
                <el-option label="按日结算" value="1" />
                <el-option label="按周结算" value="2" />
                <el-option label="按月结算" value="3" />
                <el-option label="按项目结算" value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发布企业" prop="companyId">
              <el-select v-model="form.companyId" placeholder="请选择发布企业">
                <el-option
                  v-for="company in companyOptions"
                  :key="company.id"
                  :label="company.companyName"
                  :value="company.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务金额" prop="taskAmount">
              <el-input v-model.number="form.taskAmount" placeholder="请输入任务金额" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                placeholder="选择开始时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                placeholder="选择结束时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="验收时间" prop="acceptanceTime">
              <el-date-picker
                v-model="form.acceptanceTime"
                type="datetime"
                placeholder="选择验收时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="任务描述" prop="taskDescription">
          <el-input
            v-model="form.taskDescription"
            placeholder="请输入任务描述"
            type="textarea"
            rows="4"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="结算周期" prop="settlementCycle">
              <el-input v-model="form.settlementCycle" placeholder="如：每日、每周、每月、项目完成后" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择任务状态">
                <el-option label="待发布" value="0" />
                <el-option label="进行中" value="1" />
                <el-option label="已完成" value="2" />
                <el-option label="已取消" value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="任务要求">
          <el-input
            v-model="form.taskRequirements"
            placeholder="请输入任务要求"
            type="textarea"
            rows="3"
          />
        </el-form-item>
        <el-form-item label="认领方式">
          <el-checkbox-group v-model="form.claimMethods">
            <el-checkbox label="0">公众号通知</el-checkbox>
            <el-checkbox label="1">短信通知</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleFormSubmit('submit')">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { Plus, RefreshRight, Search, UploadFilled } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import apiService from '../utils/apiService'
import commonUtils from '../utils/commonUtils'

export default {
  name: 'Task',
  components: {
    Plus,
    RefreshRight,
    Search,
    UploadFilled
  },
  setup() {
    // 创建任务API服务实例
    const taskApi = apiService.createApi('/task')
    
    // 响应式变量
    const searchForm = reactive({
      startTime: '',
      endTime: '',
      taskId: '',
      taskTitle: '',
      status: ''
    })

    const taskList = ref([])
    const selectedTasks = ref([])
    
    // 使用分页工具类管理分页逻辑
    const pagination = reactive(commonUtils.createPagination())
    
    // 继续执行任务相关变量
    const continueDialogVisible = ref(false)
    const currentTask = ref({})
    const uploadRef = ref(null)
    const selectedFile = ref(null)

    const dialogVisible = ref(false)
    const dialogTitle = ref('发布任务')
    const formRef = ref(null)
    const form = reactive({
      id: null,
      taskName: '',
      taskType: '',
      companyId: '',
      taskAmount: '',
      startTime: '',
      endTime: '',
      acceptanceTime: '',
      taskDescription: '',
      settlementCycle: '',
      status: '0',
      taskRequirements: '',
      claimMethods: []
    })

    // 使用通用验证规则
    const validationRules = reactive({
      taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
      taskType: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
      companyId: [{ required: true, message: '请选择发布企业', trigger: 'change' }],
      taskAmount: [{ required: true, message: '请输入任务金额', trigger: 'blur' }],
      startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
      endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
      acceptanceTime: [{ required: true, message: '请选择验收时间', trigger: 'change' }],
      taskDescription: [{ required: true, message: '请输入任务描述', trigger: 'blur' }],
      settlementCycle: [{ required: true, message: '请输入结算周期', trigger: 'blur' }]
    })

    // 企业选项（后续会从API获取）
    const companyOptions = ref([
      { id: 1, companyName: '科技有限公司' },
      { id: 2, companyName: '贸易有限公司' }
    ])

    // 获取任务列表 - 使用apiService调用真实API
    const getTaskList = async () => {
      try {
        const response = await taskApi.getPage({
          ...pagination,
          ...searchForm
        })
        
        taskList.value = response.records || []
        pagination.total = response.total || 0
      } catch (error) {
        console.error('获取任务列表失败:', error)
        ElMessage.error('获取任务列表失败')
      }
    }

    // 使用通用状态映射函数获取状态名称
    const getStatusName = (value, type) => {
      return commonUtils.getStatusName(value, type)
    }

    // 搜索和提交表单的统一处理函数
    const handleFormSubmit = async (type) => {
      if (type === 'search') {
        pagination.currentPage = 1
        await getTaskList()
      } else if (type === 'submit') {
        await commonUtils.handleFormSubmit(formRef, form, {
          onBeforeSubmit: async (validForm) => {
            const isUpdate = !!validForm.id
            const method = isUpdate ? 'put' : 'post'
            const url = isUpdate ? `${taskApi.baseUrl}/${validForm.id}` : taskApi.baseUrl
            
            await apiService[method](url, validForm)
            return {
              success: true,
              message: isUpdate ? '更新成功' : '发布成功'
            }
          },
          onSuccess: () => {
            dialogVisible.value = false
            getTaskList()
          },
          onError: (error) => {
            console.error('提交失败:', error)
          }
        })
      }
    }

    // 重置搜索表单
    const handleReset = () => {
      commonUtils.resetForm(searchForm)
      pagination.currentPage = 1
      getTaskList()
    }

    // 分页处理函数
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      getTaskList()
    }

    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      getTaskList()
    }

    // 选择变化
    const handleSelectionChange = (selection) => {
      selectedTasks.value = selection
    }

    // 新增任务
    const handleAdd = () => {
      dialogTitle.value = '发布任务'
      commonUtils.resetForm(form, {
        id: null,
        status: '0',
        claimMethods: []
      })
      dialogVisible.value = true
    }

    // 查看任务
    const handleView = (row) => {
      dialogTitle.value = '查看任务'
      Object.assign(form, { ...row })
      dialogVisible.value = true
    }

    // 编辑任务
    const handleEdit = (row) => {
      dialogTitle.value = '编辑任务'
      Object.assign(form, { ...row })
      dialogVisible.value = true
    }

    // 删除任务
    const handleDelete = async (row) => {
      await commonUtils.handleDelete(row.id, {
        title: '确定要删除该任务吗？',
        onDelete: async () => {
          await taskApi.delete(row.id)
        },
        onSuccess: () => {
          getTaskList()
        }
      })
    }

    // 下架任务
    const handleDownTask = async (row) => {
      try {
        await ElMessageBox.confirm('确定要下架该任务吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        })
        
        await taskApi.put(`${row.id}/down`)
        
        // 更新本地状态
        const task = taskList.value.find(item => item.id === row.id)
        if (task) {
          task.status = 4 // 设置为已下架状态
        }
        
        ElMessage.success('任务下架成功')
      } catch (error) {
        if (error !== 'cancel') {
          console.error('下架任务失败:', error)
          ElMessage.error('下架失败')
        }
      }
    }

    // 打开继续执行任务对话框
    const handleContinueTask = (row) => {
      currentTask.value = { ...row }
      selectedFile.value = null
      continueDialogVisible.value = true
    }

    // 文件处理相关函数
    const handleFilePreview = (file) => {
      console.log('预览文件:', file)
      ElMessage.info('文件预览功能暂未实现')
    }

    const handleFileRemove = (file) => {
      selectedFile.value = null
      console.log('移除文件:', file)
    }

    const handleFileChange = (file, fileList) => {
      // 使用安全的文件选择处理
      selectedFile.value = commonUtils.safeGetFile(file, fileList)
      console.log('选择文件:', selectedFile.value)
    }

    // 文件上传前校验
    const beforeFileUpload = (file) => {
      return commonUtils.validateExcelFile(file, 2) // 2MB限制
    }

    // 提交继续执行任务
    const handleSubmitContinueTask = async () => {
      if (!selectedFile.value) {
        ElMessage.warning('请选择任务认领单文件')
        return
      }
      
      try {
        await ElMessageBox.confirm('确定提交任务认领单并继续执行该任务吗？', '确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 构建表单数据进行文件上传
        const formData = new FormData()
        formData.append('file', selectedFile.value.raw)
        formData.append('taskId', currentTask.value.id)
        
        await apiService.uploadFile('/task/claim', formData)
        
        // 更新本地状态
        const task = taskList.value.find(item => item.id === currentTask.value.id)
        if (task) {
          task.status = 1 // 设置为进行中状态
          task.progress = 0 // 重置进度
        }
        
        ElMessage.success('任务认领单提交成功，任务已继续执行')
        continueDialogVisible.value = false
      } catch (error) {
        if (error !== 'cancel') {
          console.error('提交任务认领单失败:', error)
          ElMessage.error('提交失败')
        }
      }
    }

    onMounted(() => {
      getTaskList()
    })

    // 组件卸载时清理引用，避免DOM引用错误
    onUnmounted(() => {
      commonUtils.cleanupRefs([uploadRef, selectedFile, currentTask])
      continueDialogVisible.value = false
      dialogVisible.value = false
    })

    return {
      searchForm,
      taskList,
      selectedTasks,
      pagination,
      dialogVisible,
      dialogTitle,
      formRef,
      form,
      validationRules,
      companyOptions,
      continueDialogVisible,
      currentTask,
      uploadRef,
      selectedFile,
      getStatusName,
      handleFormSubmit,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      handleAdd,
      handleView,
      handleEdit,
      handleDelete,
      handleDownTask,
      handleContinueTask,
      handleFilePreview,
      handleFileRemove,
      handleFileChange,
      beforeFileUpload,
      handleSubmitContinueTask
    }
  }
}
</script>

<style scoped>
.task {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-filter {
  margin-bottom: 20px;
}

.dialog-footer {
  text-align: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.filter-buttons {
  display: flex;
  gap: 10px;
  margin-top: 4px;
}

.task-info-summary h3,
.upload-section h3 {
  margin-bottom: 15px;
  font-size: 16px;
  color: #303133;
}

.upload-demo {
  width: 100%;
}

.upload-content {
  text-align: center;
  padding: 30px;
}

.upload-icon {
  font-size: 48px;
  color: #409eff;
  margin-bottom: 20px;
}

.upload-text p {
  margin: 5px 0;
}

.text-gray {
  color: #909399;
  font-size: 14px;
}
</style>
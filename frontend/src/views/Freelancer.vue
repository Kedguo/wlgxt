<template>
  <div class="freelancer">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>灵工档案管理</span>
          <div style="display: flex; gap: 10px;">
            <el-button type="primary" @click="handleAdd">
              <el-icon><plus /></el-icon>
              新增灵工
            </el-button>
            <el-button type="success" @click="showUploadDialog = true">
              <el-icon><Upload /></el-icon>
              批量新增
            </el-button>
            <el-button type="warning" @click="goToSettlement">
              <el-icon><Document /></el-icon>
              进入结算页面
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :lg="6">
            <el-input
              v-model="searchForm.name"
              placeholder="姓名"
              prefix-icon="User"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-input
              v-model="searchForm.idCard"
              placeholder="身份证号"
              prefix-icon="Document"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-select
              v-model="searchForm.status"
              placeholder="状态"
              clearable
            >
              <el-option label="正常" value="1" />
              <el-option label="禁用" value="0" />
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
            </div>
          </el-col>
        </el-row>
      </div>
      
      <!-- 数据表格 -->
      <div class="table-container">
        <el-table
          :data="freelancerList"
          stripe
          style="width: 100%"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="姓名" min-width="100" />
          <el-table-column prop="phone" label="手机号" min-width="120" />
          <el-table-column prop="idCard" label="身份证号" min-width="180" />
          <el-table-column prop="idVerificationType" label="身份验证" width="120">
            <template #default="scope">
              {{ scope.row.idVerificationType === 'three' ? '三要素' : '二要素' }}
            </template>
          </el-table-column>
          <el-table-column prop="contractPark" label="签约园区" width="120" />
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" min-width="300" fixed="right">
            <template #default="scope">
              <div class="btn-group">
                <el-button size="small" class="custom-btn custom-btn-primary table-btn" @click="handleSign(scope.row)">签约</el-button>
                <el-button size="small" class="custom-btn custom-btn-primary table-btn" @click="handleTaskDetails(scope.row)">任务详情</el-button>
                <el-button size="small" class="custom-btn custom-btn-primary table-btn" @click="handlePaymentRecords(scope.row)">发放记录</el-button>
                <el-dropdown trigger="click" @command="(command) => handleMoreActions(command, scope.row)">
                  <el-button size="small" class="custom-btn custom-btn-default table-btn">
                    更多操作 <el-icon class="el-icon--right"><arrow-down /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="viewContract">查看合同</el-dropdown-item>
                      <el-dropdown-item command="terminateCooperation" divided>终止合作</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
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
    
    <!-- 灵工详情对话框 -->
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
        <!-- 身份证上传区域 -->
        <div class="upload-section">
          <el-form-item label="身份证人像面">
            <el-upload
              class="upload-demo"
              action="#"
              :on-preview="handlePreview"
              :on-remove="handleRemove"
              :file-list="idCardFrontFiles"
              list-type="picture"
              :auto-upload="false"
            >
              <div class="upload-placeholder">
                <el-icon class="upload-icon"><Plus /></el-icon>
              </div>
              <div class="upload-hint">点击上传身份证人像面</div>
            </el-upload>
          </el-form-item>
          
          <el-form-item label="身份证国徽面">
            <el-upload
              class="upload-demo"
              action="#"
              :on-preview="handlePreview"
              :on-remove="handleRemove"
              :file-list="idCardBackFiles"
              list-type="picture"
              :auto-upload="false"
            >
              <div class="upload-placeholder">
                <el-icon class="upload-icon"><Plus /></el-icon>
              </div>
              <div class="upload-hint">点击上传身份证国徽面</div>
            </el-upload>
          </el-form-item>
        </div>
        
        <!-- 基本信息区域 -->
        <el-form-item label="* 姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        
        <el-form-item label="* 手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        
        <el-form-item label="* 身份证号" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证有效期始">
              <el-date-picker
                v-model="form.idCardStartDate"
                type="date"
                placeholder="请选择有效期起始"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身份证有效期止">
              <el-date-picker
                v-model="form.idCardEndDate"
                type="date"
                placeholder="请选择有效期终止"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="* 身份验证" prop="idVerificationType">
          <el-radio-group v-model="form.idVerificationType">
            <el-radio label="two">二要素</el-radio>
            <el-radio label="three">三要素</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="* 签约方式" prop="contractType">
          <el-select v-model="form.contractType" placeholder="请选择签约方式" style="width: 100%">
            <el-option label="发送通知短信" value="sms" />
            <el-option label="其他方式" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="* 签约合同模板" prop="contractTemplate">
          <el-select v-model="form.contractTemplate" placeholder="请选择签约合同模板" style="width: 100%">
            <el-option label="共享经济服务协议-微灵工" value="micro_freelancer" />
            <el-option label="其他合同模板" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="* 签约园区" prop="contractPark">
          <el-select v-model="form.contractPark" placeholder="请选择签约园区" style="width: 100%">
            <el-option label="园区A" value="park_a" />
            <el-option label="园区B" value="park_b" />
            <el-option label="园区C" value="park_c" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 批量新增对话框 -->
    <el-dialog
      v-model="showUploadDialog"
      title="批量新增"
      width="600px"
    >
      <el-form
        :model="batchForm"
        label-width="120px"
        :rules="batchRules"
        ref="batchFormRef"
        style="margin-bottom: 20px;"
      >
        <el-form-item label="* 身份验证" prop="idVerificationType">
          <el-radio-group v-model="batchForm.idVerificationType">
            <el-radio label="two">二要素</el-radio>
            <el-radio label="three">三要素</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="* 签约方式" prop="contractType">
          <el-select v-model="batchForm.contractType" placeholder="请选择签约方式" style="width: 100%">
            <el-option label="发送通知短信" value="sms" />
            <el-option label="其他方式" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="* 签约合同模板" prop="contractTemplate">
          <el-select v-model="batchForm.contractTemplate" placeholder="请选择签约合同模板" style="width: 100%">
            <el-option label="共享经济服务协议-微灵工" value="micro_freelancer" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="* 签约园区" prop="contractPark">
          <el-select v-model="batchForm.contractPark" placeholder="请选择签约园区" style="width: 100%">
            <el-option label="园区A" value="park_a" />
            <el-option label="园区B" value="park_b" />
            <el-option label="园区C" value="park_c" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <div style="text-align: center; margin-bottom: 20px;">
        <el-button type="text" @click="downloadTemplate">
          <el-icon><Download /></el-icon>下载导入模板
        </el-button>
      </div>
      
      <el-upload
        ref="upload"
        :action="importUrl"
        accept=".xlsx,.xls"
        :headers="{ 'Authorization': 'Bearer ' + token }"
        :on-success="handleImportSuccess"
        :on-error="handleImportError"
        :auto-upload="false"
        :data="batchForm"
        class="text-center"
      >
        <el-button type="primary" :icon="Upload" plain>
          上传零工名单
        </el-button>
        <template #tip>
          <div class="el-upload__tip">
            请上传.xlsx或.xls格式的Excel文件
          </div>
        </template>
      </el-upload>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showUploadDialog = false">取消</el-button>
          <el-button type="primary" @click="submitUpload">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { User, Document, Plus, RefreshRight, View, Edit, Delete, Upload, UploadFilled, Download, ArrowDown } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import axios from '../utils/axios'
import { useRouter } from 'vue-router'

export default {
  name: 'Freelancer',
  components: {
    User,
    Document,
    Plus,
    RefreshRight,
    View,
    Edit,
    Delete,
    Upload,
    UploadFilled,
    ArrowDown
  },
  setup() {
    const router = useRouter()
    const searchForm = reactive({
      name: '',
      idCard: '',
      status: ''
    })

    const freelancerList = ref([])
    const selectedFreelancers = ref([])
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    const dialogVisible = ref(false)
    const dialogTitle = ref('新增灵工')
    const formRef = ref(null)
    const form = reactive({
      id: null,
      name: '',
      phone: '',
      idCard: '',
      idCardStartDate: null,
      idCardEndDate: null,
      idVerificationType: 'three', // 默认三要素
      contractType: 'sms', // 默认发送通知短信
      contractTemplate: 'micro_freelancer', // 默认共享经济服务协议-微灵工
      contractPark: ''
    })

    const rules = reactive({
      name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
      phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
      idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }],
      idVerificationType: [{ required: true, message: '请选择身份验证方式', trigger: 'change' }],
      contractType: [{ required: true, message: '请选择签约方式', trigger: 'change' }],
      contractTemplate: [{ required: true, message: '请选择签约合同模板', trigger: 'change' }],
      contractPark: [{ required: true, message: '请选择签约园区', trigger: 'change' }]
    })

    const idCardFrontFiles = ref([])
    const idCardBackFiles = ref([])
    
    // 批量新增相关
    const showUploadDialog = ref(false)
    const upload = ref(null)
    const importUrl = '/api/freelancer/import-excel'
    const token = ref('') // 实际项目中应从登录状态获取
    
    // 批量新增表单数据
    const batchForm = reactive({
      idVerificationType: 'three', // 默认三要素
      contractType: 'sms', // 默认发送通知短信
      contractTemplate: 'micro_freelancer', // 默认共享经济服务协议-微灵工
      contractPark: ''
    })
    
    const batchRules = reactive({
      idVerificationType: [{ required: true, message: '请选择身份验证方式', trigger: 'change' }],
      contractType: [{ required: true, message: '请选择签约方式', trigger: 'change' }],
      contractTemplate: [{ required: true, message: '请选择签约合同模板', trigger: 'change' }],
      contractPark: [{ required: true, message: '请选择签约园区', trigger: 'change' }]
    })
    
    const batchFormRef = ref(null)

    // 模拟数据
    const mockFreelancerList = [
      {
        id: 1,
        name: '张三',
        phone: '13800138000',
        idCard: '110101198001011234',
        idCardStartDate: '2020-01-01',
        idCardEndDate: '2030-01-01',
        idVerificationType: 'three',
        contractType: 'sms',
        contractTemplate: 'micro_freelancer',
        contractPark: 'parkA',
        createTime: '2024-01-15 10:30:00'
      },
      {
        id: 2,
        name: '李四',
        phone: '13900139000',
        idCard: '110101198505055678',
        idCardStartDate: '2021-05-01',
        idCardEndDate: '2031-05-01',
        idVerificationType: 'two',
        contractType: 'other',
        contractTemplate: 'other',
        contractPark: 'parkB',
        createTime: '2024-01-16 14:20:00'
      }
    ]

    // 获取灵工列表
    const getFreelancerList = async () => {
      try {
        // 实际项目中调用API
        // const response = await axios.get('/freelancer/page', {
        //   params: {
        //     pageNum: pagination.currentPage,
        //     pageSize: pagination.pageSize,
        //     ...searchForm
        //   }
        // })
        // freelancerList.value = response.data.records
        // pagination.total = response.data.total
        
        // 模拟数据
        freelancerList.value = mockFreelancerList
        pagination.total = mockFreelancerList.length
      } catch (error) {
        console.error('获取灵工列表失败:', error)
      }
    }

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      getFreelancerList()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        name: '',
        phone: '',
        idCard: ''
      })
      pagination.currentPage = 1
      getFreelancerList()
    }

    // 分页大小变化
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      getFreelancerList()
    }

    // 当前页码变化
    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      getFreelancerList()
    }

    // 选择变化
    const handleSelectionChange = (selection) => {
      selectedFreelancers.value = selection
    }

    // 新增灵工
    const handleAdd = () => {
      dialogTitle.value = '新增灵工'
      Object.assign(form, {
        id: null,
        name: '',
        phone: '',
        idCard: '',
        idCardStartDate: null,
        idCardEndDate: null,
        idVerificationType: 'three',
        contractType: 'sms',
        contractTemplate: 'micro_freelancer',
        contractPark: ''
      })
      idCardFrontFiles.value = []
      idCardBackFiles.value = []
      dialogVisible.value = true
    }

    // 查看灵工
    const handleView = (row) => {
      dialogTitle.value = '查看灵工'
      Object.assign(form, row)
      dialogVisible.value = true
    }

    // 编辑灵工
    const handleEdit = (row) => {
      dialogTitle.value = '编辑灵工'
      Object.assign(form, {
        id: row.id,
        name: row.name,
        phone: row.phone,
        idCard: row.idCard,
        idCardStartDate: row.idCardStartDate || null,
        idCardEndDate: row.idCardEndDate || null,
        idVerificationType: row.idVerificationType || 'three',
        contractType: row.contractType || 'sms',
        contractTemplate: row.contractTemplate || 'micro_freelancer',
        contractPark: row.contractPark || ''
      })
      dialogVisible.value = true
    }

    // 删除灵工
    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm('确定要删除该灵工吗？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        // 实际项目中调用API
        // await axios.delete(`/freelancer/${row.id}`)
        ElMessage.success('删除成功')
        getFreelancerList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除灵工失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      try {
        await formRef.value.validate()
        
        // 实际项目中调用API
        if (form.id) {
          // 更新灵工
          // await axios.put('/freelancer', form)
          ElMessage.success('更新成功')
        } else {
          // 新增灵工
          // await axios.post('/freelancer', form)
          ElMessage.success('新增成功')
        }
        
        dialogVisible.value = false
        getFreelancerList()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败')
      }
    }

    // 文件预览
    const handlePreview = (file) => {
      console.log('Preview file:', file)
    }

    // 文件移除
    const handleRemove = (file, fileList) => {
      console.log('Remove file:', file)
    }

    // 批量新增相关方法
    const submitUpload = async () => {
      if (!batchFormRef.value) return
      
      try {
        await batchFormRef.value.validate()
        upload.value.submit()
      } catch (error) {
        console.error('表单验证失败:', error)
      }
    }
    
    // 下载模板
    const downloadTemplate = () => {
      // 实际项目中调用下载API
      // 模板字段说明：
      // 姓名、身份证号、手机号码、身份证有效期始、身份证有效期止为必填字段
      // 身份证有效期始/止格式：YYYY-MM-DD
      // 示例数据：
      // 张三,110101199001011234,13812345678,2020-01-01,2030-01-01
      // 李四,110101199001011235,13912345678,2020-01-01,2030-01-01
      window.location.href = '/api/freelancer/download-template'
    }

    const handleImportSuccess = (response, file, fileList) => {
      ElMessage.success('导入成功')
      showUploadDialog.value = false
      getFreelancerList()
    }

    const handleImportError = (error, file, fileList) => {
      ElMessage.error('导入失败')
      console.error('Import error:', error)
    }
    
    // 进入结算页面
    const goToSettlement = () => {
      router.push('/settlement')
    }
    
    // 新操作方法
    const handleSign = (row) => {
      console.log('处理签约:', row)
      ElMessage.info('签约功能开发中')
    }
    
    const handleTaskDetails = (row) => {
      console.log('查看任务详情:', row)
      ElMessage.info('任务详情功能开发中')
    }
    
    const handlePaymentRecords = (row) => {
      console.log('查看发放记录:', row)
      ElMessage.info('发放记录功能开发中')
    }
    
    const handleMoreActions = (command, row) => {
      console.log('更多操作:', command, row)
      switch (command) {
        case 'viewContract':
          ElMessage.info('查看合同功能开发中')
          break
        case 'terminateCooperation':
          ElMessageBox.confirm('确定要终止与该灵工的合作吗？', '终止合作', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {
            // 实际项目中这里应该调用终止合作的API
            ElMessage.success('合作已终止')
          }).catch(() => {
            ElMessage.info('已取消终止合作')
          })
          break
        default:
          break
      }
    }

    onMounted(() => {
      getFreelancerList()
    })

    return {
      searchForm,
      freelancerList,
      selectedFreelancers,
      pagination,
      dialogVisible,
      dialogTitle,
      formRef,
      form,
      rules,
      idCardFrontFiles,
      idCardBackFiles,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      handleAdd,
      handleView,
      handleEdit,
      handleDelete,
      handleSubmit,
      handlePreview,
      handleRemove,
      // 新操作方法
      handleSign,
      handleTaskDetails,
      handlePaymentRecords,
      handleMoreActions,
      // 批量新增相关
      showUploadDialog,
      upload,
      importUrl,
      token,
      batchForm,
      batchRules,
      batchFormRef,
      submitUpload,
      handleImportSuccess,
      handleImportError,
      downloadTemplate,
      goToSettlement
    }
  }
}
</script>

<style scoped>
.freelancer {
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

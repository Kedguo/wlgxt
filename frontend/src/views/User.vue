<template>
  <div class="user-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
        </div>
      </template>
      
      <!-- 搜索筛选区域 -->
      <div class="search-filter">
        <el-form :model="searchForm" label-width="80px">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-form-item label="用户名">
                <el-input v-model="searchForm.username" placeholder="请输入用户名" />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="姓名">
                <el-input v-model="searchForm.name" placeholder="请输入姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="角色">
                <el-select v-model="searchForm.roleId" placeholder="请选择角色">
                  <el-option label="全部" value="" />
                  <el-option v-for="role in roleOptions" :key="role.value" :label="role.label" :value="role.value" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6" class="filter-buttons">
              <el-form-item>
                <el-button type="primary" @click="handleSearch">查询</el-button>
                <el-button @click="handleReset">重置</el-button>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>
      
      <!-- 操作按钮 -->
      <div class="operation-buttons">
        <el-button type="primary" @click="handleAdd">新增</el-button>
        <el-button type="danger" :disabled="selectedUsers.length === 0" @click="handleDelete">删除</el-button>
      </div>
      
      <!-- 用户列表表格 -->
      <div class="table-container">
        <el-table
          v-loading="loading"
          :data="userList"
          @selection-change="handleSelectionChange"
          style="width: 100%"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="用户ID" width="80" />
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="name" label="姓名" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="phone" label="手机号" />
          <el-table-column prop="roleName" label="角色" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="scope">
              <el-switch v-model="scope.row.status" @change="handleStatusChange(scope.row)" />
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="handleView(scope.row)">查看</el-button>
              <el-button size="small" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button size="small" @click="handleResetPassword(scope.row)">重置密码</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 分页 -->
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
    
    <!-- 用户详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色">
            <el-option 
              v-for="role in roleOptions" 
              :key="role.value" 
              :label="role.label" 
              :value="role.value" 
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" placeholder="请输入密码" type="password" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" placeholder="请再次输入密码" type="password" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { handleFormSubmit, paginationUtil, validationRules, maskUtil, initUtils } from '../utils/commonUtils'
import { createApiService } from '../utils/apiService'

// 初始化工具类
initUtils({ ElMessage })

// 创建用户API服务
const userApi = createApiService('/sys/user')

// 状态映射器
const statusMapper = {
  getStatusName: (status) => {
    const statusMap = { '1': '启用', '0': '禁用' }
    return statusMap[status] || '未知状态'
  }
}

export default {
  name: 'User',
  setup() {
    // 加载状态
    const loading = ref(false)
    
    // 搜索表单
    const searchForm = reactive({
      username: '',
      name: '',
      roleId: ''
    })
    
    // 用户列表
    const userList = ref([])
    
    // 选中的用户
    const selectedUsers = ref([])
    
    // 分页配置
    const pagination = reactive(paginationUtil.createDefault())
    
    // 对话框状态
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增用户')
    
    // 表单引用
    const formRef = ref(null)
    
    // 表单数据
    const form = reactive({
      id: null,
      username: '',
      name: '',
      email: '',
      phone: '',
      roleId: '',
      password: '',
      confirmPassword: ''
    })
    
    // 角色选项
    const roleOptions = ref([
      { label: '管理员', value: 1 },
      { label: '财务', value: 2 },
      { label: 'HR', value: 3 }
    ])
    
    // 表单验证规则
    const rules = reactive({
      username: [
        validationRules.required('请输入用户名'),
        validationRules.stringLength(3, 20, '用户名长度应为3-20个字符')
      ],
      name: [
        validationRules.required('请输入姓名'),
        validationRules.stringLength(2, 20, '姓名长度应为2-20个字符')
      ],
      email: [
        validationRules.required('请输入邮箱'),
        validationRules.email()
      ],
      phone: [
        validationRules.required('请输入手机号'),
        validationRules.phoneNumber()
      ],
      roleId: [
        validationRules.required('请选择角色')
      ],
      password: [
        validationRules.required('请输入密码'),
        validationRules.stringLength(6, 20, '密码长度应为6-20个字符')
      ],
      confirmPassword: [
        validationRules.required('请输入确认密码'),
        validationRules.custom((rule, value, callback) => {
          if (value !== form.password) {
            callback(new Error('两次输入密码不一致'))
          } else {
            callback()
          }
        }, '两次输入密码不一致')
      ]
    })
    
    // 获取用户列表
    const getUserList = async () => {
      loading.value = true
      try {
        // 合并查询参数和分页参数
        const params = paginationUtil.mergeQueryParams(searchForm, pagination)
        
        // 实际项目中调用API
        // const response = await userApi.get('/page', { params })
        // userList.value = response.records
        // pagination.total = response.total
        
        // 模拟数据
        userList.value = [
          {
            id: 1,
            username: 'admin',
            name: '管理员',
            email: 'admin@example.com',
            phone: '13800138000',
            roleId: 1,
            roleName: '管理员',
            status: '1',
            createTime: '2024-01-01 00:00:00'
          },
          {
            id: 2,
            username: 'finance',
            name: '财务人员',
            email: 'finance@example.com',
            phone: '13800138001',
            roleId: 2,
            roleName: '财务',
            status: '1',
            createTime: '2024-01-02 00:00:00'
          },
          {
            id: 3,
            username: 'hr',
            name: 'HR人员',
            email: 'hr@example.com',
            phone: '13800138002',
            roleId: 3,
            roleName: 'HR',
            status: '1',
            createTime: '2024-01-03 00:00:00'
          }
        ]
        pagination.total = userList.value.length
      } catch (error) {
        console.error('获取用户列表失败:', error)
      } finally {
        loading.value = false
      }
    }
    
    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      getUserList()
    }
    
    // 重置搜索条件
    const handleReset = () => {
      Object.keys(searchForm).forEach(key => {
        searchForm[key] = ''
      })
      pagination.currentPage = 1
      getUserList()
    }
    
    // 分页大小变化
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      getUserList()
    }
    
    // 当前页变化
    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      getUserList()
    }
    
    // 选中行变化
    const handleSelectionChange = (selection) => {
      selectedUsers.value = selection
    }
    
    // 新增用户
    const handleAdd = () => {
      dialogTitle.value = '新增用户'
      resetForm()
      dialogVisible.value = true
    }
    
    // 查看用户
    const handleView = (row) => {
      dialogTitle.value = '查看用户'
      formRef.value && formRef.value.resetFields()
      Object.assign(form, row)
      dialogVisible.value = true
    }
    
    // 编辑用户
    const handleEdit = (row) => {
      dialogTitle.value = '编辑用户'
      formRef.value && formRef.value.resetFields()
      Object.assign(form, row)
      dialogVisible.value = true
    }
    
    // 删除用户
    const handleDelete = async () => {
      try {
        await ElMessageBox.confirm(
          `确定要删除选中的 ${selectedUsers.value.length} 个用户吗？`,
          '警告',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        // 实际项目中调用API
        // const ids = selectedUsers.value.map(user => user.id)
        // await userApi.post('/batch-delete', { ids })
        
        // 从本地数据中移除
        userList.value = userList.value.filter(
          user => !selectedUsers.value.some(selected => selected.id === user.id)
        )
        
        ElMessage.success('删除成功')
        selectedUsers.value = []
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }
    
    // 重置密码
    const handleResetPassword = async (row) => {
      try {
        await ElMessageBox.confirm(
          `确定要重置用户 ${row.username} 的密码吗？`,
          '警告',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        // 实际项目中调用API
        // await userApi.post(`/reset-password/${row.id}`)
        
        ElMessage.success('密码重置成功')
      } catch (error) {
        if (error !== 'cancel') {
          console.error('密码重置失败:', error)
          ElMessage.error('密码重置失败')
        }
      }
    }
    
    // 更新状态
    const handleStatusChange = async (row) => {
      try {
        // 实际项目中调用API
        // await userApi.put(`/change-status/${row.id}`, {
        //   status: row.status
        // })
        
        ElMessage.success('状态更新成功')
      } catch (error) {
        console.error('更新状态失败:', error)
        ElMessage.error('更新失败')
        // 恢复原来的状态
        row.status = row.status === '1' ? '0' : '1'
      }
    }
    
    // 重置表单
    const resetForm = () => {
      formRef.value && formRef.value.resetFields()
      Object.keys(form).forEach(key => {
        form[key] = key === 'roleId' ? '' : null
      })
    }
    
    // 提交表单
    const handleSubmit = async () => {
      // 准备提交数据，移除不必要的字段
      const submitData = { ...form }
      delete submitData.confirmPassword
      
      // 调用通用表单提交方法
      await handleFormSubmit({
        formRef,
        formData: submitData,
        apiFunc: async (data) => {
          // 根据是否有id判断是新增还是更新
          if (data.id) {
            // await userApi.put('', data)
          } else {
            // await userApi.post('', data)
          }
        },
        refreshFunc: getUserList,
        closeFunc: () => { dialogVisible.value = false },
        successMessage: form.id ? '更新成功' : '新增成功'
      })
    }
    
    // 页面加载时获取用户列表
    onMounted(() => {
      getUserList()
    })
    
    return {
      loading,
      searchForm,
      userList,
      selectedUsers,
      pagination,
      dialogVisible,
      dialogTitle,
      formRef,
      form,
      rules,
      roleOptions,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      handleAdd,
      handleView,
      handleEdit,
      handleDelete,
      handleResetPassword,
      handleStatusChange,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.user-management {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
  justify-content: flex-end;
}

.operation-buttons {
  margin-bottom: 20px;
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
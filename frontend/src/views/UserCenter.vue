<template>
  <div class="user-center">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>用户中心</span>
          <div class="header-info">
            <span class="total-count">用户总数: {{ totalCount }}人</span>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :lg="6">
            <el-input
              v-model="searchForm.username"
              placeholder="登录账号"
              prefix-icon="User"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-input
              v-model="searchForm.name"
              placeholder="姓名"
              prefix-icon="UserFilled"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-input
              v-model="searchForm.phone"
              placeholder="手机号"
              prefix-icon="Phone"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <el-select
              v-model="searchForm.status"
              placeholder="状态"
              clearable
            >
              <el-option label="有效" value="1" />
              <el-option label="冻结" value="0" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :lg="6">
            <div class="filter-buttons">
              <el-button type="primary" @click="handleSearch">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
              <el-button @click="handleReset">
                <el-icon><RefreshRight /></el-icon>
                重置
              </el-button>
            </div>
          </el-col>
        </el-row>
      </div>
      
      <!-- 数据表格 -->
      <div class="table-container">
        <el-table
          :data="userList"
          stripe
          style="width: 100%"
        >
          <el-table-column type="index" label="序号" width="80" />
          <el-table-column prop="id" label="登录账号" min-width="150" />
          <el-table-column prop="name" label="姓名" min-width="120" />
          <el-table-column prop="phone" label="手机号" min-width="150" />
          <el-table-column prop="role" label="角色" min-width="120" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              {{ scope.row.status === '1' ? '有效' : '冻结' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleEdit(scope.row)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row)">
                <el-icon><Delete /></el-icon>
                删除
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
    
    <!-- 新增/编辑用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form
        :model="form"
        label-width="120px"
        :rules="rules"
        ref="formRef"
      >
        <el-form-item label="登录账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入登录账号" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
          <div class="form-hint">账号密码将发送至该手机号，用户登陆系统后可在右上角个人中心修改密码</div>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色">
            <el-option label="企业管理员" value="企业管理员" />
            <el-option label="财务人员" value="财务人员" />
            <el-option label="HR人员" value="HR人员" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="有效" value="1" />
            <el-option label="冻结" value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { User, UserFilled, Plus, Search, RefreshRight, Edit, Delete, Message, Phone } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '../utils/axios'

export default {
  name: 'UserCenter',
  components: {
    User,
    UserFilled,
    Plus,
    Search,
    RefreshRight,
    Edit,
    Delete,
    Phone
  },
  setup() {
    const searchForm = reactive({
      username: '',
      name: '',
      phone: '',
      status: ''
    })

    const userList = ref([])
    const totalCount = ref(0)
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    const dialogVisible = ref(false)
    const dialogTitle = ref('新增')
    const formRef = ref(null)
    const form = reactive({
      id: null,
      username: '',
      name: '',
      phone: '',
      role: '',
      status: '1'
    })
    
    const rules = reactive({
      username: [
        { required: true, message: '请输入登录账号', trigger: 'blur' },
        { min: 3, max: 20, message: '登录账号长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      name: [
        { required: true, message: '请输入姓名', trigger: 'blur' },
        { min: 1, max: 20, message: '姓名长度在 1 到 20 个字符', trigger: 'blur' }
      ],
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
      ],
      role: [
        { required: true, message: '请选择角色', trigger: 'change' }
      ],
      status: [
        { required: true, message: '请选择状态', trigger: 'change' }
      ]
    })

    // 模拟数据
    const mockUserList = [
      {
        id: 'zhou2024',
        name: '周翔',
        phone: '138032510007',
        role: '企业管理员',
        status: '1'
      },
      {
        id: 'dijishi2024',
        name: '李四',
        phone: '186902006713',
        role: '企业管理员',
        status: '1'
      }
    ]

    // 获取用户列表
    const getUserList = async () => {
      try {
        // 实际项目中调用API
        // const response = await axios.get('/company/user-center/list', {
        //   params: {
        //     pageNum: pagination.currentPage,
        //     pageSize: pagination.pageSize,
        //     ...searchForm
        //   }
        // })
        // userList.value = response.data.records
        // pagination.total = response.data.total
        // totalCount.value = response.data.total
        
        // 模拟数据
        let filteredList = [...mockUserList]
        if (searchForm.username) {
          filteredList = filteredList.filter(item => item.id.includes(searchForm.username))
        }
        if (searchForm.name) {
          filteredList = filteredList.filter(item => item.name.includes(searchForm.name))
        }
        if (searchForm.phone) {
          filteredList = filteredList.filter(item => item.phone.includes(searchForm.phone))
        }
        if (searchForm.status) {
          filteredList = filteredList.filter(item => item.status === searchForm.status)
        }
        
        userList.value = filteredList
        pagination.total = filteredList.length
        totalCount.value = filteredList.length
      } catch (error) {
        console.error('获取用户列表失败:', error)
      }
    }

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      getUserList()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        username: '',
        name: '',
        phone: '',
        status: ''
      })
      pagination.currentPage = 1
      getUserList()
    }

    // 分页大小改变
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      getUserList()
    }

    // 当前页码改变
    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      getUserList()
    }

    // 打开新增对话框
    const handleAdd = () => {
      dialogTitle.value = '新增'
      Object.assign(form, {
        id: null,
        username: '',
        name: '',
        phone: '',
        role: '',
        status: '1'
      })
      dialogVisible.value = true
    }

    // 打开编辑对话框
    const handleEdit = (row) => {
      dialogTitle.value = '编辑'
      Object.assign(form, {
        id: row.id,
        username: row.id,
        name: row.name,
        phone: row.phone,
        role: row.role,
        status: row.status
      })
      dialogVisible.value = true
    }

    // 删除用户
    const handleDelete = (row) => {
      ElMessageBox.confirm(`确定要删除用户「${row.name}」吗？`, '确认删除', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          // 实际项目中调用API
          // await axios.delete(`/company/user-center/delete/${row.id}`)
          // 模拟删除
          mockUserList.splice(mockUserList.findIndex(item => item.id === row.id), 1)
          getUserList()
          ElMessage.success('删除成功')
        } catch (error) {
          console.error('删除失败:', error)
          ElMessage.error('删除失败')
        }
      }).catch(() => {
        // 取消删除
      })
    }

    // 提交表单
    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        
        // 实际项目中调用API
        // if (form.id) {
        //   await axios.put('/company/user-center/update', form)
        // } else {
        //   await axios.post('/company/user-center/add', form)
        // }
        
        // 模拟保存
        if (form.id) {
          // 编辑
          const index = mockUserList.findIndex(item => item.id === form.id)
          if (index !== -1) {
            mockUserList[index] = {
              ...mockUserList[index],
              name: form.name,
              phone: form.phone,
              role: form.role,
              status: form.status
            }
          }
        } else {
          // 新增
          mockUserList.push({
            id: form.username,
            name: form.name,
            phone: form.phone,
            role: form.role,
            status: form.status
          })
        }
        
        dialogVisible.value = false
        getUserList()
        ElMessage.success(form.id ? '编辑成功' : '新增成功')
      } catch (error) {
        console.error('保存失败:', error)
        if (error !== false) { // 非表单验证失败
          ElMessage.error(form.id ? '编辑失败' : '新增失败')
        }
      }
    }

    // 初始化
    onMounted(() => {
      getUserList()
    })

    return {
      searchForm,
      userList,
      totalCount,
      pagination,
      dialogVisible,
      dialogTitle,
      formRef,
      form,
      rules,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleAdd,
      handleEdit,
      handleDelete,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.user-center {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.total-count {
  font-weight: 500;
  color: #409eff;
}

.search-filter {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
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

.form-hint {
  margin-top: 5px;
  font-size: 12px;
  color: #606266;
}
</style>

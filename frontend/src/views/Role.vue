<template>
  <div class="role-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增角色
          </el-button>
        </div>
      </template>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :lg="8">
            <el-input
              v-model="searchForm.roleName"
              placeholder="角色名称"
              prefix-icon="User"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="8">
            <el-input
              v-model="searchForm.roleCode"
              placeholder="角色编码"
              prefix-icon="Document"
            />
          </el-col>
          <el-col :xs="24" :sm="12" :lg="8">
            <el-select
              v-model="searchForm.status"
              placeholder="状态"
              clearable
            >
              <el-option label="启用" value="1" />
              <el-option label="禁用" value="0" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :lg="8">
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
          :data="roleList"
          stripe
          style="width: 100%"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="roleName" label="角色名称" min-width="150" />
          <el-table-column prop="roleCode" label="角色编码" min-width="150" />
          <el-table-column prop="description" label="描述" min-width="200" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-switch
                v-model="scope.row.status"
                active-value="1"
                inactive-value="0"
                @change="handleStatusChange(scope.row)"
              />
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="250" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleView(scope.row)">
                <el-icon><View /></el-icon>
                查看
              </el-button>
              <el-button type="warning" size="small" @click="handleEdit(scope.row)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
              <el-button type="info" size="small" @click="handlePermission(scope.row)">
                <el-icon><Key /></el-icon>
                权限设置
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
    
    <!-- 角色详情对话框 -->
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
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="form.status"
            active-value="1"
            inactive-value="0"
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            placeholder="请输入角色描述"
            type="textarea"
            rows="3"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 权限设置对话框 -->
    <el-dialog
      v-model="permissionDialogVisible"
      title="权限设置"
      width="800px"
      max-height="80vh"
    >
      <el-tree
        v-model="checkedKeys"
        :data="permissionTree"
        show-checkbox
        node-key="id"
        default-expand-all
        :props="treeProps"
      />
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="permissionDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handlePermissionSubmit">保存权限</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { User, Document, Plus, Search, RefreshRight, View, Edit, Delete, Key } from '@element-plus/icons-vue'
import axios from '../utils/axios'

export default {
  name: 'RoleManagement',
  components: {
    User,
    Document,
    Plus,
    Search,
    RefreshRight,
    View,
    Edit,
    Delete,
    Key
  },
  setup() {
    const searchForm = reactive({
      roleName: '',
      roleCode: '',
      status: ''
    })

    const roleList = ref([])
    const selectedRoles = ref([])
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    const dialogVisible = ref(false)
    const dialogTitle = ref('新增角色')
    const formRef = ref(null)
    const form = reactive({
      id: null,
      roleName: '',
      roleCode: '',
      status: '1',
      description: ''
    })

    const rules = reactive({
      roleName: [
        { required: true, message: '请输入角色名称', trigger: 'blur' },
        { min: 1, max: 20, message: '角色名称长度在 1 到 20 个字符', trigger: 'blur' }
      ],
      roleCode: [
        { required: true, message: '请输入角色编码', trigger: 'blur' },
        { min: 1, max: 20, message: '角色编码长度在 1 到 20 个字符', trigger: 'blur' },
        { pattern: /^[A-Z_]+$/, message: '角色编码只能包含大写字母和下划线', trigger: 'blur' }
      ],
      description: [
        { max: 100, message: '描述长度不能超过 100 个字符', trigger: 'blur' }
      ]
    })

    // 权限设置相关
    const permissionDialogVisible = ref(false)
    const currentRoleId = ref(null)
    const checkedKeys = ref([])
    const treeProps = {
      children: 'children',
      label: 'name'
    }

    // 模拟数据
    const mockRoleList = [
      {
        id: 1,
        roleName: '管理员',
        roleCode: 'ADMIN',
        status: '1',
        description: '系统管理员，拥有全部权限',
        createTime: '2024-01-01 00:00:00'
      },
      {
        id: 2,
        roleName: '财务',
        roleCode: 'FINANCE',
        status: '1',
        description: '财务人员，负责结算和资金管理',
        createTime: '2024-01-01 00:00:00'
      },
      {
        id: 3,
        roleName: 'HR',
        roleCode: 'HR',
        status: '1',
        description: '人力资源，负责企业和灵工管理',
        createTime: '2024-01-01 00:00:00'
      }
    ]

    // 模拟权限树数据
    const mockPermissionTree = [
      {
        id: 1,
        name: '仪表盘',
        children: [
          { id: 11, name: '数据统计' },
          { id: 12, name: '业务概览' }
        ]
      },
      {
        id: 2,
        name: '企业管理',
        children: [
          { id: 21, name: '企业列表' },
          { id: 22, name: '企业审核' }
        ]
      },
      {
        id: 3,
        name: '灵工管理',
        children: [
          { id: 31, name: '灵工列表' },
          { id: 32, name: '灵工档案' }
        ]
      },
      {
        id: 4,
        name: '任务管理',
        children: [
          { id: 41, name: '任务发布' },
          { id: 42, name: '任务认领' }
        ]
      },
      {
        id: 5,
        name: '结算管理',
        children: [
          { id: 51, name: '结算单管理' },
          { id: 52, name: '批量导入' }
        ]
      },
      {
        id: 6,
        name: '发票管理',
        children: [
          { id: 61, name: '发票列表' },
          { id: 62, name: '发票生成' }
        ]
      },
      {
        id: 7,
        name: '资金流水',
        children: [
          { id: 71, name: '流水查询' }
        ]
      },
      {
        id: 8,
        name: '系统管理',
        children: [
          { id: 81, name: '用户管理' },
          { id: 82, name: '角色管理' }
        ]
      }
    ]

    const permissionTree = ref(mockPermissionTree)

    // 获取角色列表
    const getRoleList = async () => {
      try {
        // 实际项目中调用API
        // const response = await axios.get('/sys/role/page', {
        //   params: {
        //     pageNum: pagination.currentPage,
        //     pageSize: pagination.pageSize,
        //     ...searchForm
        //   }
        // })
        // roleList.value = response.data.records
        // pagination.total = response.data.total
        
        // 模拟数据
        roleList.value = mockRoleList
        pagination.total = mockRoleList.length
      } catch (error) {
        console.error('获取角色列表失败:', error)
      }
    }

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      getRoleList()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        roleName: '',
        roleCode: '',
        status: ''
      })
      pagination.currentPage = 1
      getRoleList()
    }

    // 分页大小变化
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      getRoleList()
    }

    // 当前页码变化
    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      getRoleList()
    }

    // 选择变化
    const handleSelectionChange = (selection) => {
      selectedRoles.value = selection
    }

    // 新增角色
    const handleAdd = () => {
      dialogTitle.value = '新增角色'
      Object.assign(form, {
        id: null,
        roleName: '',
        roleCode: '',
        status: '1',
        description: ''
      })
      dialogVisible.value = true
    }

    // 查看角色
    const handleView = (row) => {
      dialogTitle.value = '查看角色'
      Object.assign(form, row)
      dialogVisible.value = true
    }

    // 编辑角色
    const handleEdit = (row) => {
      dialogTitle.value = '编辑角色'
      Object.assign(form, row)
      dialogVisible.value = true
    }

    // 删除角色
    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm('确定要删除该角色吗？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        // 实际项目中调用API
        // await axios.delete(`/sys/role/${row.id}`)
        ElMessage.success('删除成功')
        getRoleList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除角色失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    // 状态变更
    const handleStatusChange = async (row) => {
      try {
        // 实际项目中调用API
        // await axios.put(`/sys/role/change-status/${row.id}`, {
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

    // 权限设置
    const handlePermission = (row) => {
      currentRoleId.value = row.id
      // 实际项目中调用API获取角色权限
      // const response = await axios.get(`/sys/role/permission/${row.id}`)
      // checkedKeys.value = response.data
      
      // 模拟数据
      checkedKeys.value = [1, 2, 3, 11, 12, 21, 22, 31, 32]
      permissionDialogVisible.value = true
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      try {
        await formRef.value.validate()
        
        // 实际项目中调用API
        if (form.id) {
          // 更新角色
          // await axios.put('/sys/role', form)
          ElMessage.success('更新成功')
        } else {
          // 新增角色
          // await axios.post('/sys/role', form)
          ElMessage.success('新增成功')
        }
        
        dialogVisible.value = false
        getRoleList()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败')
      }
    }

    // 保存权限
    const handlePermissionSubmit = async () => {
      try {
        // 实际项目中调用API
        // await axios.post(`/sys/role/permission/${currentRoleId.value}`, {
        //   permissionIds: checkedKeys.value
        // })
        ElMessage.success('权限保存成功')
        permissionDialogVisible.value = false
      } catch (error) {
        console.error('保存权限失败:', error)
        ElMessage.error('保存失败')
      }
    }

    onMounted(() => {
      getRoleList()
    })

    return {
      searchForm,
      roleList,
      selectedRoles,
      pagination,
      dialogVisible,
      dialogTitle,
      formRef,
      form,
      rules,
      permissionDialogVisible,
      checkedKeys,
      permissionTree,
      treeProps,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      handleAdd,
      handleView,
      handleEdit,
      handleDelete,
      handleStatusChange,
      handlePermission,
      handleSubmit,
      handlePermissionSubmit
    }
  }
}
</script>

<style scoped>
.role-management {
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

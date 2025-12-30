<template>
  <div class="data-interface-config">
    <h2>数据接口配置</h2>
    
    <!-- 接口列表 -->
    <div class="interface-list">
      <el-card class="list-card">
        <template #header>
          <div class="card-header">
            <span>数据接口列表</span>
            <el-button type="primary" size="small" @click="dialogVisible = true">添加接口</el-button>
          </div>
        </template>
        
        <el-table :data="interfaces" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="interfaceName" label="接口名称" />
          <el-table-column prop="interfaceType" label="接口类型" width="120">
            <template #default="scope">
              <el-tag v-if="scope.row.interfaceType === 'business'" type="success">工商信息</el-tag>
              <el-tag v-else-if="scope.row.interfaceType === 'judicial'" type="warning">司法信息</el-tag>
              <el-tag v-else-if="scope.row.interfaceType === 'publicOpinion'" type="info">舆情监测</el-tag>
              <el-tag v-else-if="scope.row.interfaceType === 'financial'" type="danger">财务信息</el-tag>
              <el-tag v-else type="primary">其他</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="apiUrl" label="API地址" width="300" />
          <el-table-column prop="isEnabled" label="是否启用" width="100">
            <template #default="scope">
              <el-switch v-model="scope.row.isEnabled" @change="handleStatusChange(scope.row)" />
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <el-button size="small" type="primary" @click="editInterface(scope.row)">编辑</el-button>
              <el-button size="small" type="success" @click="testConnection(scope.row)">测试连接</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
    
    <!-- 添加/编辑接口对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="接口名称">
          <el-input v-model="form.interfaceName" placeholder="请输入接口名称" />
        </el-form-item>
        <el-form-item label="接口类型">
          <el-select v-model="form.interfaceType" placeholder="请选择接口类型">
            <el-option label="工商信息" value="business" />
            <el-option label="司法信息" value="judicial" />
            <el-option label="舆情监测" value="publicOpinion" />
            <el-option label="财务信息" value="financial" />
            <el-option label="上下游关系" value="upstreamDownstream" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="API地址">
          <el-input v-model="form.apiUrl" placeholder="请输入API地址" />
        </el-form-item>
        <el-form-item label="API密钥">
          <el-input v-model="form.apiKey" placeholder="请输入API密钥" type="password" show-password />
        </el-form-item>
        <el-form-item label="请求方式">
          <el-select v-model="form.requestMethod" placeholder="请选择请求方式">
            <el-option label="GET" value="GET" />
            <el-option label="POST" value="POST" />
          </el-select>
        </el-form-item>
        <el-form-item label="请求参数">
          <el-input v-model="form.requestParams" type="textarea" rows="3" placeholder="请输入请求参数（JSON格式）" />
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="form.isEnabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveInterface">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import axios from '../utils/axios'

export default {
  name: 'DataInterfaceConfig',
  data() {
    return {
      interfaces: [],
      dialogVisible: false,
      dialogTitle: '添加接口',
      form: {
        id: null,
        interfaceName: '',
        interfaceType: '',
        apiUrl: '',
        apiKey: '',
        requestMethod: 'GET',
        requestParams: '',
        isEnabled: 1
      }
    }
  },
  mounted() {
    this.loadInterfaces()
  },
  methods: {
    // 加载接口配置列表
    async loadInterfaces() {
      try {
        const response = await axios.get('/admin/risk-control/interface/list')
        if (response.data.code === 200) {
          this.interfaces = response.data.data
        }
      } catch (error) {
        this.$message.error('加载接口配置失败')
        console.error(error)
      }
    },
    
    // 添加接口
    addInterface() {
      this.dialogTitle = '添加接口'
      this.form = {
        id: null,
        interfaceName: '',
        interfaceType: '',
        apiUrl: '',
        apiKey: '',
        requestMethod: 'GET',
        requestParams: '',
        isEnabled: 1
      }
      this.dialogVisible = true
    },
    
    // 编辑接口
    editInterface(interfaceConfig) {
      this.dialogTitle = '编辑接口'
      this.form = JSON.parse(JSON.stringify(interfaceConfig))
      this.dialogVisible = true
    },
    
    // 保存接口配置
    async saveInterface() {
      try {
        let response
        if (this.form.id) {
          // 更新接口配置
          response = await axios.put('/admin/risk-control/interface/update', this.form)
        } else {
          // 添加接口配置
          response = await axios.post('/admin/risk-control/interface/add', this.form)
        }
        
        if (response.data.code === 200) {
          this.$message.success('保存成功')
          this.dialogVisible = false
          this.loadInterfaces()
        }
      } catch (error) {
        this.$message.error('保存失败')
        console.error(error)
      }
    },
    
    // 测试接口连接
    async testConnection(interfaceConfig) {
      try {
        const response = await axios.post(`/admin/risk-control/interface/test/${interfaceConfig.id}`)
        if (response.data.code === 200 && response.data.data) {
          this.$message.success('接口连接测试成功')
        } else {
          this.$message.error('接口连接测试失败')
        }
      } catch (error) {
        this.$message.error('接口连接测试失败')
        console.error(error)
      }
    },
    
    // 更改启用状态
    async handleStatusChange(interfaceConfig) {
      try {
        await axios.put('/admin/risk-control/interface/update', interfaceConfig)
        this.$message.success('状态更新成功')
      } catch (error) {
        this.$message.error('状态更新失败')
        interfaceConfig.isEnabled = !interfaceConfig.isEnabled // 恢复原来的状态
        console.error(error)
      }
    }
  }
}
</script>

<style scoped>
.data-interface-config {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.list-card {
  margin-bottom: 20px;
}
</style>

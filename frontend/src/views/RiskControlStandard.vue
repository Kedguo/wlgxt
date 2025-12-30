<template>
  <div class="risk-control-standard">
    <h2>AI数据标准管理</h2>
    
    <!-- 标准列表 -->
    <div class="standard-list">
      <el-card class="list-card">
        <template #header>
          <div class="card-header">
            <span>AI数据标准列表</span>
            <el-button type="primary" size="small" @click="dialogVisible = true">添加标准</el-button>
          </div>
        </template>
        
        <el-table :data="standards" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="standardName" label="标准名称" />
          <el-table-column prop="industry" label="适用行业" />
          <el-table-column prop="description" label="标准描述" width="300" />
          <el-table-column prop="isDefault" label="是否默认" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.isDefault === 1" type="success">是</el-tag>
              <el-tag v-else type="info">否</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="isEnabled" label="是否启用" width="100">
            <template #default="scope">
              <el-switch v-model="scope.row.isEnabled" @change="handleStatusChange(scope.row)" />
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button size="small" type="primary" @click="editStandard(scope.row)">编辑</el-button>
              <el-button size="small" type="success" @click="setDefault(scope.row)" v-if="scope.row.isDefault !== 1">设为默认</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
    
    <!-- 添加/编辑标准对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="form" label-width="80px">
        <el-form-item label="标准名称">
          <el-input v-model="form.standardName" placeholder="请输入标准名称" />
        </el-form-item>
        <el-form-item label="适用行业">
          <el-select v-model="form.industry" placeholder="请选择适用行业">
            <el-option label="金融" value="金融" />
            <el-option label="制造业" value="制造业" />
            <el-option label="互联网" value="互联网" />
            <el-option label="贸易" value="贸易" />
            <el-option label="房地产" value="房地产" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="标准描述">
          <el-input v-model="form.description" type="textarea" rows="3" placeholder="请输入标准描述" />
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="form.isEnabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveStandard">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import axios from '../utils/axios'

export default {
  name: 'RiskControlStandard',
  data() {
    return {
      standards: [],
      dialogVisible: false,
      dialogTitle: '添加标准',
      form: {
        id: null,
        standardName: '',
        industry: '',
        description: '',
        isEnabled: 1,
        isDefault: 0
      }
    }
  },
  mounted() {
    this.loadStandards()
  },
  methods: {
    // 加载风控标准列表
    async loadStandards() {
      try {
        const response = await axios.get('/admin/risk-control/standard/list')
        if (response.data.code === 200) {
          this.standards = response.data.data
        }
      } catch (error) {
        this.$message.error('加载风控标准失败')
        console.error(error)
      }
    },
    
    // 添加标准
    addStandard() {
      this.dialogTitle = '添加标准'
      this.form = {
        id: null,
        standardName: '',
        industry: '',
        description: '',
        isEnabled: 1,
        isDefault: 0
      }
      this.dialogVisible = true
    },
    
    // 编辑标准
    editStandard(standard) {
      this.dialogTitle = '编辑标准'
      this.form = JSON.parse(JSON.stringify(standard))
      this.dialogVisible = true
    },
    
    // 保存标准
    async saveStandard() {
      try {
        let response
        if (this.form.id) {
          // 更新标准
          response = await axios.put('/admin/risk-control/standard/update', this.form)
        } else {
          // 添加标准
          response = await axios.post('/admin/risk-control/standard/add', this.form)
        }
        
        if (response.data.code === 200) {
          this.$message.success('保存成功')
          this.dialogVisible = false
          this.loadStandards()
        }
      } catch (error) {
        this.$message.error('保存失败')
        console.error(error)
      }
    },
    
    // 设置为默认标准
    async setDefault(standard) {
      try {
        const response = await axios.put(`/admin/risk-control/standard/enable/${standard.id}`)
        if (response.data.code === 200) {
          this.$message.success('设置默认标准成功')
          this.loadStandards()
        }
      } catch (error) {
        this.$message.error('设置默认标准失败')
        console.error(error)
      }
    },
    
    // 更改启用状态
    async handleStatusChange(standard) {
      try {
        await axios.put('/admin/risk-control/standard/update', standard)
        this.$message.success('状态更新成功')
      } catch (error) {
        this.$message.error('状态更新失败')
        standard.isEnabled = !standard.isEnabled // 恢复原来的状态
        console.error(error)
      }
    }
  }
}
</script>

<style scoped>
.risk-control-standard {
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

<template>
  <div class="whitelist-management">
    <!-- 标签页 -->
    <div class="tab-container">
      <el-tabs v-model="activeTab" class="custom-tabs">
        <el-tab-pane label="白名单列表" name="list"></el-tab-pane>
        <el-tab-pane label="批量上传白名单" name="batch"></el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 白名单列表 -->
    <div v-if="activeTab === 'list'">
    
    <!-- 搜索筛选区域 -->
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="姓名">
        <el-input v-model="searchForm.name" placeholder="请输入姓名"></el-input>
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="searchForm.phone" placeholder="请输入手机号"></el-input>
      </el-form-item>
      <el-form-item label="身份证号">
        <el-input v-model="searchForm.idCard" placeholder="请输入身份证号"></el-input>
      </el-form-item>
      <el-form-item label="类别">
        <el-select v-model="searchForm.category" placeholder="请选择类别">
          <el-option label="技术类" value="technical"></el-option>
          <el-option label="设计类" value="design"></el-option>
          <el-option label="营销类" value="marketing"></el-option>
          <el-option label="服务类" value="service"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="签约状态">
        <el-select v-model="searchForm.contractStatus" placeholder="请选择签约状态">
          <el-option label="已签约" value="signed"></el-option>
          <el-option label="未签约" value="unsigned"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择状态">
          <el-option label="待审核" value="pending"></el-option>
          <el-option label="已通过" value="approved"></el-option>
          <el-option label="已拒绝" value="rejected"></el-option>
        </el-select>
      </el-form-item>
      <div class="btn-group">
        <el-button type="primary" class="custom-btn custom-btn-primary">
          <el-icon><Search /></el-icon> 搜索
        </el-button>
        <el-button type="default" class="custom-btn custom-btn-default">
          <el-icon><RefreshRight /></el-icon> 重置
        </el-button>
      </div>
    </el-form>
    
    <!-- 功能按钮区域 -->
    <div class="function-buttons">
      <div class="btn-group">
        <el-button type="primary" class="custom-btn custom-btn-primary" @click="showAddForm = true">
          <el-icon><Plus /></el-icon> 新增白名单
        </el-button>
        <el-button type="primary" class="custom-btn custom-btn-primary" @click="activeTab = 'batch'">
          <el-icon><Upload /></el-icon> 批量新增白名单
        </el-button>
      </div>
      <div class="action-tools">
        <el-button icon="RefreshRight" class="custom-btn custom-btn-default"></el-button>
        <el-button icon="FullScreen" class="custom-btn custom-btn-default"></el-button>
        <el-button icon="Search" class="custom-btn custom-btn-default"></el-button>
      </div>
    </div>
    
    <!-- 说明文字 -->
    <div class="explanation">
      白名单列表中零工可进行对应企业的认证和发放，不进行拦截
    </div>
    
    <!-- 白名单列表 -->
    <el-table :data="whitelistData" stripe style="width: 100%">
      <el-table-column type="index" label="#" width="80"></el-table-column>
      <el-table-column prop="applyTime" label="申请时间" width="180"></el-table-column>
      <el-table-column prop="name" label="姓名" width="120"></el-table-column>
      <el-table-column prop="company" label="所属企业" min-width="180"></el-table-column>
      <el-table-column prop="phone" label="手机号" width="150"></el-table-column>
      <el-table-column prop="idCard" label="身份证号" width="220"></el-table-column>
      <el-table-column prop="bankCard" label="银行卡号" width="180"></el-table-column>
      <el-table-column prop="category" label="类别" width="120">
        <template #default="scope">
          <el-tag v-if="scope.row.category === 'technical'">技术类</el-tag>
          <el-tag v-else-if="scope.row.category === 'design'">设计类</el-tag>
          <el-tag v-else-if="scope.row.category === 'marketing'">营销类</el-tag>
          <el-tag v-else-if="scope.row.category === 'service'">服务类</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="contractStatus" label="签约状态" width="120">
        <template #default="scope">
          <el-tag v-if="scope.row.contractStatus === 'signed'" type="success">已签约</el-tag>
          <el-tag v-else type="warning">未签约</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'pending'" type="info">待审核</el-tag>
          <el-tag v-else-if="scope.row.status === 'approved'" type="success">已通过</el-tag>
          <el-tag v-else-if="scope.row.status === 'rejected'" type="danger">已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <div class="btn-group">
            <el-button type="primary" class="custom-btn custom-btn-primary table-btn" @click="viewDetails(scope.row)">
              <el-icon><View /></el-icon> 详情
            </el-button>
            <!-- 审核按钮，仅当状态为待审核时显示 -->
            <el-button v-if="scope.row.status === 'pending'" type="success" class="custom-btn custom-btn-primary table-btn" @click="approveWhitelist(scope.row)">
              <el-icon><Check /></el-icon> 审核通过
            </el-button>
            <el-button v-if="scope.row.status === 'pending'" type="danger" class="custom-btn custom-btn-primary table-btn" @click="rejectWhitelist(scope.row)">
              <el-icon><Close /></el-icon> 拒绝
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </div>
    
    <!-- 新增白名单对话框 -->
    <el-dialog
      title="新增白名单"
      v-model="showAddForm"
      width="800px">
      <el-form :model="addForm" label-width="80px">
        <!-- 申请人信息 -->
        <el-form-item label="申请人信息" prop="name" required>
          <div class="section-title">
            <el-icon><User /></el-icon> 申请人信息
          </div>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name" required>
              <el-input v-model="addForm.name" placeholder="姓名"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone" required>
              <el-input v-model="addForm.phone" placeholder="手机号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard" required>
              <el-input v-model="addForm.idCard" placeholder="身份证号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类型" prop="type" required>
              <el-select v-model="addForm.type" placeholder="请选择">
                <el-option label="技术类" value="technical"></el-option>
                <el-option label="设计类" value="design"></el-option>
                <el-option label="营销类" value="marketing"></el-option>
                <el-option label="服务类" value="service"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <!-- 材料上传 -->
        <el-form-item label="材料上传">
          <div class="section-title">
            <el-icon><Upload /></el-icon> 材料上传
          </div>
        </el-form-item>
        <div class="upload-section">
          <div class="upload-item">
            <label>身份证人像面：</label>
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              accept="image/*"
              :auto-upload="false"
              :on-change="handleImageChange">
              <img v-if="addForm.idCardFront" :src="addForm.idCardFront" class="avatar">
              <el-button icon="Plus" type="default" class="upload-button">
                <div class="plus-icon">+</div>
              </el-button>
            </el-upload>
          </div>
          <div class="upload-item">
            <label>身份证国徽面：</label>
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              accept="image/*"
              :auto-upload="false"
              :on-change="handleImageChange">
              <img v-if="addForm.idCardBack" :src="addForm.idCardBack" class="avatar">
              <el-button icon="Plus" type="default" class="upload-button">
                <div class="plus-icon">+</div>
              </el-button>
            </el-upload>
          </div>
          <div class="upload-item">
            <label>其他材料：</label>
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              accept="image/*"
              :auto-upload="false"
              :on-change="handleImageChange">
              <img v-if="addForm.otherMaterials" :src="addForm.otherMaterials" class="avatar">
              <el-button icon="Plus" type="default" class="upload-button">
                <div class="plus-icon">+</div>
              </el-button>
            </el-upload>
          </div>
        </div>
        
        <!-- 备注 -->
        <el-form-item label="备注">
          <el-input
            v-model="addForm.remark"
            type="textarea"
            placeholder="请输入备注信息"
            maxlength="500"
            show-word-limit
            rows="3"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddForm = false">取消</el-button>
          <el-button type="success" @click="confirmAdd" style="background-color: #4CAF50; border-color: #4CAF50;">
            提交
          </el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 批量上传白名单对话框 -->
    <el-dialog
      title="上传白名单"
      v-model="showUploadDialog"
      width="600px">
      <div class="upload-dialog-content">
        <p class="upload-notice">为保证服务效率，上传白名单数据请勿超过500行</p>
        <div class="upload-area">
          <el-upload
            class="uploader"
            :show-file-list="false"
            accept=".xlsx,.xls"
            :auto-upload="false"
            :on-change="handleFileChange"
            action="#">
            <div class="upload-placeholder">
              <el-icon class="plus-icon"><Plus /></el-icon>
              <p>请点击上传白名单</p>
            </div>
          </el-upload>
        </div>
        <p class="upload-tip">*请先下载模版录入白名单，再导入</p>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" class="custom-btn custom-btn-primary" @click="downloadTemplate">
            下载模板
          </el-button>
          <el-button @click="showUploadDialog = false">取消</el-button>
          <el-button type="success" class="custom-btn custom-btn-primary" @click="confirmUpload" :disabled="!uploadedFile">
            确认上传白名单
          </el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 白名单详情对话框 -->
    <el-dialog
      title="白名单详情"
      v-model="showDetailsForm"
      width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="姓名">{{ selectedWhitelist.name }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ selectedWhitelist.phone }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ selectedWhitelist.idCard }}</el-descriptions-item>
        <el-descriptions-item label="银行卡号">{{ selectedWhitelist.bankCard }}</el-descriptions-item>
        <el-descriptions-item label="所属企业">{{ selectedWhitelist.company }}</el-descriptions-item>
        <el-descriptions-item label="类别">
          <el-tag v-if="selectedWhitelist.category === 'technical'">技术类</el-tag>
          <el-tag v-else-if="selectedWhitelist.category === 'design'">设计类</el-tag>
          <el-tag v-else-if="selectedWhitelist.category === 'marketing'">营销类</el-tag>
          <el-tag v-else-if="selectedWhitelist.category === 'service'">服务类</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="签约状态">
          <el-tag v-if="selectedWhitelist.contractStatus === 'signed'" type="success">已签约</el-tag>
          <el-tag v-else type="warning">未签约</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ selectedWhitelist.applyTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="selectedWhitelist.status === 'pending'" type="info">待审核</el-tag>
          <el-tag v-else-if="selectedWhitelist.status === 'approved'" type="success">已通过</el-tag>
          <el-tag v-else-if="selectedWhitelist.status === 'rejected'" type="danger">已拒绝</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核时间" :span="2">{{ selectedWhitelist.auditTime || '未审核' }}</el-descriptions-item>
        <el-descriptions-item label="审核人" :span="2">{{ selectedWhitelist.auditor || '未审核' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ selectedWhitelist.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showDetailsForm = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    </div>
    
    <!-- 批量上传白名单列表 -->
    <div v-if="activeTab === 'batch'">
      <h2>批量上传白名单</h2>
      
      <!-- 搜索筛选区域 -->
      <el-form :inline="true" :model="batchSearchForm" class="search-form">
        <el-form-item>
          <el-date-picker
            v-model="batchSearchForm.dateRange"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 300px;">
          </el-date-picker>
        </el-form-item>
        <div class="btn-group">
          <el-button type="primary" class="custom-btn custom-btn-primary">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button type="default" class="custom-btn custom-btn-default">
            <el-icon><RefreshRight /></el-icon> 重置
          </el-button>
        </div>
      </el-form>
      
      <!-- 功能按钮区域 -->
      <div class="function-buttons">
        <div class="btn-group">
          <el-button type="primary" class="custom-btn custom-btn-primary" @click="showUploadDialog = true">
            <el-icon><Upload /></el-icon> 上传白名单
          </el-button>
        </div>
        <div class="action-tools">
          <el-button icon="RefreshRight" class="custom-btn custom-btn-default"></el-button>
          <el-button icon="FullScreen" class="custom-btn custom-btn-default"></el-button>
          <el-button icon="Search" class="custom-btn custom-btn-default"></el-button>
        </div>
      </div>
      
      <!-- 批量上传列表 -->
      <el-table :data="batchUploadData" stripe style="width: 100%">
        <el-table-column type="index" label="#" width="80"></el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="180"></el-table-column>
        <el-table-column prop="batchNo" label="批次号" width="150"></el-table-column>
        <el-table-column prop="companyName" label="企业名称" min-width="180"></el-table-column>
        <el-table-column prop="totalCount" label="总数量" width="100"></el-table-column>
        <el-table-column prop="successCount" label="成功数量" width="100"></el-table-column>
        <el-table-column prop="failCount" label="失败数量" width="100"></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <div class="btn-group">
              <el-button type="primary" class="custom-btn custom-btn-primary table-btn" @click="viewBatchDetails(scope.row)">
                <el-icon><View /></el-icon> 详情
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          @size-change="handleBatchSizeChange"
          @current-change="handleBatchCurrentChange"
          :current-page="batchCurrentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="batchPageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="batchTotal">
        </el-pagination>
      </div>
    </div>
  </div>
</template>

<script>
import { Search, RefreshRight, Plus, Upload, View, Check, Close, FullScreen } from '@element-plus/icons-vue'

export default {
  name: 'FreelancerWhitelist',
  components: {
    Search,
    RefreshRight,
    Plus,
    Upload,
    View,
    Check,
    Close,
    FullScreen
  },
  data() {
    return {
      // 标签页切换
      activeTab: 'list',
      
      // 白名单列表搜索
      searchForm: {
        name: '',
        phone: '',
        idCard: '',
        category: '',
        contractStatus: '',
        status: ''
      },
      
      // 批量上传搜索
      batchSearchForm: {
        dateRange: [new Date(new Date().setDate(new Date().getDate() - 7)), new Date()]
      },
      
      // 对话框状态
      showAddForm: false,
      showDetailsForm: false,
      showUploadDialog: false,
      
      // 新增表单
      addForm: {
        name: '',
        phone: '',
        idCard: '',
        type: '',
        idCardFront: '',
        idCardBack: '',
        otherMaterials: '',
        remark: ''
      },
      
      // 上传文件
      uploadedFile: null,
      
      // 选中数据
      selectedWhitelist: {},
      
      // 白名单列表数据
      whitelistData: [
        {
          id: 1,
          name: '张良英',
          phone: '15905471100',
          idCard: '370826196606071234',
          bankCard: '6222021234567890123',
          company: '某某科技有限公司',
          category: 'technical',
          contractStatus: 'signed',
          status: 'approved',
          applyTime: '2025-09-17 10:30:00',
          auditTime: '2025-09-17 11:00:00',
          auditor: '管理员'
        },
        {
          id: 2,
          name: '李小明',
          phone: '13805472200',
          idCard: '370826198808085678',
          bankCard: '6222021234567890456',
          company: '某某贸易有限公司',
          category: 'marketing',
          contractStatus: 'unsigned',
          status: 'pending',
          applyTime: '2025-09-16 14:20:00'
        },
        {
          id: 3,
          name: '王小红',
          phone: '13905473300',
          idCard: '370826199203159012',
          bankCard: '6222021234567890789',
          company: '某某服务有限公司',
          category: 'service',
          contractStatus: 'signed',
          status: 'rejected',
          applyTime: '2025-09-15 09:15:00',
          auditTime: '2025-09-15 10:30:00',
          auditor: '管理员',
          remark: '信息不完整'
        }
      ],
      
      // 批量上传列表数据
      batchUploadData: [
        {
          id: 1,
          applyTime: '2025-11-28 14:30:00',
          batchNo: '20251128001',
          companyName: '某某科技有限公司',
          totalCount: 100,
          successCount: 95,
          failCount: 5
        },
        {
          id: 2,
          applyTime: '2025-12-01 09:15:00',
          batchNo: '20251201002',
          companyName: '某某贸易有限公司',
          totalCount: 50,
          successCount: 50,
          failCount: 0
        },
        {
          id: 3,
          applyTime: '2025-12-05 16:45:00',
          batchNo: '20251205003',
          companyName: '某某服务有限公司',
          totalCount: 80,
          successCount: 75,
          failCount: 5
        }
      ],
      
      // 分页数据
      currentPage: 1,
      pageSize: 10,
      total: 100,
      
      // 批量上传分页
      batchCurrentPage: 1,
      batchPageSize: 10,
      batchTotal: 30
    }
  },
  methods: {
    handleSizeChange(val) {
      this.pageSize = val
      console.log(`每页 ${val} 条`)
    },
    handleCurrentChange(val) {
      this.currentPage = val
      console.log(`当前页: ${val}`)
    },
    viewDetails(row) {
      this.selectedWhitelist = row
      this.showDetailsForm = true
    },
    handleImageChange(file, fileList) {
      // 这里处理图片上传，使用FileReader将图片转为base64
      const reader = new FileReader()
      reader.onload = (e) => {
        // 根据上传的位置设置不同的字段
        if (fileList.length > 0) {
          // 这里可以根据实际情况判断是哪个上传组件触发的
          // 简单实现，根据文件名或其他特征判断
          if (file.name.includes('front')) {
            this.addForm.idCardFront = e.target.result
          } else if (file.name.includes('back')) {
            this.addForm.idCardBack = e.target.result
          } else {
            this.addForm.otherMaterials = e.target.result
          }
        }
      }
      reader.readAsDataURL(file.raw)
    },
    confirmAdd() {
      // 这里可以添加新增白名单的API调用
      this.showAddForm = false
      this.$message.success('新增白名单成功')
      // 重置表单
      this.addForm = {
        name: '',
        phone: '',
        idCard: '',
        type: '',
        idCardFront: '',
        idCardBack: '',
        otherMaterials: '',
        remark: ''
      }
    },
    // 批量上传相关方法
    handleFileChange(file, fileList) {
      this.uploadedFile = file
    },
    downloadTemplate() {
      // 这里可以实现模板下载功能
      // 简单示例，实际项目中应该从后端获取模板文件
      this.$message.success('模板下载功能已触发')
    },
    confirmUpload() {
      // 这里可以实现文件上传功能
      this.$message.success('白名单上传成功')
      this.showUploadDialog = false
      this.uploadedFile = null
    },
    viewBatchDetails(row) {
      // 查看批量上传详情
      this.$message.info(`查看批次 ${row.batchNo} 详情`)
    },
    handleBatchSizeChange(val) {
      this.batchPageSize = val
      console.log(`每页 ${val} 条`)
    },
    handleBatchCurrentChange(val) {
      this.batchCurrentPage = val
      console.log(`当前页: ${val}`)
    },
    approveWhitelist(row) {
      this.$confirm('确定要审核通过该白名单吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 这里可以添加审核通过的API调用
        row.status = 'approved'
        row.auditTime = new Date().toLocaleString()
        row.auditor = '当前管理员'
        this.$message.success('审核通过成功')
      }).catch(() => {
        this.$message.info('已取消审核')
      })
    },
    rejectWhitelist(row) {
      this.$prompt('请输入拒绝理由', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPattern: /^[\s\S]+$/,
        inputErrorMessage: '请输入拒绝理由'
      }).then(({ value }) => {
        // 这里可以添加拒绝的API调用
        row.status = 'rejected'
        row.auditTime = new Date().toLocaleString()
        row.auditor = '当前管理员'
        row.remark = value
        this.$message.success('拒绝成功')
      }).catch(() => {
        this.$message.info('已取消拒绝')
      })
    },
    // 组件销毁时清理引用，防止DOM引用错误
    destroyed() {
      // 清理文件上传相关引用
      this.uploadedFile = null
      // 清理表单数据
      this.addForm = {}
      // 清理显示状态
      this.showUploadDialog = false
      this.showAddForm = false
      this.showDetailsForm = false
    }
  }
}
</script>

<style scoped>
.whitelist-management {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.function-buttons {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.explanation {
  background-color: #e8f5e9;
  color: #4caf50;
  padding: 10px 15px;
  border-radius: 4px;
  margin-bottom: 20px;
  font-size: 14px;
}

.action-tools {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 对话框样式 */
.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.upload-section {
  display: flex;
  gap: 30px;
  margin-bottom: 20px;
}

.upload-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.upload-item label {
  font-size: 14px;
  color: #666;
}

.avatar-uploader {
  position: relative;
  width: 120px;
  height: 120px;
}

.upload-button {
  width: 120px;
  height: 120px;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  background-color: #fafafa;
  display: flex;
  justify-content: center;
  align-items: center;
}

.plus-icon {
  font-size: 24px;
  color: #999;
}

.avatar {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 4px;
}

/* 标签页样式 */
.tab-container {
  margin-bottom: 20px;
}

.custom-tabs .el-tabs__item {
  font-size: 16px;
  font-weight: 500;
}

/* 批量上传对话框样式 */
.upload-dialog-content {
  text-align: center;
}

.upload-notice {
  margin-bottom: 20px;
  color: #666;
}

.upload-area {
  margin-bottom: 15px;
}

.uploader {
  width: 100%;
}

.upload-placeholder {
  width: 200px;
  height: 150px;
  margin: 0 auto;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-placeholder:hover {
  border-color: #409eff;
}

.upload-placeholder .plus-icon {
  font-size: 40px;
  color: #409eff;
  margin-bottom: 10px;
}

.upload-tip {
  color: #f56c6c;
  font-size: 12px;
  text-align: left;
}
</style>
<template>
  <div class="settlement">
    <!-- 结算打款账户板块 -->
    <div class="section-card">
      <h2 class="section-title">结算打款账户</h2>
      <div class="account-info">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8">
            <div class="account-item">
              <label class="account-label">开户银行</label>
              <div class="account-value">{{ accountInfo.bankName }}</div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8">
            <div class="account-item">
              <label class="account-label">银行账户</label>
              <div class="account-value">{{ accountInfo.accountNumber }}</div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8">
            <div class="account-item">
              <label class="account-label">开户名称</label>
              <div class="account-value">{{ accountInfo.accountName }}</div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8">
            <div class="account-item balance-item">
              <label class="account-label">当前余额</label>
              <div class="balance-value">{{ accountInfo.balance.toFixed(2) }} 元</div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="24" :md="16">
            <div class="account-actions">
              <el-button type="primary" @click="showWithdrawDialog = true">
                <el-icon name="RefreshRight" />
                提现
              </el-button>
              <el-button type="success" @click="showDepositDialog = true">
                <el-icon name="UploadFilled" />
                充值
              </el-button>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <!-- 结算注意事项板块 -->
    <div class="section-card">
      <h2 class="section-title">结算注意事项</h2>
      <div class="notice-content">
        <!-- 政策通知条 -->
        <div class="policy-notice">
          10月1日起根据国税局要求，本平台将为自由职业者预扣预缴个税及增值税<a href="#" class="policy-link">《相关政策法规》</a>
          <br />支付前会根据自由职业者历史发放进行税额试算，试算结果可能与实际扣款存在差异，请以账单支付后的实际税额为准
        </div>
        <!-- 注意事项列表 -->
        <ul class="notice-list">
          <li class="notice-item">
            <span class="notice-number">1</span>
            <span class="notice-text">年龄限制：18-60岁；</span>
          </li>
          <li class="notice-item">
            <span class="notice-number">2</span>
            <span class="notice-text">以下人员不得结算：</span>
            <ul class="sub-notice-list">
              <li>①军人、公职人员等国家规定禁止从事兼职或经商的人员；</li>
              <li>②公司法定代表人、股东、董事、监事等或从其他所属公司（占股25%及以上）取得收入的人员；</li>
              <li>③公司雇员或其他与公司具有劳动/劳务合同关系的人员；</li>
            </ul>
          </li>
          <li class="notice-item">
            <span class="notice-number">3</span>
            <span class="notice-text">真实业务，真实结算，结算资金不得回流；</span>
          </li>
        </ul>
      </div>
    </div>

    <!-- 创建结算单和进入测算功能板块 -->
    <div class="section-card">
      <h2 class="section-title">结算操作</h2>
      <div class="operation-content">
        <el-button type="primary" size="large" @click="handleAdd" class="operation-btn">
          <el-icon name="Plus" />
          创建结算单
        </el-button>
        <el-button type="success" size="large" @click="handleCalculateTax" class="operation-btn">
          <el-icon name="Document" />
          进入测算
        </el-button>
        <div class="operation-desc">
          <div class="desc-item">
            <i class="el-icon-info"></i>
            <span>创建结算单可选择批量导入或手动添加结算明细</span>
          </div>
          <div class="desc-item">
            <i class="el-icon-info"></i>
            <span>进入测算可预先计算税额和结算金额，了解税务影响</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 结算单记录查询板块 -->
    <div class="section-card">
      <h2 class="section-title">结算单记录查询</h2>
      
      <!-- 搜索和筛选区域 -->
      <div class="search-container query-card">
        <el-form :model="searchForm" label-width="100px" size="small" class="query-form">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :lg="6">
              <el-input
                v-model="searchForm.settlementNo"
                placeholder="结算单号"
                prefix-icon="Document"
              />
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
              <el-select
                v-model="searchForm.companyId"
                placeholder="结算企业"
                clearable
              >
                <el-option
                  v-for="company in companyOptions"
                  :key="company.id"
                  :label="company.companyName"
                  :value="company.id"
                />
              </el-select>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
              <el-select
                v-model="searchForm.settlementType"
                placeholder="结算类型"
                clearable
              >
                <el-option label="批量结算" value="1" />
                <el-option label="单笔结算" value="0" />
              </el-select>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="6">
              <el-select
                v-model="searchForm.status"
                placeholder="结算状态"
                clearable
              >
                <el-option label="待支付" value="0" />
                <el-option label="支付中" value="1" />
                <el-option label="已经支付" value="2" />
                <el-option label="已开票" value="3" />
                <el-option label="已完成" value="4" />
              </el-select>
            </el-col>
            <el-col :xs="24" :sm="12" :lg="12">
              <el-date-picker
                v-model="searchForm.settlementDate"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 100%"
              />
            </el-col>
            <el-col :xs="24" :sm="12" :lg="12">
              <div class="filter-buttons">
                <el-button type="primary" @click="handleSearch">
                  <el-icon><search /></el-icon>
                  查询
                </el-button>
                <el-button @click="handleReset">
                  <el-icon><refresh-right /></el-icon>
                  重置
                </el-button>
                <el-button type="info" @click="handleExport">
                  <el-icon><download /></el-icon>
                  导出查询结果
                </el-button>
              </div>
            </el-col>
          </el-row>
        </el-form>
      </div>
      
      <!-- 数据表格 -->
      <div class="table-container">
        <el-table
          v-loading="loading"
          :data="settlementList"
          border
          stripe
          style="width: 100%"
          @selection-change="handleSelectionChange"
          class="query-table"
        >
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column prop="settlementNo" label="结算单号" min-width="180" show-overflow-tooltip />
          <el-table-column prop="companyName" label="结算企业" min-width="180" show-overflow-tooltip />
          <el-table-column prop="settlementType" label="结算类型" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.settlementType === 1 ? 'success' : 'info'">
                {{ scope.row.settlementType === 1 ? '批量结算' : '单笔结算' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="totalAmount" label="总金额" width="120" align="right">
            <template #default="scope">
              {{ scope.row.totalAmount.toLocaleString('zh-CN', { style: 'currency', currency: 'CNY' }) }}
            </template>
          </el-table-column>
          <el-table-column prop="totalTax" label="总税额" width="120" align="right">
            <template #default="scope">
              {{ scope.row.totalTax.toLocaleString('zh-CN', { style: 'currency', currency: 'CNY' }) }}
            </template>
          </el-table-column>
          <el-table-column prop="actualAmount" label="实际金额" width="120" align="right">
            <template #default="scope">
              {{ scope.row.actualAmount.toLocaleString('zh-CN', { style: 'currency', currency: 'CNY' }) }}
            </template>
          </el-table-column>
          <el-table-column prop="settlementDate" label="结算日期" width="180" />
          <el-table-column prop="status" label="结算状态" width="120">
            <template #default="scope">
              <el-tag :type="getStatusColor(scope.row.status)">
                {{ getStatusName(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">
              <el-icon><view /></el-icon>
              查看详情
            </el-button>
            <el-button type="warning" size="small" @click="handleEdit(scope.row)" :disabled="scope.row.status >= 2">
              <el-icon><edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)" :disabled="scope.row.status >= 2">
              <el-icon><delete /></el-icon>
              删除
            </el-button>
            <el-button type="success" size="small" @click="approveSettlement(scope.row)" v-if="scope.row.status === 1 || scope.row.status === 2">
              <el-icon><check /></el-icon>
              支付确认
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
    </div>
    
    <!-- 结算单详情对话框 -->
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
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="结算单号" prop="settlementNo">
              <el-input v-model="form.settlementNo" placeholder="自动生成" readonly />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结算企业" prop="companyId">
              <el-select v-model="form.companyId" placeholder="请选择结算企业" :disabled="isReadOnly">
                <el-option
                  v-for="company in companyOptions"
                  :key="company.id"
                  :label="company.companyName"
                  :value="company.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="关联任务" prop="taskId">
              <el-select v-model="form.taskId" placeholder="请选择关联任务" :disabled="isReadOnly">
                <el-option
                  v-for="task in taskOptions"
                  :key="task.id"
                  :label="task.taskName"
                  :value="task.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="结算类型" prop="settlementType">
          <el-radio-group v-model="form.settlementType" :disabled="isReadOnly">
            <el-radio label="1">批量结算</el-radio>
          </el-radio-group>
        </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结算日期" prop="settlementDate">
          <el-input
            v-model="form.settlementDate"
            placeholder="自动生成"
            readonly
            :disabled="isReadOnly"
            style="width: 100%"
          />
        </el-form-item>
          </el-col>
        </el-row>
        
        <!-- 批量结算上传区域 -->
        <el-row v-if="form.settlementType === '1'" :gutter="20">
          <el-col :span="24">
            <el-form-item label="批量结算数据">
              <!-- 操作按钮区域 -->
              <div class="operation-buttons">
                <el-button type="primary" size="large" @click="handleDownloadTemplate" :disabled="isReadOnly">
                  下载表格模板
                </el-button>
                <el-button type="primary" size="large" @click="triggerFileUpload" :disabled="isReadOnly">
                  上传表格
                </el-button>
                <el-button type="danger" size="large" @click="clearFile" :disabled="isReadOnly">
                  删除
                </el-button>
              </div>
              
              <!-- 文件上传区域 -->
              <div v-if="selectedFileName" class="file-info">
                <el-icon><document /></el-icon>
                <span>{{ selectedFileName }}</span>
                <el-button type="text" size="small" @click="clearFile">
                  <el-icon><delete /></el-icon>
                </el-button>
              </div>
              <!-- 隐藏的文件上传组件 -->
              <input 
                ref="fileInputRef" 
                type="file" 
                style="display: none;"
                accept=".xlsx,.xls"
                @change="handleFileSelect"
                :disabled="isReadOnly"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="结算说明" prop="remark">
          <el-input
            v-model="form.remark"
            placeholder="请输入结算说明"
            type="textarea"
            rows="3"
            :disabled="isReadOnly"
          />
        </el-form-item>
        <el-form-item label="结算状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择结算状态">
            <el-option label="待支付" value="0" />
            <el-option label="支付中" value="1" />
            <el-option label="已经支付" value="2" />
            <el-option label="已开票" value="3" />
            <el-option label="已完成" value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <!-- 结算明细 -->
      <el-card v-if="form.id" shadow="never" class="detail-card">
        <template #header>
          <div class="card-header">
            <span>结算明细</span>
          </div>
        </template>
        <el-table :data="settlementDetails" stripe style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="freelancerName" label="灵工姓名" min-width="100" />
          <el-table-column prop="taskName" label="任务名称" min-width="150" />
          <el-table-column prop="amount" label="结算金额" width="120">
            <template #default="scope">
              {{ scope.row.amount.toFixed(2) }} 元
            </template>
          </el-table-column>
          <el-table-column prop="tax" label="税额" width="120">
            <template #default="scope">
              {{ scope.row.tax.toFixed(2) }} 元
            </template>
          </el-table-column>
          <el-table-column prop="actualAmount" label="实际金额" width="120">
            <template #default="scope">
              {{ scope.row.actualAmount.toFixed(2) }} 元
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="150" />
        </el-table>
      </el-card>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button v-if="!isReadOnly" type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 批量导入对话框 -->
    <el-dialog
      v-model="importDialogVisible"
      title="派单任务打款"
      width="800px"
    >
      <!-- 流程指示器 -->
      <div class="process-indicator">
        <div class="process-step active">
          <span class="step-number">1</span>
          <span class="step-label">打款批次提交</span>
        </div>
        <div class="process-line"></div>
        <div class="process-step">
          <span class="step-number">2</span>
          <span class="step-label">服务商接单审核</span>
        </div>
        <div class="process-line"></div>
        <div class="process-step">
          <span class="step-number">3</span>
          <span class="step-label">打款成功</span>
        </div>
      </div>

      <!-- 温馨提示区域 -->
      <div class="tips-section">
        <h4 style="color: #f56c6c; margin-bottom: 10px;">温馨提示:</h4>
        <ol style="margin-left: 20px; margin-bottom: 0;">
          <li>收款人需要先进行签约。</li>
          <li>下载批量打款模板并完成信息填写。</li>
          <li>单批次结算最大支持500条订单。</li>
        </ol>
      </div>

      <!-- 操作按钮区域 -->
      <div class="operation-buttons">
        <el-button type="primary" size="large" @click="handleDownloadTemplate">
          下载批量打款模板
        </el-button>
        <el-button type="primary" size="large" @click="triggerFileUpload">
          上传批量打款文件
        </el-button>
        <!-- 隐藏的文件上传组件 -->
        <input 
          ref="fileInputRef" 
          type="file" 
          style="display: none;"
          accept=".xlsx,.xls"
          @change="handleFileSelect"
        />
      </div>

      <!-- 文件上传区域 -->
      <div v-if="selectedFileName" class="file-info">
        <el-icon><document /></el-icon>
        <span>{{ selectedFileName }}</span>
        <el-button type="text" size="small" @click="clearFile">
          <el-icon><delete /></el-icon>
        </el-button>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="importDialogVisible = false">关闭</el-button>
        </span>
      </template>
      </el-dialog>
      
      <!-- 结算审核对话框 -->
      <el-dialog
        v-model="auditVisible"
        title="确认支付"
        width="400px"
        :close-on-click-modal="false"
      >
        <el-form :model="auditForm" label-width="80px">
          <el-form-item label="审核意见">
            <el-input
              v-model="auditForm.comment"
              type="textarea"
              :rows="4"
              placeholder="请输入审核意见（可选）"
            />
          </el-form-item>
          <!-- 审核通过时需要输入密码 -->
          <el-form-item 
            label="审核密码" 
            prop="password"
          >
            <el-input
              v-model="auditForm.password"
              type="password"
              placeholder="请输入6位数字审核密码"
              maxlength="6"
              show-password
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="auditVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmAudit" :loading="confirming">确认支付</el-button>
        </template>
      </el-dialog>
      
      <!-- 测算弹窗组件 -->
    <TaxCalculator
      ref="calculatorRef"
      :visible="showCalculator"
      @close="handleCalculatorClose"
    />
      <!-- 提现对话框 -->
      <el-dialog
        v-model="showWithdrawDialog"
        title="提现申请"
        width="500px"
        center
      >
        <el-form :model="withdrawForm" :rules="withdrawRules" ref="withdrawFormRef" label-width="100px">
          <el-form-item label="提现金额" prop="amount">
            <el-input
              v-model.number="withdrawForm.amount"
              type="number"
              placeholder="请输入提现金额"
              :min="0.01"
              :max="accountInfo.balance"
              :step="0.01"
            />
            <div class="balance-hint">可用余额：{{ accountInfo.balance.toFixed(2) }} 元</div>
          </el-form-item>
          <el-form-item label="提现账户" prop="accountName">
            <el-input
              v-model="withdrawForm.accountName"
              placeholder="请输入提现账户名称"
            />
          </el-form-item>
          <el-form-item label="开户银行" prop="bankName">
            <el-input
              v-model="withdrawForm.bankName"
              placeholder="请输入开户银行"
            />
          </el-form-item>
          <el-form-item label="银行账号" prop="bankAccount">
            <el-input
              v-model="withdrawForm.bankAccount"
              placeholder="请输入银行账号"
            />
          </el-form-item>
          <el-form-item label="提现备注" prop="remark">
            <el-input
              v-model="withdrawForm.remark"
              type="textarea"
              placeholder="请输入提现备注（可选）"
              rows="3"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showWithdrawDialog = false">取消</el-button>
          <el-button type="primary" @click="submitWithdraw" :loading="withdrawLoading">提交提现申请</el-button>
        </template>
      </el-dialog>

      <!-- 充值对话框 -->
      <el-dialog
        v-model="showDepositDialog"
        title="充值申请"
        width="500px"
        center
      >
        <el-form :model="depositForm" :rules="depositRules" ref="depositFormRef" label-width="100px">
          <el-form-item label="充值金额" prop="amount">
            <el-input
              v-model.number="depositForm.amount"
              type="number"
              placeholder="请输入充值金额"
              :min="0.01"
              :step="0.01"
            />
          </el-form-item>
          <el-form-item label="打款回执" prop="receipt">
            <el-upload
              class="upload-demo"
              action=""
              :on-change="handleReceiptUpload"
              :before-upload="beforeReceiptUpload"
              :auto-upload="false"
              :limit="1"
              accept=".jpg,.jpeg,.png,.pdf"
              :file-list="depositForm.receiptFileList"
            >
              <el-button type="primary">上传回执</el-button>
              <template #tip>
                <div class="el-upload__tip">
                  请上传JPG、PNG或PDF格式的打款回执，文件大小不超过10MB
                </div>
              </template>
            </el-upload>
          </el-form-item>
          <el-form-item label="充值备注" prop="remark">
            <el-input
              v-model="depositForm.remark"
              type="textarea"
              placeholder="请输入充值备注（可选）"
              rows="3"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showDepositDialog = false">取消</el-button>
          <el-button type="primary" @click="submitDeposit" :loading="depositLoading">提交充值申请</el-button>
        </template>
      </el-dialog>

      <!-- 资金流水记录板块 -->
      <div class="section-card">
        <h2 class="section-title">资金流水记录</h2>
        <div class="search-container query-card">
          <el-form :model="flowSearchForm" label-width="100px" size="small" class="query-form">
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8">
                <el-form-item label="交易类型">
                  <el-select v-model="flowSearchForm.type" placeholder="请选择交易类型" clearable>
                    <el-option label="全部" value="" />
                    <el-option label="提现" value="withdraw" />
                    <el-option label="充值" value="deposit" />
                    <el-option label="结算" value="settlement" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12" :md="8">
                <el-form-item label="交易状态">
                  <el-select v-model="flowSearchForm.status" placeholder="请选择交易状态" clearable>
                    <el-option label="全部" value="" />
                    <el-option label="待审核" value="pending" />
                    <el-option label="已通过" value="approved" />
                    <el-option label="已拒绝" value="rejected" />
                    <el-option label="已完成" value="completed" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12" :md="8">
                <el-form-item label="日期范围">
                  <el-date-picker
                    v-model="flowSearchForm.dateRange"
                    type="daterange"
                    range-separator="至"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <div class="filter-buttons">
              <el-button type="primary" @click="searchFlowRecords">查询</el-button>
              <el-button @click="resetFlowSearch">重置</el-button>
            </div>
          </el-form>
        </div>
        <el-table :data="flowRecordsList" style="width: 100%" stripe>
          <el-table-column prop="id" label="流水号" width="180" />
          <el-table-column prop="transactionTime" label="交易时间" width="180" />
          <el-table-column prop="type" label="交易类型">
            <template #default="scope">
              <el-tag :type="getFlowTypeColor(scope.row.type)">{{ getFlowTypeName(scope.row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="交易金额" width="120">
            <template #default="scope">
              <span :class="scope.row.type === 'withdraw' ? 'amount-out' : 'amount-in'">
                {{ scope.row.type === 'withdraw' ? '-' : '+' }}{{ scope.row.amount.toFixed(2) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="交易状态">
            <template #default="scope">
              <el-tag :type="getFlowStatusColor(scope.row.status)">{{ getFlowStatusName(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        </el-table>
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="flowPagination.currentPage"
            v-model:page-size="flowPagination.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="flowPagination.total"
            @size-change="handleFlowSizeChange"
            @current-change="handleFlowCurrentChange"
          />
        </div>
      </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Document, Plus, RefreshRight, View, Edit, Delete, Upload, UploadFilled, Check } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import TaxCalculator from '../components/TaxCalculator.vue'
import axios from '../utils/axios'

export default {
  name: 'Settlement',
  components: {
    Document,
    Plus,
    RefreshRight,
    View,
    Edit,
    Delete,
    Upload,
    UploadFilled,
    TaxCalculator
  },
  setup() {
    // 初始化路由
    const router = useRouter()
    
    // 确保路由实例正确初始化
    if (!router) {
      console.error('路由实例初始化失败')
      ElMessage.error('系统初始化失败，请刷新页面重试')
    }
    
    // 结算打款账户信息 - 添加默认值以确保页面正常渲染
    const accountInfo = reactive({
      bankName: '招商银行深圳分行',
      accountNumber: '6225 **** **** 3456',
      accountName: '某某科技有限公司',
      balance: 1258000.50
    })
    
    // 提现和充值相关数据
    const showWithdrawDialog = ref(false)
    const showDepositDialog = ref(false)
    const withdrawLoading = ref(false)
    const depositLoading = ref(false)
    const withdrawFormRef = ref()
    const depositFormRef = ref()
    
    const withdrawForm = reactive({
      amount: null,
      accountName: '',
      bankName: '',
      bankAccount: '',
      remark: ''
    })
    
    const depositForm = reactive({
      amount: null,
      receipt: null,
      receiptFileList: [],
      remark: ''
    })
    
    const withdrawRules = {
      amount: [
        { required: true, message: '请输入提现金额', trigger: 'blur' },
        { type: 'number', min: 0.01, message: '提现金额必须大于0', trigger: 'blur' },
        { 
          validator: (rule, value, callback) => {
            if (value > accountInfo.balance) {
              callback(new Error('提现金额不能超过可用余额'))
            } else {
              callback()
            }
          },
          trigger: 'blur'
        }
      ],
      accountName: [
        { required: true, message: '请输入提现账户名称', trigger: 'blur' }
      ],
      bankName: [
        { required: true, message: '请输入开户银行', trigger: 'blur' }
      ],
      bankAccount: [
        { required: true, message: '请输入银行账号', trigger: 'blur' }
      ]
    }
    
    const depositRules = {
      amount: [
        { required: true, message: '请输入充值金额', trigger: 'blur' },
        { type: 'number', min: 0.01, message: '充值金额必须大于0', trigger: 'blur' }
      ],
      receipt: [
        { required: true, message: '请上传打款回执', trigger: 'change' }
      ]
    }
    
    // 资金流水记录相关数据
    const flowSearchForm = reactive({
      type: '',
      status: '',
      dateRange: []
    })
    
    const flowRecordsList = ref([])
    const flowPagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    // 搜索表单
    const searchForm = reactive({
      settlementNo: '',
      companyId: '',
      settlementType: '',
      status: '',
      settlementDate: []
    })

    // 响应式数据初始化
    const settlementList = ref([])
    const selectedSettlements = ref([])
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })
    
    // 加载状态
    const loading = ref(false)

    // 对话框状态
    const dialogVisible = ref(false)
    const importDialogVisible = ref(false)
    const dialogTitle = ref('创建结算单')
    const formRef = ref(null)
    
    // 表单数据
    const form = reactive({
      id: null,
      settlementNo: '',
      companyId: '',
      taskId: '',
      settlementType: '1',
      totalAmount: 0,
      totalTax: 0,
      actualAmount: 0,
      settlementDate: null,
      status: '0',
      remark: ''
    })
    
    // 是否为只读模式（用于查看详情）
    const isReadOnly = ref(false)
    
    // 处理路由参数
    onMounted(() => {
      try {
        // 从路由参数中获取mode
        const routeMode = new URLSearchParams(window.location.search).get('mode')
        if (routeMode === 'view') {
          isReadOnly.value = true
        }
      } catch (error) {
        console.error('处理路由参数失败:', error)
      }
      
      // 初始化时加载资金流水记录
      searchFlowRecords()
    })

    // 表单验证规则
    const rules = reactive({
      companyId: [{ required: true, message: '请选择结算企业', trigger: 'change' }],
      taskId: [{
        required: (rule, value, callback) => {
          // 仅在非批量结算模式下（settlementType !== '1'）要求关联任务
          return form.settlementType !== '1' && !value;
        },
        message: '请选择关联任务',
        trigger: 'change'
      }],
      settlementType: [{ required: true, message: '请选择结算类型', trigger: 'change' }]
    })

    // 企业选项（模拟数据）
    const companyOptions = ref([
      { id: 1, companyName: '科技有限公司' },
      { id: 2, companyName: '贸易有限公司' }
    ])
    
    // 任务选项（模拟数据）
    const taskOptions = ref([
      { id: 1, taskName: '网站开发项目' },
      { id: 2, taskName: '数据录入任务' },
      { id: 3, taskName: 'UI设计项目' },
      { id: 4, taskName: '软件开发任务' }
    ])

    // 结算明细（模拟数据）
    const settlementDetails = ref([
      {
        id: 1,
        freelancerName: '张三',
        taskName: '网站开发任务',
        amount: 50000,
        tax: 1500,
        actualAmount: 48500,
        remark: '项目完成'
      },
      {
        id: 2,
        freelancerName: '李四',
        taskName: '数据录入任务',
        amount: 100,
        tax: 3,
        actualAmount: 97,
        remark: '按日结算'
      }
    ])

    // 审核对话框
    const auditVisible = ref(false)
    const confirming = ref(false)
    const auditForm = reactive({
      comment: '',
      password: ''
    })
    const currentAuditSettlement = ref(null)

    // 模拟数据 - 增加更多数据以丰富展示
    const mockSettlementList = [
      {
        id: 1,
        settlementNo: 'JS202401150001',
        companyId: 1,
        companyName: '科技有限公司',
        settlementType: 1,
        totalAmount: 50100,
        totalTax: 1503,
        actualAmount: 48597,
        settlementDate: '2024-01-15',
        status: 2,
        createTime: '2024-01-15 10:30:00'
      },
      {
        id: 2,
        settlementNo: 'JS202401160001',
        companyId: 2,
        companyName: '贸易有限公司',
        settlementType: 0,
        totalAmount: 100,
        totalTax: 3,
        actualAmount: 97,
        settlementDate: '2024-01-16',
        status: 4,
        createTime: '2024-01-16 14:20:00'
      },
      {
        id: 3,
        settlementNo: 'JS202401170001',
        companyId: 1,
        companyName: '科技有限公司',
        settlementType: 1,
        totalAmount: 25000,
        totalTax: 750,
        actualAmount: 24250,
        settlementDate: '2024-01-17',
        status: 0,
        createTime: '2024-01-17 09:15:00'
      }
    ]
    
    // 批量导入相关
    const selectedFileName = ref('')
    const fileInputRef = ref(null)
    let currentImportFile = null
    
    // 从测算页面传递过来的配置
    const calculatorPlan = ref(null)
    
    // 测算弹窗相关
    const showCalculator = ref(false)
    const calculatorRef = ref(null)

    // 获取结算单列表 - 添加防重复请求和错误边界
    const getSettlementList = async () => {
      // 防止重复请求
      if (loading.value) return
      
      loading.value = true
      try {
        // 模拟网络延迟，提高真实感
        await new Promise(resolve => setTimeout(resolve, 300))
        
        // 模拟数据
        settlementList.value = mockSettlementList
        pagination.total = mockSettlementList.length
      } catch (error) {
        console.error('获取结算单列表失败:', error)
        ElMessage.error('获取数据失败，请稍后重试')
        // 失败时设置空数组，避免渲染错误
        settlementList.value = []
        pagination.total = 0
      } finally {
        loading.value = false
      }
    }

    // 获取状态名称 - 添加安全检查
    const getStatusName = (status) => {
      const statusMap = {
        0: '待支付',
        1: '支付中',
        2: '已经支付',
        3: '已开票',
        4: '已完成'
      }
      return statusMap[status] || '未知状态'
    }

    // 获取状态颜色 - 添加安全检查
    const getStatusColor = (status) => {
      const colorMap = {
        0: 'info',
        1: 'warning',
        2: 'success',
        3: 'primary',
        4: 'success'
      }
      return colorMap[status] || 'default'
    }

    // 搜索
    const handleSearch = () => {
      pagination.currentPage = 1
      getSettlementList()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        settlementNo: '',
        companyId: '',
        settlementType: '',
        status: '',
        settlementDate: []
      })
      pagination.currentPage = 1
      getSettlementList()
    }

    // 分页大小变化
    const handleSizeChange = (size) => {
      pagination.pageSize = size
      getSettlementList()
    }

    // 当前页码变化
    const handleCurrentChange = (current) => {
      pagination.currentPage = current
      getSettlementList()
    }

    // 选择变化
    const handleSelectionChange = (selection) => {
      selectedSettlements.value = selection || []
    }

    // 格式化当前日期为 YYYY-MM-DD 格式
    const formatCurrentDate = () => {
      const now = new Date()
      const year = now.getFullYear()
      const month = String(now.getMonth() + 1).padStart(2, '0')
      const day = String(now.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }
    
    // 新增结算单 - 添加错误处理
    const handleAdd = () => {
      try {
        if (router) {
          router.push('/settlement/import')
        }
      } catch (error) {
        console.error('导航到导入页面失败:', error)
        ElMessage.error('页面跳转失败，请刷新页面重试')
      }
    }

    // 查看结算单 - 添加空值检查
    const handleView = (row) => {
      if (!row) {
        ElMessage.warning('请选择要查看的结算单')
        return
      }
      
      dialogTitle.value = '查看结算单'
      Object.assign(form, row)
      isReadOnly.value = true // 设置为只读模式
      dialogVisible.value = true
    }

    // 编辑结算单 - 添加空值检查和错误处理
    const handleEdit = (row) => {
      if (!row) {
        ElMessage.warning('请选择要编辑的结算单')
        return
      }
      
      try {
        dialogTitle.value = '编辑结算单'
        Object.assign(form, {
          id: row.id,
          settlementNo: row.settlementNo,
          companyId: row.companyId,
          taskId: row.taskId || '',
          settlementType: row.settlementType.toString(),
          totalAmount: row.totalAmount,
          totalTax: row.totalTax,
          actualAmount: row.actualAmount,
          settlementDate: row.settlementDate,
          status: row.status.toString(),
          remark: row.remark || ''
        })
        isReadOnly.value = false // 设置为可编辑模式
        dialogVisible.value = true
      } catch (error) {
        console.error('打开编辑对话框失败:', error)
        ElMessage.error('打开编辑对话框失败')
      }
    }

    // 删除结算单
    const handleDelete = async (row) => {
      if (!row) {
        ElMessage.warning('请选择要删除的结算单')
        return
      }
      
      try {
        await ElMessageBox.confirm('确定要删除该结算单吗？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 模拟删除成功
        ElMessage.success('删除成功')
        getSettlementList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除结算单失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }
    
    // 打开结算审核对话框
    const approveSettlement = (row) => {
      currentAuditSettlement.value = row
      auditVisible.value = true
    }

    // 确认审核
    const confirmAudit = () => {
      // 验证密码格式（6位数字）
      const passwordRegex = /^\d{6}$/
      if (!passwordRegex.test(auditForm.password)) {
        ElMessage.error('请输入6位数字审核密码')
        return
      }
      
      // 模拟密码验证 - 实际项目中应替换为真实的密码验证逻辑
      if (auditForm.password !== '123456') { // 这里使用固定密码作为示例
        ElMessage.error('审核密码错误')
        return
      }
      
      confirming.value = true
      
      // 模拟API请求 - 实际项目中应替换为真实API调用
      setTimeout(() => {
        // 更新本地数据
        const index = settlementList.value.findIndex(item => item.id === currentAuditSettlement.value.id)
        if (index !== -1) {
          settlementList.value[index].status = 4 // 更新为已打款状态
          settlementList.value[index].auditComment = auditForm.comment
          settlementList.value[index].auditTime = new Date().toLocaleString()
        }
        
        // 关闭对话框
      auditVisible.value = false
      auditForm.comment = ''
      auditForm.password = ''
      confirming.value = false
      
      // 刷新列表
      getSettlementList()
        
        ElMessage.success('支付成功')
      }, 500)
    }
    
    // 计算个税 - 添加错误处理
    const handleCalculateTax = async () => {
      try {
        if (router) {
          router.push('/settlement/calculator')
        }
      } catch (error) {
        console.error('导航到测算页面失败:', error)
        ElMessage.error('页面跳转失败，请刷新页面重试')
      }
    }
    
    // 关闭测算弹窗
    const handleCalculatorClose = () => {
      showCalculator.value = false
    }

    // 提交表单 - 添加更健壮的错误处理
    const handleSubmit = async () => {
      if (!formRef.value) {
        ElMessage.warning('表单初始化失败')
        return
      }
      
      try {
        await formRef.value.validate()
        
        // 在批量结算模式下，检查是否上传了文件
        if (form.settlementType === '1' && !currentImportFile) {
          ElMessage.warning('请上传批量结算表格')
          return
        }
        
        // 模拟保存
        if (form.id) {
          ElMessage.success('更新成功')
        } else {
          ElMessage.success('创建成功')
        }
        
        dialogVisible.value = false
        // 重置文件上传状态
        clearFile()
        getSettlementList()
      } catch (error) {
        console.error('提交失败:', error)
        // 如果是验证错误，不显示额外的错误消息
        if (error.name !== 'ValidationError') {
          ElMessage.error('提交失败，请稍后重试')
        }
      }
    }

    // 打开批量导入对话框 - 添加错误处理
    const handleImport = () => {
      try {
        if (router) {
          router.push('/settlement/import')
        }
      } catch (error) {
        console.error('导航到导入页面失败:', error)
        ElMessage.error('页面跳转失败，请刷新页面重试')
      }
    }

    // 下载导入模板 - 添加错误处理
    const handleDownloadTemplate = () => {
      try {
        const a = document.createElement('a')
        // 直接使用本地模板文件路径
        a.href = '/templates/settlement_batch_import_template.xlsx'
        a.download = '结算批量导入模板.xlsx'
        document.body.appendChild(a)
        a.click()
        // 添加延迟移除a标签，确保下载完成
        setTimeout(() => {
          document.body.removeChild(a)
        }, 100)
        ElMessage.success('模板下载成功')
      } catch (error) {
        console.error('下载模板失败:', error)
        ElMessage.error('下载模板失败，请稍后重试')
      }
    }

    // 触发文件上传 - 添加空值检查
    const triggerFileUpload = () => {
      if (fileInputRef.value) {
        fileInputRef.value.click()
      } else {
        console.error('文件上传组件未初始化')
      }
    }

    // 处理文件选择 - 优化文件验证逻辑
    const handleFileSelect = (event) => {
      if (!event || !event.target) return
      
      const file = event.target.files[0]
      if (!file) return

      // 文件校验
      const isExcel = file.type === 'application/vnd.ms-excel' || 
                     file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' || 
                     file.name.endsWith('.xls') || file.name.endsWith('.xlsx')
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isExcel) {
        ElMessage.error('只能上传Excel文件!')
        event.target.value = ''
        return
      }
      if (!isLt2M) {
        ElMessage.error('文件大小不能超过2MB!')
        event.target.value = ''
        return
      }

      currentImportFile = file
      selectedFileName.value = file.name
      // 清空input，以便能重复上传同一个文件
      event.target.value = ''
      
      // 文件选择成功后自动开始导入
      ElMessage.info('正在导入文件，请稍候...')
      handleImportSubmit()
    }

    // 清除选中的文件
    const clearFile = () => {
      selectedFileName.value = ''
      currentImportFile = null
    }

    // 导入提交 - 添加更健壮的错误处理
    const handleImportSubmit = async () => {
      if (!currentImportFile) {
        ElMessage.warning('请先选择文件')
        return
      }

      try {
        const formData = new FormData()
        formData.append('file', currentImportFile)
        
        // 如果有测算方案，添加到formData中
        if (calculatorPlan.value) {
          formData.append('rate', calculatorPlan.value.rate)
          formData.append('companyShare', calculatorPlan.value.companyShare)
          formData.append('taxCalculationMethod', calculatorPlan.value.taxCalculationMethod)
        }

        // 模拟导入延迟
        await new Promise(resolve => setTimeout(resolve, 1000))
        
        // 显示导入信息
        let importMessage = '导入成功'
        if (calculatorPlan.value) {
          importMessage += `（已应用测算方案：费率 ${calculatorPlan.value.rate}%，企业承担服务费比例 ${calculatorPlan.value.companyShare}%）`
        }
        
        ElMessage.success(importMessage)
        importDialogVisible.value = false
        getSettlementList()
        
        // 清除测算方案
        calculatorPlan.value = null
      } catch (error) {
        console.error('导入失败:', error)
        ElMessage.error('导入失败: ' + (error.message || '未知错误'))
      }
    }

    // 应用测算方案 - 优化逻辑并添加错误处理
    const applyCalculatorPlan = async () => {
      try {
        // 检查localStorage中是否有保存的测算方案
        const savedPlan = localStorage.getItem('calculatorPlan')
        if (savedPlan) {
          calculatorPlan.value = JSON.parse(savedPlan)
          
          try {
            // 提示用户是否应用该测算方案
            await ElMessageBox.confirm(
              `检测到测算方案：费率 ${calculatorPlan.value.rate}%，企业承担服务费比例 ${calculatorPlan.value.companyShare}%，是否应用此方案进行导入？`,
              '测算方案',
              {
                confirmButtonText: '应用并导入',
                cancelButtonText: '暂不应用',
                type: 'warning'
              }
            )
            
            // 用户确认应用方案，自动导航到导入页面
            handleImport()
            
            // 导入完成后清除保存的方案
            localStorage.removeItem('calculatorPlan')
          } catch (error) {
            // 用户取消应用方案，清除保存的方案
            localStorage.removeItem('calculatorPlan')
          }
        }
      } catch (error) {
        console.error('应用测算方案失败:', error)
        // 出错时清除localStorage中的方案，避免下次加载时再次出错
        localStorage.removeItem('calculatorPlan')
      }
    }
    
    // 优化组件挂载逻辑
    onMounted(() => {
      console.log('结算管理页面已加载')
      // 先设置初始数据，确保页面立即渲染
      settlementList.value = mockSettlementList
      pagination.total = mockSettlementList.length
      
      // 然后异步加载数据，更新界面
      getSettlementList()
      
      // 检查是否有测算方案（谨慎处理，避免自动导航）
      // setTimeout(() => {
      //   applyCalculatorPlan()
      // }, 1000)
    })
    
    // 组件卸载时清理引用，防止DOM引用错误
    onUnmounted(() => {
      // 清理表单引用
      if (formRef && formRef.value) {
        formRef.value = null
      }
      // 清理对话框状态
      importDialogVisible.value = false
      dialogVisible.value = false
      showCalculator.value = false
      // 清理其他引用
      currentImportFile = null
    })
    

    
    // 导出结算单
    const handleExport = async () => {
      try {
        // 导出时显示加载状态
        ElMessage.info('正在导出数据，请稍候...')
        
        // 实际项目中调用导出API
        // const response = await axios.post('/settlement/export', searchForm, {
        //   responseType: 'blob'
        // })
        
        // 模拟导出成功
        setTimeout(() => {
          ElMessage.success('导出成功')
        }, 1000)
        
        // 实际项目中的文件下载处理
        // const blob = new Blob([response.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
        // const url = window.URL.createObjectURL(blob)
        // const a = document.createElement('a')
        // a.href = url
        // a.download = '结算单列表_' + formatCurrentDate() + '.xlsx'
        // document.body.appendChild(a)
        // a.click()
        // document.body.removeChild(a)
        // window.URL.revokeObjectURL(url)
      } catch (error) {
        console.error('导出失败:', error)
        ElMessage.error('导出失败')
      }
    }
    
    // 提交提现申请
    async function submitWithdraw() {
      try {
        await withdrawFormRef.value.validate()
        withdrawLoading.value = true
        
        // 这里应该调用后端API提交提现申请
        console.log('提交提现申请:', withdrawForm)
        
        // 模拟API调用成功
        await new Promise(resolve => setTimeout(resolve, 1000))
        
        ElMessage.success('提现申请已提交，请等待审核')
        showWithdrawDialog.value = false
        resetWithdrawForm()
        
        // 刷新资金流水记录
        searchFlowRecords()
        
      } catch (error) {
        if (error !== false) { // 如果不是表单验证失败
          console.error('提现申请失败:', error)
          ElMessage.error('操作失败，请稍后重试')
        }
      } finally {
        withdrawLoading.value = false
      }
    }
    
    // 重置提现表单
    function resetWithdrawForm() {
      withdrawForm.amount = null
      withdrawForm.accountName = ''
      withdrawForm.bankName = ''
      withdrawForm.bankAccount = ''
      withdrawForm.remark = ''
      if (withdrawFormRef.value) {
        withdrawFormRef.value.resetFields()
      }
    }
    
    // 处理回执上传
    function handleReceiptUpload(file, fileList) {
      depositForm.receiptFileList = fileList.slice(-1) // 只保留最后一个文件
      depositForm.receipt = file
    }
    
    // 上传前验证
    function beforeReceiptUpload(file) {
      const isJPG = /\.(jpg|jpeg|png)$/i.test(file.name)
      const isPDF = /\.pdf$/i.test(file.name)
      const isLt10M = file.size / 1024 / 1024 < 10

      if (!isJPG && !isPDF) {
        ElMessage.error('上传文件只能是JPG、PNG或PDF格式!')
      }
      if (!isLt10M) {
        ElMessage.error('上传文件大小不能超过10MB!')
      }
      return (isJPG || isPDF) && isLt10M
    }
    
    // 提交充值申请
    async function submitDeposit() {
      try {
        await depositFormRef.value.validate()
        depositLoading.value = true
        
        // 这里应该调用后端API提交充值申请
        console.log('提交充值申请:', depositForm)
        
        // 模拟API调用成功
        await new Promise(resolve => setTimeout(resolve, 1000))
        
        ElMessage.success('充值申请已提交，请等待审核')
        showDepositDialog.value = false
        resetDepositForm()
        
        // 刷新资金流水记录
        searchFlowRecords()
        
      } catch (error) {
        if (error !== false) { // 如果不是表单验证失败
          console.error('充值申请失败:', error)
          ElMessage.error('操作失败，请稍后重试')
        }
      } finally {
        depositLoading.value = false
      }
    }
    
    // 重置充值表单
    function resetDepositForm() {
      depositForm.amount = null
      depositForm.receipt = null
      depositForm.receiptFileList = []
      depositForm.remark = ''
      if (depositFormRef.value) {
        depositFormRef.value.resetFields()
      }
    }
    
    // 获取流水交易类型名称
    function getFlowTypeName(type) {
      const typeMap = {
        'withdraw': '提现',
        'deposit': '充值',
        'settlement': '结算'
      }
      return typeMap[type] || type
    }
    
    // 获取流水交易类型颜色
    function getFlowTypeColor(type) {
      const colorMap = {
        'withdraw': 'danger',
        'deposit': 'success',
        'settlement': 'primary'
      }
      return colorMap[type] || 'info'
    }
    
    // 获取流水交易状态名称
    function getFlowStatusName(status) {
      const statusMap = {
        'pending': '待审核',
        'approved': '已通过',
        'rejected': '已拒绝',
        'completed': '已完成'
      }
      return statusMap[status] || status
    }
    
    // 获取流水交易状态颜色
    function getFlowStatusColor(status) {
      const colorMap = {
        'pending': 'warning',
        'approved': 'primary',
        'rejected': 'danger',
        'completed': 'success'
      }
      return colorMap[status] || 'info'
    }
    
    // 查询资金流水记录
    async function searchFlowRecords() {
      try {
        // 这里应该调用后端API获取资金流水记录
        console.log('查询资金流水记录:', flowSearchForm)
        
        // 模拟API数据
        flowRecordsList.value = [
          {
            id: 'FLOW202311250001',
            transactionTime: '2023-11-25 10:30:00',
            type: 'withdraw',
            amount: 10000.00,
            status: 'completed',
            remark: '日常运营资金'
          },
          {
            id: 'FLOW202311200002',
            transactionTime: '2023-11-20 15:45:00',
            type: 'deposit',
            amount: 50000.00,
            status: 'completed',
            remark: '账户充值'
          },
          {
            id: 'FLOW202311150003',
            transactionTime: '2023-11-15 09:20:00',
            type: 'settlement',
            amount: 25000.50,
            status: 'completed',
            remark: '11月第一期结算'
          },
          {
            id: 'FLOW202311100004',
            transactionTime: '2023-11-10 14:10:00',
            type: 'withdraw',
            amount: 15000.00,
            status: 'pending',
            remark: '备用金提取'
          }
        ]
        
        flowPagination.total = flowRecordsList.value.length
        
      } catch (error) {
        console.error('查询资金流水失败:', error)
        ElMessage.error('查询失败，请稍后重试')
      }
    }
    
    // 重置流水查询表单
    function resetFlowSearch() {
      flowSearchForm.type = ''
      flowSearchForm.status = ''
      flowSearchForm.dateRange = []
      flowPagination.currentPage = 1
      searchFlowRecords()
    }
    
    // 处理流水记录分页大小变化
    function handleFlowSizeChange(val) {
      flowPagination.pageSize = val
      searchFlowRecords()
    }
    
    // 处理流水记录当前页码变化
    function handleFlowCurrentChange(val) {
      flowPagination.currentPage = val
      searchFlowRecords()
    }

    return {
      searchForm,
      settlementList,
      selectedSettlements,
      pagination,
      loading,
      dialogVisible,
      importDialogVisible,
      dialogTitle,
      formRef,
      form,
      rules,
      companyOptions,
      settlementDetails,
      selectedFileName,
      fileInputRef,
      accountInfo,
      showCalculator,
      calculatorRef,
      getStatusName,
      getStatusColor,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      handleAdd,
      handleView,
      handleEdit,
      handleDelete,
      handleCalculateTax,
      handleCalculatorClose,
      handleSubmit,
      handleImport,
      handleDownloadTemplate,
      triggerFileUpload,
      handleFileSelect,
      clearFile,
      handleImportSubmit,
      handleExport,
      calculatorPlan,
      approveSettlement,
      confirmAudit,
      auditVisible,
      confirming,
      auditForm,
      isReadOnly,
      // 提现和充值相关
      showWithdrawDialog,
      showDepositDialog,
      withdrawLoading,
      depositLoading,
      withdrawFormRef,
      depositFormRef,
      withdrawForm,
      depositForm,
      withdrawRules,
      depositRules,
      // 资金流水相关
      flowSearchForm,
      flowRecordsList,
      flowPagination,
      // 新增方法
      submitWithdraw,
      handleReceiptUpload,
      beforeReceiptUpload,
      submitDeposit,
      getFlowTypeName,
      getFlowTypeColor,
      getFlowStatusName,
      getFlowStatusColor,
      searchFlowRecords,
      resetFlowSearch,
      handleFlowSizeChange,
      handleFlowCurrentChange
    }
  }
}
</script>

<style scoped>
.settlement {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: 100vh;
}

/* 板块通用样式 */
.section-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s ease;
}

.section-card:hover {
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

.section-title::before {
  content: '';
  width: 4px;
  height: 20px;
  background-color: #409eff;
  border-radius: 2px;
  margin-right: 8px;
}

.search-filter {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.filter-buttons {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding-top: 12px;
}

/* 优化查询表单布局 */
.query-form {
  padding: 20px;
}

/* 优化搜索容器样式 */
.search-container {
  margin-bottom: 20px;
}

/* 优化搜索表单的列间距 */
.el-row {
  margin-bottom: 15px;
}

.el-row:last-child {
  margin-bottom: 0;
}

/* 查询卡片样式 */
.query-card {
  margin-bottom: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.06);
}

/* 优化表格样式 */
.el-table .el-table__header th {
  background-color: #f5f7fa;
  font-weight: 600;
}

.el-table .el-table__row:hover {
  background-color: #fafafa;
}

/* 金额显示样式优化 */
.amount-cell {
  font-weight: 500;
  color: #303133;
}

/* 状态标签样式优化 */
.status-tag {
  padding: 0 10px;
  border-radius: 12px;
  font-size: 12px;
}

.table-container {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
}

.detail-card {
  margin-top: 20px;
}

  /* 批量导入对话框样式 */
  .process-indicator {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin: 30px 0;
    position: relative;
  }

  .process-step {
    display: flex;
    flex-direction: column;
    align-items: center;
    flex: 1;
    position: relative;
  }

  .step-number {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background-color: #dcdfe6;
    color: #606266;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: bold;
    margin-bottom: 8px;
    transition: all 0.3s ease;
  }

  .step-label {
    font-size: 14px;
    color: #606266;
  }

  .process-step.active .step-number {
    background-color: #409eff;
    color: white;
  }

  .process-step.active .step-label {
    color: #409eff;
    font-weight: 500;
  }

  .process-line {
    position: absolute;
    top: 16px;
    left: 50%;
    width: 50%;
    height: 2px;
    background-color: #dcdfe6;
    z-index: -1;
  }

  .process-step.active ~ .process-line {
    background-color: #409eff;
  }

  .tips-section {
    background-color: #ecf5ff;
    border: 1px solid #d9ecff;
    border-radius: 4px;
    padding: 16px;
    margin: 20px 0;
  }

  .operation-buttons {
    display: flex;
    justify-content: center;
    gap: 20px;
    margin: 30px 0;
  }

  .file-info {
    display: flex;
    align-items: center;
    background-color: #f5f7fa;
    padding: 12px;
    border-radius: 4px;
    border: 1px solid #ebeef5;
    margin-top: 20px;
  }

  .file-info span {
    flex: 1;
    margin: 0 10px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  /* 去除最后一个流程线 */
  .process-indicator .process-step:last-child ~ .process-line {
    display: none;
  }
    
    .account-card {
      margin-bottom: 20px;
    }
    
    .account-info {
      padding: 10px 0;
    }
    
    .account-item {
      margin-bottom: 15px;
    }
    
    .account-label {
      display: block;
      font-size: 14px;
      color: #606266;
      margin-bottom: 8px;
    }
    
    .account-value {
      font-size: 16px;
      color: #303133;
      font-weight: 500;
    }
    
    .balance-item {
      background-color: #f0f9eb;
      padding: 15px;
      border-radius: 6px;
      border: 1px solid #e1f3d8;
    }
    
    .balance-value {
       font-size: 24px;
       color: #67c23a;
       font-weight: bold;
     }
     
     /* 提现充值按钮样式 */
     .account-actions {
       display: flex;
       gap: 12px;
       margin-top: 20px;
     }
     
     /* 提现表单提示样式 */
     .balance-hint {
       color: #606266;
       font-size: 12px;
       margin-top: 6px;
     }
     
     /* 金额进出样式 */
     .amount-out {
       color: #f56c6c;
       font-weight: 500;
     }
     
     .amount-in {
       color: #67c23a;
       font-weight: 500;
     }
     
     /* 结算注意事项样式 */
     .notice-card {
       margin-bottom: 20px;
     }
     
     .notice-content {
       padding: 10px 0;
     }
     
     .policy-notice {
       background-color: #fdf6ec;
       border: 1px solid #faecd8;
       padding: 12px 16px;
       border-radius: 4px;
       margin-bottom: 20px;
       color: #e6a23c;
       font-size: 14px;
       line-height: 1.6;
     }
     
     .policy-link {
       color: #e6a23c;
       text-decoration: underline;
       cursor: pointer;
     }
     
     .notice-list {
       padding-left: 0;
       list-style: none;
     }
     
     .notice-item {
       margin-bottom: 15px;
       display: flex;
       align-items: flex-start;
       padding-left: 20px;
     }
     
     .notice-number {
       font-weight: bold;
       color: #303133;
       margin-right: 8px;
     }
     
     .notice-text {
       color: #606266;
       font-size: 14px;
       line-height: 1.6;
     }
     
     .sub-notice-list {
       padding-left: 20px;
       list-style: none;
       margin-top: 8px;
     }
     
     .sub-notice-list li {
        color: #606266;
        font-size: 14px;
        line-height: 1.6;
        margin-bottom: 6px;
      }
      
      /* 结算操作板块样式 */
      .operation-card {
        margin-bottom: 20px;
      }
      
      .operation-content {
        padding: 20px 0;
      }
      
      .operation-btn {
        margin-right: 20px;
        margin-bottom: 20px;
      }
      
      .operation-desc {
        margin-top: 20px;
        padding: 15px;
        background-color: #f5f7fa;
        border-radius: 4px;
      }
      
      .desc-item {
        display: flex;
        align-items: center;
        margin-bottom: 10px;
        color: #606266;
        font-size: 14px;
      }
      
      .desc-item:last-child {
        margin-bottom: 0;
      }
      
      .desc-item i {
        margin-right: 8px;
        color: #909399;
      }
    </style>

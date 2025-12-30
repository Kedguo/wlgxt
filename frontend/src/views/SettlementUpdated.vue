<template>
  <div class="settlement-page">
    <!-- 这里是Settlement.vue的模板内容，保持不变 -->
    <!-- 结算打款账户信息 -->
    <!-- 结算通知 -->
    <!-- 结算操作 -->
    <!-- 结算记录查询 -->
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Document, Plus, RefreshRight, View, Edit, Delete, Upload, UploadFilled, Check } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import TaxCalculator from '../components/TaxCalculator.vue'
import axios from '../utils/axios'
import { useSettlementList } from './components/SettlementList'
import { getFundFlowList, getAccountInfo, applyWithdraw, applyDeposit, getCompanyList, getTaskList, deleteSettlement, auditSettlement } from '../api/settlement'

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
    
    // 使用结算列表逻辑
    const {
      settlementList,
      loading,
      pagination,
      searchForm,
      selectedSettlements,
      getSettlementList,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      getStatusName,
      getStatusColor
    } = useSettlementList()
    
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
      ]
    }
    
    // 其他现有的方法和状态保持不变...
    
    // 格式化当前日期为 YYYY-MM-DD 格式
    const formatCurrentDate = () => {
      const now = new Date()
      const year = now.getFullYear()
      const month = String(now.getMonth() + 1).padStart(2, '0')
      const day = String(now.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }
    
    // 获取资金流水记录
    const getFlowList = async () => {
      // 实现资金流水记录获取逻辑
      // 使用getFundFlowList API
    }
    
    // 生命周期钩子
    onMounted(() => {
      getSettlementList()
      // 获取账户信息
      getAccountInfo().then(res => {
        if (res.code === 200 && res.data) {
          Object.assign(accountInfo, res.data)
        }
      })
    })
    
    // 返回需要在模板中使用的状态和方法
    return {
      // 结算列表相关
      settlementList,
      loading,
      pagination,
      searchForm,
      selectedSettlements,
      getSettlementList,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      getStatusName,
      getStatusColor,
      
      // 账户信息相关
      accountInfo,
      
      // 提现充值相关
      showWithdrawDialog,
      showDepositDialog,
      withdrawLoading,
      depositLoading,
      withdrawFormRef,
      depositFormRef,
      withdrawForm,
      depositForm,
      withdrawRules,
      
      // 其他方法
      formatCurrentDate
    }
  }
}
</script>

<style scoped>
/* 保持原有的样式 */
</style>
<template>
  <div class="dashboard" :class="{ 'dark-theme': isDarkTheme }">
    <div class="dashboard-header">
      <h1>结算系统看板</h1>
      <div class="header-controls">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
          value-format="YYYY-MM-DD"
        />
        <el-button type="primary" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-switch
          v-model="isDarkTheme"
          inline-prompt
          active-text="暗色"
          inactive-text="亮色"
          @change="handleThemeChange"
        />
      </div>
    </div>

    <!-- 发票统计卡片 -->
    <div class="invoice-stats">
      <div class="stat-item">
        <h3>总发票数</h3>
        <div class="stat-value">{{ totalStats.totalCount }}</div>
        <div class="stat-comparison" :class="totalStats.countChange >= 0 ? 'positive' : 'negative'">
          {{ totalStats.countChange >= 0 ? '+' : '' }}{{ totalStats.countChange }}%
        </div>
      </div>
      <div class="stat-item">
        <h3>总金额</h3>
        <div class="stat-value">{{ formatCurrency(totalStats.totalAmount) }}</div>
        <div class="stat-comparison" :class="totalStats.amountChange >= 0 ? 'positive' : 'negative'">
          {{ totalStats.amountChange >= 0 ? '+' : '' }}{{ totalStats.amountChange }}%
        </div>
      </div>
      <div class="stat-item">
        <h3>专票数量</h3>
        <div class="stat-value">{{ totalStats.specialCount }}</div>
        <div class="stat-comparison" :class="totalStats.specialChange >= 0 ? 'positive' : 'negative'">
          {{ totalStats.specialChange >= 0 ? '+' : '' }}{{ totalStats.specialChange }}%
        </div>
      </div>
      <div class="stat-item">
        <h3>普票数量</h3>
        <div class="stat-value">{{ totalStats.normalCount }}</div>
        <div class="stat-comparison" :class="totalStats.normalChange >= 0 ? 'positive' : 'negative'">
          {{ totalStats.normalChange >= 0 ? '+' : '' }}{{ totalStats.normalChange }}%
        </div>
      </div>
    </div>

    <!-- 当月数据概览 -->
    <div class="month-summary">
      <div class="summary-item">
        <h3>本月发票数</h3>
        <div class="stat-value">{{ monthData.totalCount }}</div>
        <div class="stat-comparison" :class="monthData.countChange >= 0 ? 'positive' : 'negative'">
          {{ monthData.countChange >= 0 ? '+' : '' }}{{ monthData.countChange }}%
        </div>
      </div>
      <div class="summary-item">
        <h3>本月总金额</h3>
        <div class="stat-value">{{ formatCurrency(monthData.totalAmount) }}</div>
        <div class="stat-comparison" :class="monthData.amountChange >= 0 ? 'positive' : 'negative'">
          {{ monthData.amountChange >= 0 ? '+' : '' }}{{ monthData.amountChange }}%
        </div>
      </div>
    </div>

    <!-- 当月发放数据统计图表 -->
    <div class="chart-section">
      <div class="section-header">
        <h3>当月发放数据统计</h3>
        <div class="section-controls">
          <el-radio-group v-model="currentMonthFilter" size="small">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="special">专票</el-radio-button>
            <el-radio-button label="normal">普票</el-radio-button>
          </el-radio-group>
        </div>
      </div>
      <div class="chart-container">
        <div id="monthChart" ref="monthChart" class="chart"></div>
      </div>
    </div>

    <!-- 同比分析图表 -->
    <div class="chart-section">
      <div class="section-header">
        <h3>同比分析</h3>
        <div class="section-controls">
          <el-select v-model="currentComparisonFilter" size="small" @change="handleComparisonFilterChange">
            <el-option label="按金额同比" value="amount"></el-option>
            <el-option label="按数量同比" value="count"></el-option>
          </el-select>
        </div>
      </div>
      <div class="chart-container">
        <div id="comparisonChart" ref="comparisonChart" class="chart"></div>
      </div>
    </div>

    <!-- 全年数据趋势图表 -->
    <div class="chart-section">
      <div class="section-header">
        <h3>全年数据趋势</h3>
        <div class="section-controls">
          <el-select v-model="yearlyFilter" size="small" @change="handleYearlyFilterChange">
            <el-option label="按月份查看" value="monthly"></el-option>
            <el-option label="按季度查看" value="quarterly"></el-option>
          </el-select>
          <el-select v-model="yearlyDataType" size="small" @change="handleYearlyFilterChange">
            <el-option label="金额趋势" value="amount"></el-option>
            <el-option label="数量趋势" value="count"></el-option>
          </el-select>
        </div>
      </div>
      <div class="chart-container">
        <div id="yearlyChart" ref="yearlyChart" class="chart"></div>
      </div>
    </div>

    <!-- 客户排名 -->
    <div class="customer-ranking">
      <div class="ranking-section">
        <h4>开票金额排名</h4>
        <el-table :data="customerRankings.amount" style="width: 100%">
          <el-table-column prop="rank" label="排名" width="80"></el-table-column>
          <el-table-column prop="name" label="客户名称"></el-table-column>
          <el-table-column prop="amount" label="开票金额" formatter="formatCurrency"></el-table-column>
          <el-table-column prop="percentage" label="占比"></el-table-column>
        </el-table>
      </div>
      
      <div class="ranking-section">
        <h4>开票数量排名</h4>
        <el-table :data="customerRankings.count" style="width: 100%">
          <el-table-column prop="rank" label="排名" width="80"></el-table-column>
          <el-table-column prop="name" label="客户名称"></el-table-column>
          <el-table-column prop="count" label="开票数量"></el-table-column>
          <el-table-column prop="percentage" label="占比"></el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 无发票客户提醒 -->
    <div v-if="noInvoiceCustomers.length > 0" class="no-invoice-customers">
      <p>⚠️ 以下客户本月尚未开票</p>
      <div class="customer-list">
        <el-tag v-for="customer in noInvoiceCustomers" :key="customer" type="danger" class="customer-tag">
          {{ customer }}
        </el-tag>
      </div>
    </div>

    <!-- 渠道结算数据 -->
    <div class="channel-data">
      <h3>渠道结算数据</h3>
      <div class="channel-filters">
        <el-date-picker
          v-model="channelDateRange"
          type="monthrange"
          range-separator="至"
          start-placeholder="开始月份"
          end-placeholder="结束月份"
          @change="handleChannelDateChange"
          value-format="YYYY-MM"
        />
        <el-select v-model="selectedChannel" placeholder="选择渠道" @change="handleChannelChange">
          <el-option label="全部渠道" value="all"></el-option>
          <el-option v-for="channel in channels" :key="channel" :label="channel" :value="channel"></el-option>
        </el-select>
      </div>
      <!-- 新增渠道图表容器 -->
      <div class="chart-section">
        <div class="section-header">
          <h3>渠道数据统计</h3>
        </div>
        <div class="chart-container">
          <div id="channelChart" ref="channelChart" class="chart"></div>
        </div>
      </div>
      <div class="channel-details">
        <el-table :data="channelSettlementData" style="width: 100%">
          <el-table-column prop="channel" label="渠道名称"></el-table-column>
          <el-table-column prop="period" label="结算周期"></el-table-column>
          <el-table-column prop="totalAmount" label="总金额" formatter="formatCurrency"></el-table-column>
          <el-table-column prop="settlementAmount" label="已结算金额" formatter="formatCurrency"></el-table-column>
          <el-table-column prop="pendingAmount" label="待结算金额" formatter="formatCurrency"></el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <el-tag :type="getStatusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 主题设置
const isDarkTheme = ref(false)

// 日期范围
const dateRange = ref([])
const channelDateRange = ref([])

// 筛选条件
const currentMonthFilter = ref('all')
const currentComparisonFilter = ref('amount')
const yearlyFilter = ref('monthly')
const yearlyDataType = ref('amount')
const selectedChannel = ref('all')

// 图表实例
let dailyChart = null
let monthChart = null
let comparisonChart = null
let yearlyChart = null
let channelChart = null

// 模拟数据
const totalStats = ref({
  totalCount: 1256,
  totalAmount: 15628000,
  specialCount: 456,
  normalCount: 800,
  countChange: 12.5,
  amountChange: 8.3,
  specialChange: 15.2,
  normalChange: 10.8
})

const monthData = ref({
  totalCount: 128,
  totalAmount: 1856000,
  specialInvoice: {
    count: 45,
    totalAmount: 1250000
  },
  normalInvoice: {
    count: 83,
    totalAmount: 606000
  },
  countChange: 15.3,
  amountChange: 10.2
})

const customerRankings = ref({
  amount: [
    { rank: 1, name: '客户A', amount: 3500000, percentage: '22.4%' },
    { rank: 2, name: '客户B', amount: 2800000, percentage: '17.9%' },
    { rank: 3, name: '客户C', amount: 2100000, percentage: '13.4%' },
    { rank: 4, name: '客户D', amount: 1800000, percentage: '11.5%' },
    { rank: 5, name: '客户E', amount: 1500000, percentage: '9.6%' }
  ],
  count: [
    { rank: 1, name: '客户C', count: 256, percentage: '20.4%' },
    { rank: 2, name: '客户A', count: 234, percentage: '18.6%' },
    { rank: 3, name: '客户B', count: 198, percentage: '15.8%' },
    { rank: 4, name: '客户D', count: 176, percentage: '14.0%' },
    { rank: 5, name: '客户E', count: 145, percentage: '11.5%' }
  ]
})

const noInvoiceCustomers = ref(['客户F', '客户G', '客户H'])

const channels = ref(['渠道A', '渠道B', '渠道C', '渠道D', '渠道E'])

const channelSettlementData = ref([
  { channel: '渠道A', period: '2023-01', totalAmount: 500000, settlementAmount: 500000, pendingAmount: 0, status: '已结算' },
  { channel: '渠道B', period: '2023-01', totalAmount: 350000, settlementAmount: 350000, pendingAmount: 0, status: '已结算' },
  { channel: '渠道C', period: '2023-01', totalAmount: 280000, settlementAmount: 140000, pendingAmount: 140000, status: '部分结算' },
  { channel: '渠道A', period: '2023-02', totalAmount: 480000, settlementAmount: 0, pendingAmount: 480000, status: '未结算' },
  { channel: '渠道B', period: '2023-02', totalAmount: 320000, settlementAmount: 0, pendingAmount: 320000, status: '未结算' }
])

// 模拟同比数据
const comparisonData = ref({
  months: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
  currentYear: [120, 140, 160, 130, 150, 170, 180, 160, 175, 190, 200, 210],
  lastYear: [100, 120, 140, 110, 130, 150, 160, 140, 155, 170, 180, 190]
})

// 模拟全年数据趋势数据
const yearlyData = ref({
  monthly: {
    labels: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
    amount: [150, 170, 190, 160, 180, 200, 220, 200, 210, 230, 250, 270],
    count: [120, 140, 160, 130, 150, 170, 190, 170, 180, 200, 220, 240]
  },
  quarterly: {
    labels: ['Q1', 'Q2', 'Q3', 'Q4'],
    amount: [510, 540, 630, 750],
    count: [420, 450, 540, 660]
  }
})

// 格式化货币
const formatCurrency = (value) => {
  if (!value) return '¥0.00'
  return `¥${(value / 10000).toFixed(2)}万`
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case '已结算':
      return 'success'
    case '部分结算':
      return 'warning'
    case '未结算':
      return 'danger'
    default:
      return 'info'
  }
}

// 处理日期变化
const handleDateChange = () => {
  // 这里应该调用API获取数据
  console.log('日期范围变化:', dateRange.value)
  handleRefresh()
}

// 处理渠道日期变化
const handleChannelDateChange = () => {
  // 这里应该调用API获取数据
  console.log('渠道日期范围变化:', channelDateRange.value)
}

// 处理渠道选择
const handleChannelChange = () => {
  // 这里应该调用API获取数据
  console.log('渠道选择变化:', selectedChannel.value)
}

// 处理筛选条件变更
const handleComparisonFilterChange = () => {
  updateComparisonChart()
}

// 处理全年数据筛选条件变更
const handleYearlyFilterChange = () => {
  updateYearlyChart()
}

// 刷新数据
const handleRefresh = () => {
  // 这里应该调用API获取数据
  // 模拟数据更新
  setTimeout(() => {
    updateMonthChart()
    updateComparisonChart()
    updateYearlyChart()
    updateChannelChart()
    ElMessage.success('数据已刷新')
  }, 500)
}

// 处理主题变更
const handleThemeChange = () => {
  // 更新图表主题
  updateMonthChart()
  updateComparisonChart()
  updateYearlyChart()
  updateChannelChart()
}

// 更新月度图表
const updateMonthChart = () => {
  if (!monthChart) return
  
  let series = []
  if (currentMonthFilter.value === 'all' || currentMonthFilter.value === 'special') {
    series.push({
      name: '专票',
      type: 'bar',
      stack: 'total',
      data: [monthData.value.specialInvoice.count, (monthData.value.specialInvoice.totalAmount / 10000).toFixed(1)],
      itemStyle: { color: '#5470c6' }
    })
  }
  
  if (currentMonthFilter.value === 'all' || currentMonthFilter.value === 'normal') {
    series.push({
      name: '普票',
      type: 'bar',
      stack: 'total',
      data: [monthData.value.normalInvoice.count, (monthData.value.normalInvoice.totalAmount / 10000).toFixed(1)],
      itemStyle: { color: '#91cc75' }
    })
  }
  
  const option = {
    title: { text: '当月发放数据统计', left: 'center' },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: currentMonthFilter.value === 'all' ? ['专票', '普票'] : [currentMonthFilter.value === 'special' ? '专票' : '普票'], top: 30 },
    xAxis: { type: 'category', data: ['数量', '金额(万元)'] },
    yAxis: { type: 'value' },
    series: series
  }
  
  monthChart.setOption(option)
}

// 更新同比分析图表
const updateComparisonChart = () => {
  if (!comparisonChart) return
  
  const option = {
    title: { text: '同比分析', left: 'center' },
    tooltip: { trigger: 'axis' },
    legend: { data: ['今年', '去年'], top: 30 },
    xAxis: { type: 'category', data: comparisonData.value.months },
    yAxis: { type: 'value' },
    series: [
      {
        name: '今年',
        type: 'line',
        data: comparisonData.value.currentYear,
        itemStyle: { color: '#5470c6' },
        lineStyle: { width: 2 },
        smooth: true
      },
      {
        name: '去年',
        type: 'line',
        data: comparisonData.value.lastYear,
        itemStyle: { color: '#91cc75' },
        lineStyle: { width: 2 },
        smooth: true
      }
    ]
  }
  
  comparisonChart.setOption(option)
}

// 更新全年数据趋势图表
const updateYearlyChart = () => {
  if (!yearlyChart) return
  
  const dataType = yearlyFilter.value
  const data = yearlyData.value[dataType]
  const showData = yearlyDataType.value === 'amount' ? data.amount : data.count
  
  const option = {
    title: { text: `全年${yearlyDataType.value === 'amount' ? '金额' : '数量'}趋势`, left: 'center' },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.labels },
    yAxis: { type: 'value' },
    series: [{
      name: yearlyDataType.value === 'amount' ? '金额' : '数量',
      type: 'line',
      data: showData,
      itemStyle: { color: '#5470c6' },
      areaStyle: { opacity: 0.3 },
      smooth: true
    }]
  }
  
  yearlyChart.setOption(option)
}

// 更新渠道图表
const updateChannelChart = () => {
  if (!channelChart) return
  
  // 这里可以根据实际数据进行处理
  const option = {
    title: { text: '渠道数据统计', left: 'center' },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['总金额', '已结算', '待结算'], top: 30 },
    xAxis: { type: 'category', data: channels.value },
    yAxis: { type: 'value' },
    series: [
      {
        name: '总金额',
        type: 'bar',
        data: [500000, 350000, 280000, 220000, 180000],
        itemStyle: { color: '#5470c6' }
      },
      {
        name: '已结算',
        type: 'bar',
        data: [500000, 350000, 140000, 110000, 90000],
        itemStyle: { color: '#91cc75' }
      },
      {
        name: '待结算',
        type: 'bar',
        data: [0, 0, 140000, 110000, 90000],
        itemStyle: { color: '#fac858' }
      }
    ]
  }
  
  channelChart.setOption(option)
}

// 处理窗口大小变化
const handleResize = () => {
  if (monthChart) monthChart.resize()
  if (comparisonChart) comparisonChart.resize()
  if (yearlyChart) yearlyChart.resize()
  if (channelChart) channelChart.resize()
}

// 初始化图表
const initCharts = () => {
  // 初始化月度图表
  monthChart = echarts.init(document.getElementById('monthChart'))
  updateMonthChart()
  
  // 初始化同比分析图表
  comparisonChart = echarts.init(document.getElementById('comparisonChart'))
  updateComparisonChart()
  
  // 初始化全年数据趋势图表
  yearlyChart = echarts.init(document.getElementById('yearlyChart'))
  updateYearlyChart()
  
  // 初始化渠道图表
  channelChart = echarts.init(document.getElementById('channelChart'))
  updateChannelChart()
}

// 生命周期钩子
onMounted(() => {
  // 初始化日期范围为当月
  const now = new Date()
  const startOfMonth = new Date(now.getFullYear(), now.getMonth(), 1)
  const endOfMonth = new Date(now.getFullYear(), now.getMonth() + 1, 0)
  dateRange.value = [startOfMonth, endOfMonth]
  
  // 初始化渠道日期范围为近3个月
  const threeMonthsAgo = new Date(now.getFullYear(), now.getMonth() - 2, 1)
  channelDateRange.value = [threeMonthsAgo, endOfMonth]
  
  // 初始化图表
  setTimeout(() => {
    initCharts()
  }, 100)
  
  // 添加窗口大小变化监听器
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  // 销毁图表实例
  if (monthChart) monthChart.dispose()
  if (comparisonChart) comparisonChart.dispose()
  if (yearlyChart) yearlyChart.dispose()
  if (channelChart) channelChart.dispose()
  
  // 移除窗口大小变化监听器
  window.removeEventListener('resize', handleResize)
})

// 监听筛选条件变化
watch([currentMonthFilter], () => {
  updateMonthChart()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

:deep(.dark-theme) .dashboard {
  background-color: #141414;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.dashboard-header h1 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

:deep(.dark-theme) .dashboard-header h1 {
  color: #ffffff;
}

.header-controls {
  display: flex;
  gap: 10px;
  align-items: center;
}

.invoice-stats, .month-summary, .comparison-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.stat-item, .summary-item, .comparison-item {
  flex: 1;
  min-width: 200px;
  background-color: #ffffff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  text-align: center;
}

:deep(.dark-theme) .stat-item, :deep(.dark-theme) .summary-item, :deep(.dark-theme) .comparison-item {
  background-color: #2a2a2a;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
}

.stat-item h3, .summary-item h3, .comparison-item h3 {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #606266;
  font-weight: normal;
}

:deep(.dark-theme) .stat-item h3, :deep(.dark-theme) .summary-item h3, :deep(.dark-theme) .comparison-item h3 {
  color: #909399;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
}

:deep(.dark-theme) .stat-value {
  color: #ffffff;
}

.stat-comparison {
  font-size: 14px;
}

.comparison-value {
  font-size: 18px;
  font-weight: bold;
}

.comparison-value.positive {
  color: #52c41a;
}

.comparison-value.negative {
  color: #ff4d4f;
}

.chart-section {
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin-bottom: 20px;
}

:deep(.dark-theme) .chart-section {
  background-color: #2a2a2a;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

:deep(.dark-theme) .section-header h3 {
  color: #ffffff;
}

.section-controls {
  display: flex;
  gap: 10px;
}

.chart-container {
  position: relative;
  height: 400px;
}

.chart {
  width: 100%;
  height: 100%;
}

.customer-ranking {
  margin-top: 30px;
}

.ranking-section {
  margin-bottom: 30px;
}

.ranking-section h4 {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #303133;
}

:deep(.dark-theme) .ranking-section h4 {
  color: #ffffff;
}

.no-invoice-customers {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fef0f0;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #ffccc7;
}

:deep(.dark-theme) .no-invoice-customers {
  background-color: #3a2a2a;
  border-color: #5a3a3a;
}

.no-invoice-customers p {
  margin: 0;
  font-size: 16px;
  color: #ff4d4f;
  font-weight: bold;
}

.customer-list {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.channel-data {
  padding: 20px 0;
}

.channel-data h3 {
  margin: 0 0 20px 0;
  font-size: 18px;
  color: #303133;
}

:deep(.dark-theme) .channel-data h3 {
  color: #ffffff;
}

.channel-filters {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.channel-details {
  margin-top: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .dashboard {
    padding: 10px;
  }
  
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .header-controls {
    width: 100%;
    flex-wrap: wrap;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .section-controls {
    width: 100%;
    flex-wrap: wrap;
  }
  
  .invoice-stats,
  .month-summary,
  .comparison-stats {
    flex-direction: column;
    gap: 15px;
  }
  
  .stat-item,
  .summary-item,
  .comparison-item {
    text-align: left;
  }
  
  .no-invoice-customers {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .channel-filters {
    flex-direction: column;
  }
  
  .channel-filters .el-select,
  .channel-filters .el-date-editor {
    width: 100%;
  }
}

@media (min-width: 769px) and (max-width: 1200px) {
  .dashboard {
    padding: 15px;
  }
  
  .invoice-stats,
  .month-summary,
  .comparison-stats {
    gap: 20px;
  }
}
</style>
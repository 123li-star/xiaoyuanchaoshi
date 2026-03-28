<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon size="30"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ formatNumber(salesData.totalSales) }}</div>
              <div class="stat-label">总销售额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon size="30"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ salesData.totalOrders }}</div>
              <div class="stat-label">订单总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon size="30"><Goods /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ salesData.productSalesList.length }}</div>
              <div class="stat-label">热销商品数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
              <el-icon size="30"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ todaySales }}</div>
              <div class="stat-label">今日销售额</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>
          <div class="card-header">
            <span>销售趋势</span>
            <el-radio-group v-model="timePeriod" size="small">
              <el-radio-button label="day">日</el-radio-button>
              <el-radio-button label="week">周</el-radio-button>
              <el-radio-button label="month">月</el-radio-button>
            </el-radio-group>
          </div>
          </template>
          <div ref="lineChart" style="width: 100%; height: 350px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
          <span>商品销售占比</span>
          </template>
          <div ref="pieChart" style="width: 100%; height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
          <span>热销商品明细</span>
          </template>
          <el-table :data="salesData.productSalesList" style="width: 100%">
            <el-table-column prop="productName" label="商品名称" />
            <el-table-column label="商品图片" width="100">
              <template #default="{ row }">
                <el-image v-if="row.productImage" :src="getImageUrl(row.productImage)" style="width: 60px; height: 60px" fit="cover" />
              </template>
            </el-table-column>
            <el-table-column prop="totalQuantity" label="销售数量" />
            <el-table-column label="销售额">
              <template #default="{ row }">¥{{ formatNumber(row.totalAmount) }}</template>
            </el-table-column>
            <el-table-column label="占比">
              <template #default="{ row }">
              {{ getPercentage(row.totalAmount) }}%
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
          <div class="card-header">
            <span>AI数据分析助手</span>
            <el-button type="primary" :loading="aiLoading" @click="askAI">
              <el-icon><ChatDotRound /></el-icon>
              生成分析报告
            </el-button>
          </div>
          </template>
          <div class="ai-container">
            <div v-if="aiLoading" class="ai-loading">
              <el-icon class="is-loading" size="40"><Loading /></el-icon>
              <p>AI正在分析数据中...</p>
            </div>
            <div v-else-if="aiResponse" class="ai-response" v-html="aiResponse"></div>
            <div v-else class="ai-empty">
              <el-icon size="60" color="#ddd"><ChatLineRound /></el-icon>
              <p>点击上方按钮，让AI为您分析销售数据</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import request from '@/utils/request'
import * as echarts from 'echarts'
import { Money, Document, Goods, TrendCharts, ChatDotRound, Loading, ChatLineRound } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const lineChart = ref(null)
const pieChart = ref(null)
let lineChartInstance = null
let pieChartInstance = null

const salesData = ref({
  totalSales: 0,
  totalOrders: 0,
  productSalesList: []
})
const timePeriod = ref('day')
const aiLoading = ref(false)
const aiResponse = ref('')

const todaySales = computed(() => {
  if (salesData.value.dailySales) {
    const today = Object.keys(salesData.value.dailySales).pop()
    return '¥' + formatNumber(salesData.value.dailySales[today])
  }
  return '¥0'
})

const formatNumber = (num) => {
  if (!num) return '0.00'
  return Number(num).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const getPercentage = (amount) => {
  if (!salesData.value.totalSales || salesData.value.totalSales === 0) return '0.00'
  return ((Number(amount) / Number(salesData.value.totalSales)) * 100).toFixed(2)
}

const getImageUrl = (path) => {
  if (!path) return ''
  return path
}

const fetchSalesData = async () => {
  try {
    const res = await request.get('/statistics/sales')
    if (res.data) {
      salesData.value = res.data
      updateCharts()
    }
  } catch (err) {
    console.error(err)
  }
}

const updateCharts = () => {
  updateLineChart()
  updatePieChart()
}

const updateLineChart = () => {
  if (!lineChartInstance) return

  let data = {}
  let title = ''
  if (timePeriod.value === 'day') {
    data = salesData.value.dailySales || {}
    title = '日销售额趋势'
  } else if (timePeriod.value === 'week') {
    data = salesData.value.weeklySales || {}
    title = '周销售额趋势'
  } else {
    data = salesData.value.monthlySales || {}
    title = '月销售额趋势'
  }

  const option = {
    title: { text: title, left: 'center' },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: Object.keys(data) },
    yAxis: { type: 'value', axisLabel: { formatter: '¥{value}' } },
    series: [{
      data: Object.values(data),
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(102, 126, 234, 0.5)' },
          { offset: 1, color: 'rgba(102, 126, 234, 0.1)' }
        ])
      },
      lineStyle: { color: '#667eea', width: 2 },
      itemStyle: { color: '#667eea' }
    }]
  }
  lineChartInstance.setOption(option)
}

const updatePieChart = () => {
  if (!pieChartInstance) return

  const data = (salesData.value.productSalesList || []).slice(0, 8).map(item => ({
    name: item.productName,
    value: Number(item.totalAmount)
  }))

  const option = {
    tooltip: { trigger: 'item', formatter: '{b}: ¥{c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left', top: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: '14', fontWeight: 'bold' } },
      labelLine: { show: false },
      data: data
    }]
  }
  pieChartInstance.setOption(option)
}

const askAI = async () => {
  aiLoading.value = true
  aiResponse.value = ''

  try {
    const prompt = `请分析以下销售数据，给出详细的分析报告和建议：

总销售额：¥${formatNumber(salesData.value.totalSales)}
总订单数：${salesData.value.totalOrders}

热销商品：
${salesData.value.productSalesList.slice(0, 5).map((item, index) =>
  `${index + 1}. ${item.productName} - 销售额¥${formatNumber(item.totalAmount)}，销量${item.totalQuantity}件`
).join('\n')}

日销售趋势：
${Object.entries(salesData.value.dailySales || {}).map(([date, amount]) =>
  `${date}: ¥${formatNumber(amount)}`
).join('\n')}

请从以下角度分析：
1. 整体销售情况总结
2. 热销商品分析
3. 销售趋势分析
4. 运营建议`

    const res = await request.post('/ai/chat', { prompt })

    if (res.data) {
      aiResponse.value = res.data.replace(/\n/g, '<br>')
    } else {
      ElMessage.error('AI分析失败')
      aiResponse.value = '<p style="color: #999">AI分析暂时不可用，请稍后重试。</p>'
    }
  } catch (err) {
    console.error(err)
    ElMessage.error('AI分析失败，请稍后重试')
    aiResponse.value = '<p style="color: #999">AI分析暂时不可用，请检查网络或API配置。</p>'
  } finally {
    aiLoading.value = false
  }
}

onMounted(() => {
  lineChartInstance = echarts.init(lineChart.value)
  pieChartInstance = echarts.init(pieChart.value)

  window.addEventListener('resize', () => {
    lineChartInstance && lineChartInstance.resize()
    pieChartInstance && pieChartInstance.resize()
  })

  fetchSalesData()
})

watch(timePeriod, () => {
  updateLineChart()
})
</script>

<style scoped>
.stat-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 6px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ai-container {
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ai-loading {
  text-align: center;
  color: #666;
}

.ai-loading .el-icon {
  animation: rotate 1s linear infinite;
  color: #409eff;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.ai-response {
  width: 100%;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  line-height: 1.8;
  color: #333;
}

.ai-empty {
  text-align: center;
  color: #999;
}

.ai-empty p {
  margin-top: 16px;
  font-size: 16px;
}
</style>

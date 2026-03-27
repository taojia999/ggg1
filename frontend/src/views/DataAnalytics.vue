<template>
  <div class="data-analytics">
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="6" v-for="stat in stats" :key="stat.title">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-value" :style="{ color: stat.color }">{{ stat.value }}</div>
          <div class="stat-title">{{ stat.title }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="16">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>报名趋势分析</span>
              <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" style="width: 280px" />
            </div>
          </template>
          <div ref="lineChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card class="chart-card" shadow="hover">
          <template #header><span>学院报名分布</span></template>
          <div ref="barChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="hover">
          <template #header><span>活动类型统计</span></template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="hover">
          <template #header><span>热门活动排行</span></template>
          <el-table :data="topEvents" style="width: 100%">
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="name" label="活动名称" />
            <el-table-column prop="registrations" label="报名人数" width="100" align="center" />
            <el-table-column prop="rate" label="报名率" width="100" align="center">
              <template #default="{ row }">
                <el-progress :percentage="row.rate" :stroke-width="10" />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'

const dateRange = ref([])
const lineChartRef = ref()
const barChartRef = ref()
const pieChartRef = ref()
let lineChart, barChart, pieChart

const stats = ref([
  { title: '总报名人数', value: '3,256', color: '#3b82f6' },
  { title: '本月新增', value: '486', color: '#10b981' },
  { title: '活动参与率', value: '78.5%', color: '#f97316' },
  { title: '平均满意度', value: '4.8', color: '#8b5cf6' }
])

const topEvents = ref([
  { name: 'Python编程讲座', registrations: 312, rate: 95 },
  { name: '校园马拉松', registrations: 289, rate: 88 },
  { name: '创新创业大赛', registrations: 256, rate: 82 },
  { name: '社区志愿服务', registrations: 198, rate: 75 },
  { name: '篮球友谊赛', registrations: 156, rate: 68 }
])

function initCharts() {
  lineChart = echarts.init(lineChartRef.value)
  barChart = echarts.init(barChartRef.value)
  pieChart = echarts.init(pieChartRef.value)

  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['报名人数', '签到人数'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '5%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value' },
    series: [
      { name: '报名人数', type: 'line', smooth: true, data: [820, 932, 901, 1234, 1290, 1330], itemStyle: { color: '#3b82f6' } },
      { name: '签到人数', type: 'line', smooth: true, data: [620, 732, 701, 934, 990, 1030], itemStyle: { color: '#10b981' } }
    ]
  })

  barChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '5%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: ['计算机学院', '软件学院', '理学院', '人文学院', '商学院'] },
    series: [{ type: 'bar', data: [520, 480, 380, 320, 280], itemStyle: { color: '#3b82f6', borderRadius: [0, 4, 4, 0] } }]
  })

  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, left: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      data: [
        { value: 35, name: '学术讲座', itemStyle: { color: '#3b82f6' } },
        { value: 28, name: '文体活动', itemStyle: { color: '#10b981' } },
        { value: 22, name: '志愿活动', itemStyle: { color: '#f97316' } },
        { value: 15, name: '社团活动', itemStyle: { color: '#8b5cf6' } }
      ]
    }]
  })
}

function handleResize() {
  lineChart?.resize()
  barChart?.resize()
  pieChart?.resize()
}

onMounted(() => { initCharts(); window.addEventListener('resize', handleResize) })
onUnmounted(() => { window.removeEventListener('resize', handleResize); lineChart?.dispose(); barChart?.dispose(); pieChart?.dispose() })
</script>

<style lang="scss" scoped>
.data-analytics {
  .stats-row { margin-bottom: 20px; }
  .stat-card { text-align: center; padding: 10px 0;
    .stat-value { font-size: 32px; font-weight: 600; }
    .stat-title { font-size: 14px; color: #909399; margin-top: 8px; }
  }
  .chart-card {
    .card-header { display: flex; justify-content: space-between; align-items: center; }
    .chart-container { height: 300px; }
  }
}
</style>

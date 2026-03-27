<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="6" v-for="stat in stats" :key="stat.title">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: stat.color }">
              <el-icon :size="24"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-title">{{ stat.title }}</div>
            </div>
          </div>
          <div class="stat-footer">
            <span :class="stat.trend > 0 ? 'up' : 'down'">
              <el-icon><component :is="stat.trend > 0 ? 'Top' : 'Bottom'" /></el-icon>
              {{ Math.abs(stat.trend) }}%
            </span>
            <span class="compare">较上周</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="16">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>活动报名趋势</span>
              <el-radio-group v-model="chartPeriod" size="small">
                <el-radio-button label="week">本周</el-radio-button>
                <el-radio-button label="month">本月</el-radio-button>
                <el-radio-button label="year">本年</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="lineChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <span>活动类型分布</span>
          </template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="12">
        <el-card class="table-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最新活动</span>
              <el-button type="primary" link @click="$router.push('/events')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentEvents" style="width: 100%">
            <el-table-column prop="name" label="活动名称" min-width="150">
              <template #default="{ row }">
                <div class="event-name">
                  <span class="event-title">{{ row.name }}</span>
                  <el-tag :type="getStatusType(row.status)" size="small">{{ row.statusText }}</el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="registrations" label="报名人数" width="100" align="center" />
            <el-table-column prop="date" label="活动时间" width="120" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card class="table-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>待审核报名</span>
              <el-button type="primary" link @click="$router.push('/registrations')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="pendingRegistrations" style="width: 100%">
            <el-table-column prop="userName" label="用户" width="100" />
            <el-table-column prop="eventName" label="活动" min-width="150" />
            <el-table-column prop="time" label="报名时间" width="120" />
            <el-table-column label="操作" width="120" align="center">
              <template #default>
                <el-button type="primary" size="small">审核</el-button>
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

const chartPeriod = ref('week')
const lineChartRef = ref()
const pieChartRef = ref()
let lineChart = null
let pieChart = null

const stats = ref([
  { title: '活动总数', value: '128', trend: 12, icon: 'Calendar', color: '#3b82f6' },
  { title: '报名人数', value: '3,256', trend: 8, icon: 'User', color: '#10b981' },
  { title: '待审核', value: '45', trend: -5, icon: 'Clock', color: '#f97316' },
  { title: '用户总数', value: '2,847', trend: 15, icon: 'UserFilled', color: '#8b5cf6' }
])

const recentEvents = ref([
  { name: 'Python编程讲座', status: 'active', statusText: '进行中', registrations: 156, date: '2026-03-15' },
  { name: '校园马拉松', status: 'pending', statusText: '待开始', registrations: 89, date: '2026-03-20' },
  { name: '志愿者招募', status: 'active', statusText: '进行中', registrations: 234, date: '2026-03-18' },
  { name: '创新创业大赛', status: 'completed', statusText: '已结束', registrations: 312, date: '2026-03-10' }
])

const pendingRegistrations = ref([
  { userName: '张三', eventName: 'Python编程讲座', time: '2026-03-10 14:30' },
  { userName: '李四', eventName: '校园马拉松', time: '2026-03-10 13:20' },
  { userName: '王五', eventName: '志愿者招募', time: '2026-03-10 11:45' },
  { userName: '赵六', eventName: 'Python编程讲座', time: '2026-03-10 10:15' }
])

function getStatusType(status) {
  const types = {
    active: 'success',
    pending: 'warning',
    completed: 'info',
    cancelled: 'danger'
  }
  return types[status] || 'info'
}

function initLineChart() {
  lineChart = echarts.init(lineChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['报名人数', '活动数量'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '5%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
    yAxis: { type: 'value' },
    series: [
      { name: '报名人数', type: 'line', smooth: true, data: [120, 132, 101, 134, 90, 230, 210], areaStyle: { opacity: 0.3 }, itemStyle: { color: '#3b82f6' } },
      { name: '活动数量', type: 'line', smooth: true, data: [20, 18, 15, 25, 22, 30, 28], areaStyle: { opacity: 0.3 }, itemStyle: { color: '#10b981' } }
    ]
  }
  lineChart.setOption(option)
}

function initPieChart() {
  pieChart = echarts.init(pieChartRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, left: 'center' },
    series: [{
      name: '活动类型',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      labelLine: { show: false },
      data: [
        { value: 35, name: '学术讲座', itemStyle: { color: '#3b82f6' } },
        { value: 28, name: '文体活动', itemStyle: { color: '#10b981' } },
        { value: 22, name: '志愿活动', itemStyle: { color: '#f97316' } },
        { value: 18, name: '社团活动', itemStyle: { color: '#8b5cf6' } },
        { value: 15, name: '其他', itemStyle: { color: '#6b7280' } }
      ]
    }]
  }
  pieChart.setOption(option)
}

function handleResize() {
  lineChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  initLineChart()
  initPieChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  lineChart?.dispose()
  pieChart?.dispose()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stats-row {
    margin-bottom: 20px;
  }

  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;

      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }

      .stat-info {
        margin-left: 16px;

        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #303133;
        }

        .stat-title {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }

    .stat-footer {
      margin-top: 16px;
      padding-top: 16px;
      border-top: 1px solid #ebeef5;
      font-size: 13px;

      .up { color: #10b981; }
      .down { color: #ef4444; }
      .compare { color: #909399; margin-left: 8px; }
    }
  }

  .chart-row {
    margin-bottom: 20px;
  }

  .chart-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .chart-container {
      height: 300px;
    }
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .event-name {
      display: flex;
      flex-direction: column;
      gap: 4px;

      .event-title {
        font-weight: 500;
      }
    }
  }
}
</style>

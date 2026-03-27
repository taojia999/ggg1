<template>
  <div class="event-detail">
    <el-page-header @back="$router.back()">
      <template #content>
        <span class="page-title">活动详情</span>
      </template>
    </el-page-header>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :xs="24" :lg="16">
        <el-card class="info-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>{{ event.name }}</span>
              <el-tag :type="getStatusType(event.status)" size="large">{{ event.statusText }}</el-tag>
            </div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="活动ID">{{ event.id }}</el-descriptions-item>
            <el-descriptions-item label="活动类型">{{ event.typeName }}</el-descriptions-item>
            <el-descriptions-item label="举办学院">{{ event.college }}</el-descriptions-item>
            <el-descriptions-item label="活动地点">{{ event.location }}</el-descriptions-item>
            <el-descriptions-item label="活动时间">{{ event.startTime }} ~ {{ event.endTime }}</el-descriptions-item>
            <el-descriptions-item label="报名时间">{{ event.registrationStart }} ~ {{ event.registrationEnd }}</el-descriptions-item>
            <el-descriptions-item label="人数限制">{{ event.maxRegistrations }} 人</el-descriptions-item>
            <el-descriptions-item label="报名方式">{{ event.registrationMethod }}</el-descriptions-item>
            <el-descriptions-item label="负责人">{{ event.managerName }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ event.managerPhone }}</el-descriptions-item>
            <el-descriptions-item label="活动简介" :span="2">{{ event.description }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card class="registrations-card" shadow="hover" style="margin-top: 20px">
          <template #header>
            <div class="card-header">
              <span>报名列表</span>
              <el-button type="primary" size="small" @click="exportRegistrations">导出</el-button>
            </div>
          </template>
          <el-table :data="registrations" style="width: 100%">
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="studentId" label="学号" width="120" />
            <el-table-column prop="college" label="学院" />
            <el-table-column prop="phone" label="联系方式" width="130" />
            <el-table-column prop="createTime" label="报名时间" width="160" />
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 'approved' ? 'success' : 'warning'" size="small">{{ row.status === 'approved' ? '已通过' : '待审核' }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card class="stats-card" shadow="hover">
          <template #header><span>报名统计</span></template>
          <div class="stat-item">
            <div class="stat-label">报名人数</div>
            <div class="stat-value">{{ event.currentRegistrations }} / {{ event.maxRegistrations }}</div>
            <el-progress :percentage="registrationRate" :stroke-width="10" />
          </div>
          <el-divider />
          <div class="stat-item">
            <div class="stat-label">审核通过</div>
            <div class="stat-value success">{{ event.approvedCount }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">待审核</div>
            <div class="stat-value warning">{{ event.pendingCount }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">已签到</div>
            <div class="stat-value info">{{ event.checkedInCount }}</div>
          </div>
        </el-card>

        <el-card class="actions-card" shadow="hover" style="margin-top: 20px">
          <template #header><span>操作</span></template>
          <div class="action-buttons">
            <el-button type="primary" @click="$router.push(`/events/edit/${event.id}`)">编辑活动</el-button>
            <el-button type="success" @click="publishEvent" v-if="event.status === 'pending'">发布活动</el-button>
            <el-button type="warning" @click="cancelEvent" v-if="event.status === 'active'">取消活动</el-button>
            <el-button type="danger" @click="deleteEvent">删除活动</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getEventDetail, deleteEvent as deleteEventApi } from '@/api/event'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()

const event = ref({
  id: 1, name: 'Python编程讲座', typeName: '学术讲座', college: '计算机学院', location: '教学楼A101',
  startTime: '2026-03-15 14:00', endTime: '2026-03-15 16:00',
  registrationStart: '2026-03-01 00:00', registrationEnd: '2026-03-14 23:59',
  maxRegistrations: 200, currentRegistrations: 156, registrationMethod: '在线报名',
  managerName: '张老师', managerPhone: '13800138000',
  description: '本次讲座将介绍Python编程的基础知识和实战应用，适合初学者参加。',
  status: 'active', statusText: '进行中',
  approvedCount: 140, pendingCount: 16, checkedInCount: 0
})

const registrations = ref([
  { name: '张三', studentId: '2021001', college: '计算机学院', phone: '13800138001', createTime: '2026-03-10 14:30', status: 'approved' },
  { name: '李四', studentId: '2021002', college: '软件学院', phone: '13800138002', createTime: '2026-03-10 13:20', status: 'approved' },
  { name: '王五', studentId: '2021003', college: '理学院', phone: '13800138003', createTime: '2026-03-10 11:45', status: 'pending' }
])

const registrationRate = computed(() => Math.round((event.value.currentRegistrations / event.value.maxRegistrations) * 100))

function getStatusType(status) {
  const types = { active: 'success', pending: 'warning', completed: 'info', cancelled: 'danger' }
  return types[status] || 'info'
}

function exportRegistrations() { ElMessage.success('导出中...') }
function publishEvent() { ElMessage.success('活动已发布'); event.value.status = 'active'; event.value.statusText = '进行中' }
function cancelEvent() {
  ElMessageBox.confirm('确定要取消该活动吗？', '提示', { type: 'warning' }).then(() => {
    ElMessage.success('活动已取消'); event.value.status = 'cancelled'; event.value.statusText = '已取消'
  })
}
function deleteEvent() {
  ElMessageBox.confirm('确定要删除该活动吗？', '提示', { type: 'warning' }).then(() => {
    ElMessage.success('删除成功'); router.push('/events')
  })
}

onMounted(() => {
  if (route.params.id) {
    // fetch event detail
  }
})
</script>

<style lang="scss" scoped>
.event-detail {
  .page-title { font-size: 18px; font-weight: 600; }
  .card-header { display: flex; justify-content: space-between; align-items: center; font-size: 16px; font-weight: 600; }
  .stats-card {
    .stat-item { margin-bottom: 16px;
      .stat-label { font-size: 14px; color: #909399; margin-bottom: 8px; }
      .stat-value { font-size: 24px; font-weight: 600; margin-bottom: 8px;
        &.success { color: #67c23a; }
        &.warning { color: #e6a23c; }
        &.info { color: #909399; }
      }
    }
  }
  .actions-card .action-buttons { display: flex; flex-direction: column; gap: 12px; }
}
</style>

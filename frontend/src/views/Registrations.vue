<template>
  <div class="registrations">
    <el-card class="filter-card" shadow="hover">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="活动">
          <el-select v-model="filterForm.eventId" placeholder="全部活动" clearable style="width: 200px">
            <el-option v-for="event in eventOptions" :key="event.id" :label="event.name" :value="event.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item label="报名时间">
          <el-date-picker v-model="filterForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" style="width: 240px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleFilter">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="hover">
      <div class="table-toolbar">
        <div class="toolbar-left">
          <el-button type="success" :disabled="!selectedIds.length" @click="batchApprove">批量通过</el-button>
          <el-button type="danger" :disabled="!selectedIds.length" @click="batchReject">批量拒绝</el-button>
        </div>
        <div class="toolbar-right">
          <el-button @click="exportData">
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
        </div>
      </div>

      <el-table :data="registrationList" v-loading="loading" @selection-change="handleSelectionChange" style="width: 100%">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userName" label="用户名" width="100" />
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="college" label="学院" width="140" />
        <el-table-column prop="eventName" label="报名活动" min-width="180" />
        <el-table-column prop="createTime" label="报名时间" width="160" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'pending'">
              <el-button type="success" size="small" @click="approve(row)">通过</el-button>
              <el-button type="danger" size="small" @click="reject(row)">拒绝</el-button>
            </template>
            <el-button type="primary" link size="small" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.pageSize" :page-sizes="[10, 20, 50, 100]" :total="pagination.total" layout="total, sizes, prev, pager, next, jumper" />
      </div>
    </el-card>

    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="400px">
      <el-input v-model="rejectReason" type="textarea" :rows="4" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReject">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { getRegistrationList, approveRegistration, rejectRegistration, batchApprove as batchApproveApi } from '@/api/registration'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const selectedIds = ref([])
const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const currentRejectId = ref(null)

const filterForm = reactive({ eventId: '', status: '', dateRange: null })
const pagination = reactive({ page: 1, pageSize: 10, total: 0 })

const eventOptions = ref([
  { id: 1, name: 'Python编程讲座' },
  { id: 2, name: '校园马拉松' },
  { id: 3, name: '社区志愿服务' }
])

const registrationList = ref([
  { id: 1, userName: '张三', studentId: '2021001', college: '计算机学院', eventName: 'Python编程讲座', createTime: '2026-03-10 14:30', status: 'pending', statusText: '待审核' },
  { id: 2, userName: '李四', studentId: '2021002', college: '软件学院', eventName: '校园马拉松', createTime: '2026-03-10 13:20', status: 'approved', statusText: '已通过' },
  { id: 3, userName: '王五', studentId: '2021003', college: '理学院', eventName: '社区志愿服务', createTime: '2026-03-10 11:45', status: 'pending', statusText: '待审核' },
  { id: 4, userName: '赵六', studentId: '2021004', college: '人文学院', eventName: 'Python编程讲座', createTime: '2026-03-10 10:15', status: 'rejected', statusText: '已拒绝' }
])

function getStatusType(status) {
  const types = { pending: 'warning', approved: 'success', rejected: 'danger' }
  return types[status] || 'info'
}

function handleFilter() { pagination.page = 1 }
function resetFilter() { Object.assign(filterForm, { eventId: '', status: '', dateRange: null }) }
function handleSelectionChange(selection) { selectedIds.value = selection.map(item => item.id) }

function approve(row) {
  ElMessage.success(`已通过 ${row.userName} 的报名申请`)
  row.status = 'approved'
  row.statusText = '已通过'
}

function reject(row) {
  currentRejectId.value = row.id
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

function confirmReject() {
  if (!rejectReason.value) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  ElMessage.success('已拒绝该报名申请')
  rejectDialogVisible.value = false
  const item = registrationList.value.find(r => r.id === currentRejectId.value)
  if (item) { item.status = 'rejected'; item.statusText = '已拒绝' }
}

function batchApprove() {
  ElMessage.success(`已批量通过 ${selectedIds.value.length} 条报名`)
}

function batchReject() {
  ElMessage.warning(`已批量拒绝 ${selectedIds.value.length} 条报名`)
}

function viewDetail(row) { ElMessage.info(`查看详情: ${row.userName}`) }
function exportData() { ElMessage.success('数据导出中...') }
</script>

<style lang="scss" scoped>
.registrations {
  .filter-card { margin-bottom: 16px; }
  .filter-form { display: flex; flex-wrap: wrap; gap: 8px; }
  .table-card {
    .table-toolbar { display: flex; justify-content: space-between; margin-bottom: 16px; }
    .pagination-wrapper { margin-top: 20px; display: flex; justify-content: flex-end; }
  }
}
</style>

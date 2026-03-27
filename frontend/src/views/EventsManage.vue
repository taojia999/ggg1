<template>
  <div class="events-manage">
    <el-card class="toolbar-card" shadow="hover">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-button type="primary" @click="$router.push('/events/create')">
            <el-icon><Plus /></el-icon>
            新增活动
          </el-button>
          <el-button>
            <el-icon><Upload /></el-icon>
            批量导入
          </el-button>
          <el-button>
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
        </div>
        <div class="toolbar-right">
          <el-input v-model="searchKeyword" placeholder="搜索活动名称、ID或负责人" style="width: 280px" clearable>
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </div>
    </el-card>

    <el-card class="filter-card" shadow="hover">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="活动状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="进行中" value="ACTIVE" />
            <el-option label="已结束" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动类型">
          <el-select v-model="filterForm.type" placeholder="全部类型" clearable style="width: 140px">
            <el-option label="学术讲座" value="学术讲座" />
            <el-option label="文体活动" value="文体活动" />
            <el-option label="志愿服务" value="志愿服务" />
            <el-option label="社团活动" value="社团活动" />
          </el-select>
        </el-form-item>
        <el-form-item label="举办学院">
          <el-select v-model="filterForm.college" placeholder="全部学院" clearable style="width: 140px">
            <el-option label="计算机学院" value="计算机学院" />
            <el-option label="体育学院" value="体育学院" />
            <el-option label="理学院" value="理学院" />
            <el-option label="人文学院" value="人文学院" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker v-model="filterForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" style="width: 240px" />
        </el-form-item>
        <el-form-item>
          <el-button @click="handleFilter">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="hover">
      <el-table :data="eventList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="活动ID" width="80" />
        <el-table-column prop="name" label="活动名称" min-width="180">
          <template #default="{ row }">
            <div class="event-info">
              <span class="event-name">{{ row.name }}</span>
              <span class="event-type">{{ row.typeName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="college" label="举办学院" width="120" />
        <el-table-column prop="date" label="活动时间" width="160">
          <template #default="{ row }">
            <div>{{ row.startDate }}</div>
            <div class="sub-text">{{ row.startTime }} - {{ row.endTime }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="活动地点" width="140" />
        <el-table-column prop="registrations" label="报名情况" width="120" align="center">
          <template #default="{ row }">
            <span class="registration-count">{{ row.currentRegistrations }}</span>
            <span class="registration-limit">/ {{ row.maxRegistrations }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="manager" label="负责人" width="100" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewDetail(row.id)">查看</el-button>
            <el-button type="primary" link size="small" @click="editEvent(row.id)">编辑</el-button>
            <el-button type="primary" link size="small" @click="viewRegistrations(row.id)">报名</el-button>
            <el-dropdown @command="(cmd) => handleCommand(cmd, row)">
              <el-button type="primary" link size="small">
                更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="publish">发布</el-dropdown-item>
                  <el-dropdown-item command="cancel">取消</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.pageSize" :page-sizes="[10, 20, 50, 100]" :total="pagination.total" layout="total, sizes, prev, pager, next, jumper" @size-change="handleSizeChange" @current-change="handleCurrentChange" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getEventList, deleteEvent } from '@/api/event'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const searchKeyword = ref('')

const filterForm = reactive({
  status: '',
  type: '',
  college: '',
  dateRange: null
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const eventList = ref([])

function getStatusType(status) {
  const types = { ACTIVE: 'success', PENDING: 'warning', COMPLETED: 'info', CANCELLED: 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { ACTIVE: '进行中', PENDING: '待审核', COMPLETED: '已结束', CANCELLED: '已取消' }
  return texts[status] || status
}

function getTypeText(type) {
  const texts = { '学术讲座': '学术讲座', '文体活动': '文体活动', '志愿服务': '志愿服务', '社团活动': '社团活动', '职业发展': '职业发展' }
  return texts[type] || type
}

function formatDate(date) {
  if (!date) return ''
  return date.split('T')[0]
}

function formatTime(date) {
  if (!date) return ''
  const parts = date.split('T')
  if (parts.length > 1) {
    return parts[1].substring(0, 5)
  }
  return ''
}

function handleFilter() {
  pagination.page = 1
  fetchEventList()
}

function resetFilter() {
  filterForm.status = ''
  filterForm.type = ''
  filterForm.college = ''
  filterForm.dateRange = null
  handleFilter()
}

async function fetchEventList() {
  loading.value = true
  try {
    const res = await getEventList({ 
      status: filterForm.status, 
      type: filterForm.type, 
      college: filterForm.college, 
      page: pagination.page, 
      size: pagination.pageSize, 
      keyword: searchKeyword.value 
    })
    const pageData = res.data
    eventList.value = pageData.content.map(event => ({
      ...event,
      typeName: getTypeText(event.type),
      statusText: getStatusText(event.status),
      startDate: formatDate(event.startTime),
      startTime: formatTime(event.startTime),
      endTime: formatTime(event.endTime),
      manager: event.managerName
    }))
    pagination.total = pageData.totalElements
  } catch (error) {
    console.error('获取活动列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSizeChange(val) {
  pagination.pageSize = val
  fetchEventList()
}

function handleCurrentChange(val) {
  pagination.page = val
  fetchEventList()
}

function viewDetail(id) {
  router.push(`/events/${id}`)
}

function editEvent(id) {
  router.push(`/events/edit/${id}`)
}

function viewRegistrations(id) {
  router.push({ path: '/registrations', query: { eventId: id } })
}

async function handleCommand(command, row) {
  switch (command) {
    case 'publish':
      ElMessage.success('活动已发布')
      break
    case 'cancel':
      ElMessage.warning('活动已取消')
      break
    case 'delete':
      ElMessageBox.confirm('确定要删除该活动吗？', '提示', { type: 'warning' }).then(async () => {
        await deleteEvent(row.id)
        ElMessage.success('删除成功')
        fetchEventList()
      })
      break
  }
}

onMounted(() => {
  fetchEventList()
})
</script>

<style lang="scss" scoped>
.events-manage {
  .toolbar-card {
    margin-bottom: 16px;

    .toolbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 16px;

      .toolbar-left {
        display: flex;
        gap: 8px;
      }
    }
  }

  .filter-card {
    margin-bottom: 16px;

    .filter-form {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }
  }

  .table-card {
    .event-info {
      .event-name {
        font-weight: 500;
        display: block;
      }
      .event-type {
        font-size: 12px;
        color: #909399;
      }
    }

    .sub-text {
      font-size: 12px;
      color: #909399;
    }

    .registration-count {
      color: #1e40af;
      font-weight: 600;
    }

    .registration-limit {
      color: #909399;
    }

    .pagination-wrapper {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>

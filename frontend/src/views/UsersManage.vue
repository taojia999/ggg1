<template>
  <div class="users-manage">
    <el-card class="toolbar-card" shadow="hover">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加用户
          </el-button>
          <el-button>
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
        </div>
        <div class="toolbar-right">
          <el-input v-model="searchKeyword" placeholder="搜索用户名、学号或手机号" style="width: 280px" clearable>
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </div>
    </el-card>

    <el-card class="filter-card" shadow="hover">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="用户角色">
          <el-select v-model="filterForm.role" placeholder="全部角色" clearable style="width: 140px">
            <el-option label="学生" value="student" />
            <el-option label="教师" value="teacher" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属学院">
          <el-select v-model="filterForm.college" placeholder="全部学院" clearable style="width: 140px">
            <el-option label="计算机学院" value="computer" />
            <el-option label="软件学院" value="software" />
            <el-option label="理学院" value="science" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="正常" value="active" />
            <el-option label="禁用" value="disabled" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleFilter">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="hover">
      <el-table :data="userList" v-loading="loading" style="width: 100%">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="用户名" min-width="120">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="32" class="avatar">{{ row.name.charAt(0) }}</el-avatar>
              <span class="username">{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="studentId" label="学号/工号" width="120" />
        <el-table-column prop="college" label="所属学院" width="140" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)">{{ row.roleName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="registrations" label="报名次数" width="100" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'danger'">{{ row.status === 'active' ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="120" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewDetail(row)">查看</el-button>
            <el-button type="primary" link size="small" @click="editUser(row)">编辑</el-button>
            <el-button type="warning" link size="small" @click="resetPassword(row)">重置密码</el-button>
            <el-button type="danger" link size="small" @click="deleteUser(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.pageSize" :page-sizes="[10, 20, 50, 100]" :total="pagination.total" layout="total, sizes, prev, pager, next, jumper" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="userFormRef" :model="userForm" :rules="userRules" label-width="80px">
        <el-form-item label="用户名" prop="name">
          <el-input v-model="userForm.name" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="学号/工号" prop="studentId">
          <el-input v-model="userForm.studentId" placeholder="请输入学号/工号" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" style="width: 100%">
            <el-option label="学生" value="student" />
            <el-option label="教师" value="teacher" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属学院" prop="college">
          <el-select v-model="userForm.college" style="width: 100%">
            <el-option label="计算机学院" value="computer" />
            <el-option label="软件学院" value="software" />
            <el-option label="理学院" value="science" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { getUserList, deleteUser as deleteUserApi, resetPassword as resetPasswordApi } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const searchKeyword = ref('')
const dialogVisible = ref(false)
const dialogTitle = ref('添加用户')
const userFormRef = ref()

const filterForm = reactive({ role: '', college: '', status: '' })
const pagination = reactive({ page: 1, pageSize: 10, total: 0 })

const userList = ref([
  { id: 1, name: '张三', studentId: '2021001', college: '计算机学院', role: 'student', roleName: '学生', phone: '13800138001', registrations: 5, status: 'active', createTime: '2026-01-15' },
  { id: 2, name: '李四', studentId: '2021002', college: '软件学院', role: 'student', roleName: '学生', phone: '13800138002', registrations: 3, status: 'active', createTime: '2026-01-16' },
  { id: 3, name: '王老师', studentId: 'T001', college: '计算机学院', role: 'teacher', roleName: '教师', phone: '13800138003', registrations: 0, status: 'active', createTime: '2026-01-10' },
  { id: 4, name: '管理员', studentId: 'A001', college: '计算机学院', role: 'admin', roleName: '管理员', phone: '13800138004', registrations: 0, status: 'active', createTime: '2026-01-01' }
])

const userForm = reactive({ id: null, name: '', studentId: '', role: 'student', college: '', phone: '', email: '' })
const userRules = {
  name: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  studentId: [{ required: true, message: '请输入学号/工号', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  college: [{ required: true, message: '请选择所属学院', trigger: 'change' }]
}

function getRoleType(role) {
  const types = { student: 'primary', teacher: 'success', admin: 'warning' }
  return types[role] || 'info'
}

function handleFilter() { pagination.page = 1 }
function resetFilter() { Object.assign(filterForm, { role: '', college: '', status: '' }) }

function handleAdd() {
  dialogTitle.value = '添加用户'
  Object.assign(userForm, { id: null, name: '', studentId: '', role: 'student', college: '', phone: '', email: '' })
  dialogVisible.value = true
}

function viewDetail(row) { ElMessage.info(`查看用户: ${row.name}`) }
function editUser(row) {
  dialogTitle.value = '编辑用户'
  Object.assign(userForm, row)
  dialogVisible.value = true
}

function resetPassword(row) {
  ElMessageBox.confirm(`确定要重置用户 ${row.name} 的密码吗？`, '提示', { type: 'warning' }).then(() => {
    ElMessage.success('密码已重置为默认密码')
  })
}

function deleteUser(row) {
  ElMessageBox.confirm(`确定要删除用户 ${row.name} 吗？`, '提示', { type: 'warning' }).then(() => {
    ElMessage.success('删除成功')
  })
}

async function submitForm() {
  const valid = await userFormRef.value.validate().catch(() => false)
  if (!valid) return
  ElMessage.success(userForm.id ? '编辑成功' : '添加成功')
  dialogVisible.value = false
}
</script>

<style lang="scss" scoped>
.users-manage {
  .toolbar-card, .filter-card { margin-bottom: 16px; }
  .toolbar { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px; }
  .filter-form { display: flex; flex-wrap: wrap; gap: 8px; }
  .user-info { display: flex; align-items: center; gap: 8px; .avatar { background-color: #1e40af; color: #fff; } }
  .pagination-wrapper { margin-top: 20px; display: flex; justify-content: flex-end; }
}
</style>

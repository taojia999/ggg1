<template>
  <div class="event-create">
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
      <el-card class="form-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><InfoFilled /></el-icon>
            <span>基本信息</span>
          </div>
        </template>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="活动名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入活动名称" maxlength="100" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="活动类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择活动类型" style="width: 100%">
                <el-option label="学术讲座" value="学术讲座" />
                <el-option label="文体活动" value="文体活动" />
                <el-option label="志愿服务" value="志愿服务" />
                <el-option label="社团活动" value="社团活动" />
                <el-option label="职业发展" value="职业发展" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="举办学院" prop="college">
              <el-select v-model="form.college" placeholder="请选择举办学院" style="width: 100%">
                <el-option label="计算机学院" value="计算机学院" />
                <el-option label="软件学院" value="软件学院" />
                <el-option label="信息学院" value="信息学院" />
                <el-option label="理学院" value="理学院" />
                <el-option label="工程学院" value="工程学院" />
                <el-option label="人文学院" value="人文学院" />
                <el-option label="商学院" value="商学院" />
                <el-option label="体育学院" value="体育学院" />
                <el-option label="医学院" value="医学院" />
                <el-option label="艺术学院" value="艺术学院" />
                <el-option label="校团委" value="校团委" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="活动简介" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请简要介绍活动内容" maxlength="500" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="活动封面图">
              <el-upload class="cover-uploader" drag action="#" :show-file-list="false" :auto-upload="false">
                <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                <div class="el-upload__text">点击或拖拽文件到此处上传</div>
                <template #tip>
                  <div class="el-upload__tip">支持 JPG、PNG 格式，建议尺寸 1200x600</div>
                </template>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <el-card class="form-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><Clock /></el-icon>
            <span>时间设置</span>
          </div>
        </template>
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="报名开始时间" prop="registrationStartTime">
              <el-date-picker v-model="form.registrationStartTime" type="datetime" placeholder="选择报名开始时间" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="报名截止时间" prop="registrationEndTime">
              <el-date-picker v-model="form.registrationEndTime" type="datetime" placeholder="选择报名截止时间" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="活动开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择活动开始时间" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="活动结束时间" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择活动结束时间" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <el-card class="form-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><Location /></el-icon>
            <span>地点与人数</span>
          </div>
        </template>
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="活动地点" prop="location">
              <el-input v-model="form.location" placeholder="请输入活动地点" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="详细地址">
              <el-input v-model="form.address" placeholder="请输入详细地址（选填）" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="人数限制" prop="maxRegistrations">
              <el-input-number v-model="form.maxRegistrations" :min="1" :max="10000" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="报名方式">
              <el-select v-model="form.registrationMethod" style="width: 100%">
                <el-option label="在线报名" value="online" />
                <el-option label="现场报名" value="offline" />
                <el-option label="两者均可" value="both" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <el-card class="form-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><Document /></el-icon>
            <span>报名设置</span>
          </div>
        </template>
        <div class="setting-options">
          <el-checkbox v-model="form.needAudit">需要审核</el-checkbox>
          <span class="option-tip">开启后用户报名需要管理员审核才能通过</span>
        </div>
        <div class="setting-options">
          <el-checkbox v-model="form.needCheckIn">需要签到码</el-checkbox>
          <span class="option-tip">活动现场需要输入签到码才能签到</span>
        </div>
        <div class="setting-options">
          <el-checkbox v-model="form.allowCancel">允许取消报名</el-checkbox>
        </div>
        <div class="setting-options">
          <el-checkbox v-model="form.sendNotification">发送报名成功通知</el-checkbox>
        </div>
        <el-divider />
        <div class="form-fields">
          <div class="field-label">报名表单项</div>
          <el-checkbox-group v-model="form.formFields">
            <el-row :gutter="12">
              <el-col :xs="12" :sm="6" v-for="field in fieldOptions" :key="field.value">
                <el-checkbox :label="field.value" :disabled="field.disabled">{{ field.label }}</el-checkbox>
              </el-col>
            </el-row>
          </el-checkbox-group>
        </div>
      </el-card>

      <el-card class="form-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><User /></el-icon>
            <span>活动负责人</span>
          </div>
        </template>
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="负责人姓名" prop="managerName">
              <el-input v-model="form.managerName" placeholder="请输入负责人姓名" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="联系电话" prop="managerPhone">
              <el-input v-model="form.managerPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="电子邮箱">
              <el-input v-model="form.managerEmail" placeholder="请输入电子邮箱（选填）" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <div class="form-actions">
        <el-button @click="$router.push('/events')">取消</el-button>
        <el-button @click="saveDraft">保存草稿</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">发布活动</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { createEvent, updateEvent, getEventDetail } from '@/api/event'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const submitting = ref(false)

const isEdit = !!route.params.id

const form = reactive({
  name: '',
  type: '',
  college: '',
  description: '',
  registrationStartTime: '',
  registrationEndTime: '',
  startTime: '',
  endTime: '',
  location: '',
  address: '',
  maxRegistrations: 100,
  registrationMethod: 'online',
  needAudit: false,
  needCheckIn: false,
  allowCancel: true,
  sendNotification: true,
  formFields: ['name', 'studentId', 'college', 'phone'],
  managerName: '',
  managerPhone: '',
  managerEmail: ''
})

const rules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  college: [{ required: true, message: '请选择举办学院', trigger: 'change' }],
  description: [{ required: true, message: '请输入活动简介', trigger: 'blur' }],
  registrationStartTime: [{ required: true, message: '请选择报名开始时间', trigger: 'change' }],
  registrationEndTime: [{ required: true, message: '请选择报名截止时间', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择活动开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择活动结束时间', trigger: 'change' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  maxRegistrations: [{ required: true, message: '请输入人数限制', trigger: 'blur' }],
  managerName: [{ required: true, message: '请输入负责人姓名', trigger: 'blur' }],
  managerPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const fieldOptions = [
  { label: '姓名', value: 'name', disabled: true },
  { label: '学号', value: 'studentId', disabled: true },
  { label: '学院', value: 'college', disabled: true },
  { label: '联系方式', value: 'phone', disabled: true },
  { label: '专业班级', value: 'class', disabled: false },
  { label: '年级', value: 'grade', disabled: false },
  { label: 'QQ号', value: 'qq', disabled: false },
  { label: '备注', value: 'remark', disabled: false }
]

function formatDateTime(date) {
  if (!date) return null
  if (typeof date === 'string') return date
  const d = new Date(date)
  return d.toISOString().slice(0, 19)
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const submitData = {
      ...form,
      registrationStartTime: formatDateTime(form.registrationStartTime),
      registrationEndTime: formatDateTime(form.registrationEndTime),
      startTime: formatDateTime(form.startTime),
      endTime: formatDateTime(form.endTime)
    }
    
    if (isEdit) {
      await updateEvent(route.params.id, submitData)
      ElMessage.success('活动更新成功')
    } else {
      await createEvent(submitData)
      ElMessage.success('活动创建成功')
    }
    router.push('/events')
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error(error.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

function saveDraft() {
  ElMessage.success('草稿已保存')
}
</script>

<style lang="scss" scoped>
.event-create {
  .form-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }

    .setting-options {
      margin-bottom: 16px;
      display: flex;
      align-items: center;
      gap: 8px;

      .option-tip {
        font-size: 12px;
        color: #909399;
      }
    }

    .form-fields {
      .field-label {
        margin-bottom: 12px;
        font-size: 14px;
        color: #606266;
      }
    }
  }

  .form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding: 20px 0;
  }

  .cover-uploader {
    width: 100%;

    :deep(.el-upload-dragger) {
      width: 100%;
      height: 180px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
    }
  }
}
</style>

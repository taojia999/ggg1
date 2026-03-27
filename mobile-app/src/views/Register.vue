<template>
  <div class="register-page page-container">
    <header class="header">
      <el-icon class="back-btn" @click="goBack"><ArrowLeft /></el-icon>
      <h1>活动报名</h1>
    </header>

    <div class="event-summary">
      <h2>{{ event.title }}</h2>
      <div class="summary-info">
        <span><el-icon><Calendar /></el-icon> {{ event.time }}</span>
        <span><el-icon><Location /></el-icon> {{ event.location }}</span>
      </div>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" class="register-form">
      <div class="form-section card">
        <h3>个人信息</h3>
        <el-form-item label="姓名">
          <el-input v-model="form.name" disabled />
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="form.studentId" disabled />
        </el-form-item>
        <el-form-item label="学院">
          <el-input v-model="form.college" disabled />
        </el-form-item>
        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号码" />
        </el-form-item>
      </div>

      <div class="form-section card">
        <h3>附加信息</h3>
        <el-form-item label="学历层次" prop="education">
          <el-select v-model="form.education" placeholder="请选择" style="width: 100%">
            <el-option label="本科生" value="undergraduate" />
            <el-option label="研究生" value="graduate" />
            <el-option label="博士生" value="phd" />
            <el-option label="教师" value="teacher" />
          </el-select>
        </el-form-item>
        <el-form-item label="对AI的了解程度" prop="aiLevel">
          <el-select v-model="form.aiLevel" placeholder="请选择" style="width: 100%">
            <el-option label="初学者" value="beginner" />
            <el-option label="有一定了解" value="intermediate" />
            <el-option label="深入研究" value="advanced" />
          </el-select>
        </el-form-item>
        <el-form-item label="参加目的" prop="purpose">
          <el-input 
            v-model="form.purpose" 
            type="textarea" 
            :rows="3" 
            placeholder="请简要描述您参加本次讲座的目的和期望..." 
          />
        </el-form-item>
        <el-form-item label="是否需要讲座资料" prop="needMaterials">
          <el-radio-group v-model="form.needMaterials">
            <el-radio label="yes">是</el-radio>
            <el-radio label="no">否</el-radio>
          </el-radio-group>
        </el-form-item>
      </div>

      <div class="form-section card">
        <h3>报名须知</h3>
        <div class="notice-content">
          <p>1. 请确保填写的信息真实有效，如信息有误导致无法正常参与活动，后果自负。</p>
          <p>2. 报名成功后，系统将自动生成电子凭证，请在活动当天凭凭证入场。</p>
          <p>3. 如需取消报名，请在活动开始前24小时通过系统申请，逾期将计入失信记录。</p>
          <p>4. 活动现场将进行签到，未签到者将影响后续活动报名资格。</p>
          <p>5. 本次活动可获得2个第二课堂学分，签到并全程参与方可获得。</p>
        </div>
        <el-checkbox v-model="agreeTerms">我已阅读并同意以上报名须知</el-checkbox>
      </div>
    </el-form>

    <div class="bottom-bar">
      <el-button 
        type="primary" 
        size="large" 
        class="submit-btn"
        :disabled="!agreeTerms"
        @click="handleSubmit"
      >
        提交报名
      </el-button>
    </div>

    <el-dialog v-model="showConfirmModal" title="确认报名" width="90%" class="confirm-modal">
      <p class="confirm-text">请确认您已填写完整且准确的信息，提交后将无法修改。</p>
      <div class="modal-actions">
        <el-button @click="showConfirmModal = false">取消</el-button>
        <el-button type="primary" @click="confirmSubmit">确认</el-button>
      </div>
    </el-dialog>

    <el-dialog v-model="showSuccessModal" title="" width="90%" class="success-modal" :show-close="false">
      <div class="success-content">
        <div class="success-icon">
          <el-icon :size="48"><CircleCheck /></el-icon>
        </div>
        <h3>报名成功</h3>
        <p>您已成功报名"{{ event.title }}"</p>
        <div class="success-actions">
          <el-button type="primary" @click="viewTicket">查看凭证</el-button>
          <el-button @click="goHome">返回首页</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Calendar, Location, CircleCheck } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const showConfirmModal = ref(false)
const showSuccessModal = ref(false)
const agreeTerms = ref(false)

const event = ref({
  id: 1,
  title: '人工智能与未来教育发展学术讲座',
  time: '2024-11-15 14:00-16:00',
  location: '主楼302报告厅'
})

const form = reactive({
  name: userStore.userInfo.name || '张三',
  studentId: userStore.userInfo.studentId || '20210001',
  college: userStore.userInfo.college || '计算机学院',
  phone: '138****1234',
  education: '',
  aiLevel: '',
  purpose: '',
  needMaterials: 'yes'
})

const rules = {
  phone: [{ required: true, message: '请输入手机号码', trigger: 'blur' }],
  education: [{ required: true, message: '请选择学历层次', trigger: 'change' }],
  aiLevel: [{ required: true, message: '请选择了解程度', trigger: 'change' }],
  purpose: [{ required: true, message: '请填写参加目的', trigger: 'blur' }]
}

function goBack() {
  router.back()
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  if (!agreeTerms.value) {
    ElMessage.warning('请先阅读并同意报名须知')
    return
  }
  
  showConfirmModal.value = true
}

function confirmSubmit() {
  showConfirmModal.value = false
  
  setTimeout(() => {
    showSuccessModal.value = true
  }, 500)
}

function viewTicket() {
  router.push('/profile?tab=tickets')
}

function goHome() {
  router.push('/home')
}

onMounted(() => {
  const eventId = route.params.id
  console.log('活动ID:', eventId)
})
</script>

<style lang="scss" scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 50;
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: $white;
  box-shadow: $shadow-sm;
  
  .back-btn {
    font-size: 20px;
    color: $text-secondary;
    cursor: pointer;
  }
  
  h1 {
    flex: 1;
    text-align: center;
    font-size: 18px;
    font-weight: bold;
    color: $text-primary;
    margin-right: 20px;
  }
}

.event-summary {
  background: $white;
  padding: 16px;
  border-bottom: 1px solid $border-color;
  
  h2 {
    font-size: 16px;
    font-weight: bold;
    color: $text-primary;
    margin-bottom: 8px;
  }
  
  .summary-info {
    display: flex;
    gap: 16px;
    font-size: 13px;
    color: $text-secondary;
    
    span {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}

.register-form {
  padding: 16px;
}

.form-section {
  padding: 16px;
  margin-bottom: 16px;
  
  h3 {
    font-size: 15px;
    font-weight: bold;
    color: $text-primary;
    margin-bottom: 16px;
  }
  
  :deep(.el-form-item) {
    margin-bottom: 16px;
  }
  
  :deep(.el-form-item__label) {
    font-size: 13px;
    color: $text-secondary;
    margin-bottom: 4px;
  }
  
  :deep(.el-input__wrapper) {
    background: $bg-color;
  }
  
  :deep(.el-input.is-disabled .el-input__wrapper) {
    background: $bg-color;
  }
}

.notice-content {
  margin-bottom: 12px;
  
  p {
    font-size: 13px;
    color: $text-secondary;
    line-height: 1.6;
    margin-bottom: 4px;
  }
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: $white;
  border-top: 1px solid $border-color;
  padding: 12px 16px;
  z-index: 50;
  
  .submit-btn {
    width: 100%;
    background: $primary;
    border-color: $primary;
    
    &:disabled {
      background: #d1d5db;
      border-color: #d1d5db;
    }
  }
}

.confirm-text {
  text-align: center;
  font-size: 14px;
  color: $text-secondary;
  margin-bottom: 20px;
}

.modal-actions {
  display: flex;
  gap: 12px;
  
  .el-button {
    flex: 1;
  }
}

.success-content {
  text-align: center;
  padding: 20px 0;
  
  .success-icon {
    width: 64px;
    height: 64px;
    background: rgba(#16a34a, 0.1);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 16px;
    color: #16a34a;
  }
  
  h3 {
    font-size: 18px;
    font-weight: bold;
    color: $text-primary;
    margin-bottom: 8px;
  }
  
  p {
    font-size: 14px;
    color: $text-secondary;
    margin-bottom: 20px;
  }
}

.success-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .el-button {
    width: 100%;
  }
}
</style>

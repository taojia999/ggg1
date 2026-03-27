<template>
  <div class="signin-page page-container">
    <header class="header">
      <el-icon class="back-btn" @click="goBack"><ArrowLeft /></el-icon>
      <h1>活动签到</h1>
    </header>

    <div class="signin-options card">
      <h2>选择签到方式</h2>
      <div class="options">
        <el-button type="primary" size="large" class="option-btn" @click="openQrcodeSignin">
          <el-icon><Grid /></el-icon>
          <span>扫描二维码签到</span>
        </el-button>
        <el-button size="large" class="option-btn outline" @click="openLocationSignin">
          <el-icon><Location /></el-icon>
          <span>定位签到</span>
        </el-button>
      </div>
    </div>

    <div class="available-events card">
      <h2>今日可签到活动</h2>
      <div class="event-list">
        <div v-for="event in availableEvents" :key="event.id" class="event-item">
          <div class="event-header">
            <h3>{{ event.title }}</h3>
            <span :class="['status-tag', event.canSignin ? 'status-active' : 'status-waiting']">
              {{ event.canSignin ? '可签到' : '未开始' }}
            </span>
          </div>
          <div class="event-info">
            <span><el-icon><Calendar /></el-icon> {{ event.time }}</span>
            <span><el-icon><Location /></el-icon> {{ event.location }}</span>
          </div>
          <div class="event-footer">
            <span class="signin-time">签到时间: {{ event.signinTime }}</span>
            <el-button 
              v-if="event.canSignin" 
              type="primary" 
              size="small"
              @click="doSignin(event)"
            >
              立即签到
            </el-button>
            <span v-else class="disabled-btn">签到未开始</span>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showQrcodeModal" title="扫描二维码" width="90%">
      <div class="qrcode-content">
        <div class="camera-area">
          <el-icon :size="48"><Grid /></el-icon>
          <p>请将二维码对准摄像头</p>
        </div>
        <p class="tip">扫描活动现场的二维码进行签到</p>
      </div>
    </el-dialog>

    <el-dialog v-model="showLocationModal" title="定位签到" width="90%">
      <div class="location-content">
        <div class="map-area">
          <el-icon :size="48"><Location /></el-icon>
        </div>
        <p class="tip">正在获取您的位置信息，请确保已开启定位权限</p>
        <div class="modal-actions">
          <el-button @click="showLocationModal = false">取消</el-button>
          <el-button type="primary" @click="confirmLocationSignin">确认签到</el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showSuccessModal" title="" width="90%" :show-close="false">
      <div class="success-content">
        <div class="success-icon">
          <el-icon :size="48"><CircleCheck /></el-icon>
        </div>
        <h3>签到成功</h3>
        <p>您已成功签到"{{ signedEvent?.title }}"</p>
        <p class="signin-time">签到时间: {{ signinTime }}</p>
        <el-button type="primary" @click="showSuccessModal = false">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Grid, Location, Calendar, CircleCheck } from '@element-plus/icons-vue'

const router = useRouter()

const showQrcodeModal = ref(false)
const showLocationModal = ref(false)
const showSuccessModal = ref(false)
const signedEvent = ref(null)
const signinTime = ref('')

const availableEvents = ref([
  {
    id: 1,
    title: '校园志愿服务日 - 社区环境美化活动',
    time: '11-20 09:00-12:00',
    location: '校外社区',
    signinTime: '08:30-09:30',
    canSignin: true
  },
  {
    id: 2,
    title: '人工智能与未来教育发展学术讲座',
    time: '11-20 14:00-16:00',
    location: '主楼302报告厅',
    signinTime: '13:30-14:00',
    canSignin: false
  }
])

function goBack() {
  router.back()
}

function openQrcodeSignin() {
  showQrcodeModal.value = true
}

function openLocationSignin() {
  showLocationModal.value = true
}

function confirmLocationSignin() {
  showLocationModal.value = false
  doSignin(availableEvents.value[0])
}

function doSignin(event) {
  signedEvent.value = event
  signinTime.value = new Date().toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
  showSuccessModal.value = true
}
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

.signin-options {
  margin: 16px;
  padding: 24px;
  
  h2 {
    font-size: 18px;
    font-weight: bold;
    color: $text-primary;
    text-align: center;
    margin-bottom: 20px;
  }
  
  .options {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  
  .option-btn {
    width: 100%;
    
    &.outline {
      background: $white;
      border-color: $primary;
      color: $primary;
    }
    
    .el-icon {
      margin-right: 8px;
    }
  }
}

.available-events {
  margin: 16px;
  padding: 16px;
  
  h2 {
    font-size: 16px;
    font-weight: bold;
    color: $text-primary;
    margin-bottom: 16px;
  }
}

.event-item {
  border: 1px solid $border-color;
  border-radius: $radius;
  padding: 16px;
  margin-bottom: 12px;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  .event-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 8px;
    
    h3 {
      font-size: 15px;
      font-weight: bold;
      color: $text-primary;
      flex: 1;
    }
  }
  
  .event-info {
    display: flex;
    gap: 16px;
    font-size: 12px;
    color: $text-secondary;
    margin-bottom: 12px;
    
    span {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
  
  .event-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .signin-time {
      font-size: 12px;
      color: $text-muted;
    }
    
    .disabled-btn {
      font-size: 12px;
      padding: 4px 12px;
      background: $bg-color;
      color: $text-muted;
      border-radius: $radius-full;
    }
  }
}

.status-tag {
  padding: 2px 8px;
  border-radius: $radius-full;
  font-size: 12px;
  
  &.status-active {
    background: rgba(#16a34a, 0.1);
    color: #16a34a;
  }
  
  &.status-waiting {
    background: rgba(#eab308, 0.1);
    color: #ca8a04;
  }
}

.qrcode-content, .location-content {
  text-align: center;
  
  .camera-area, .map-area {
    height: 200px;
    background: $bg-color;
    border-radius: $radius;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    margin-bottom: 16px;
    color: $text-muted;
    
    p {
      margin-top: 8px;
      font-size: 14px;
    }
  }
  
  .tip {
    font-size: 14px;
    color: $text-secondary;
  }
}

.modal-actions {
  display: flex;
  gap: 12px;
  margin-top: 20px;
  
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
    margin-bottom: 8px;
  }
  
  .signin-time {
    color: $text-muted;
    margin-bottom: 20px;
  }
  
  .el-button {
    width: 100%;
  }
}
</style>

<template>
  <div class="profile-page page-container">
    <header class="header">
      <h1>个人中心</h1>
    </header>

    <div class="user-card">
      <div class="user-info">
        <el-avatar :size="64" class="avatar">
          <el-icon :size="28"><User /></el-icon>
        </el-avatar>
        <div class="info">
          <h2>{{ userInfo.name }}</h2>
          <p>{{ userInfo.college }} | {{ userInfo.major }} | {{ userInfo.className }}</p>
        </div>
      </div>
      <div class="stats">
        <div class="stat-item">
          <span class="value">12</span>
          <span class="label">已报名</span>
        </div>
        <div class="stat-item">
          <span class="value">8</span>
          <span class="label">已参与</span>
        </div>
        <div class="stat-item">
          <span class="value">24</span>
          <span class="label">获得学分</span>
        </div>
        <div class="stat-item">
          <span class="value">5</span>
          <span class="label">收藏活动</span>
        </div>
      </div>
    </div>

    <div class="tabs-card card">
      <div class="tabs">
        <button 
          v-for="tab in tabs" 
          :key="tab.value"
          class="tab-item"
          :class="{ active: activeTab === tab.value }"
          @click="activeTab = tab.value"
        >
          {{ tab.label }}
        </button>
      </div>
    </div>

    <div class="tab-content">
      <div v-show="activeTab === 'registrations'">
        <div class="filter-bar">
          <span 
            v-for="filter in statusFilters" 
            :key="filter.value"
            class="filter-item"
            :class="{ active: activeFilter === filter.value }"
            @click="activeFilter = filter.value"
          >
            {{ filter.label }}
          </span>
        </div>

        <div class="registration-list">
          <div v-for="item in registrations" :key="item.id" class="registration-item card">
            <div class="item-header">
              <h3>{{ item.title }}</h3>
              <span :class="['status-tag', `status-${item.status}`]">{{ item.statusText }}</span>
            </div>
            <div class="item-info">
              <span><el-icon><Calendar /></el-icon> {{ item.time }}</span>
              <span><el-icon><Location /></el-icon> {{ item.location }}</span>
            </div>
            <div class="item-footer">
              <span class="register-time">报名时间: {{ item.registerTime }}</span>
              <span v-if="item.status === 'pending'" class="cancel-btn">取消报名</span>
              <span v-else-if="item.status === 'approved'" class="signin-btn" @click="goToSignin">签到</span>
              <span v-else-if="item.status === 'signed'" class="credit-info">已获得{{ item.credit }}学分</span>
            </div>
          </div>
        </div>
      </div>

      <div v-show="activeTab === 'tickets'">
        <div class="ticket-list">
          <div v-for="ticket in tickets" :key="ticket.id" class="ticket-item card">
            <div class="ticket-header">
              <h3>{{ ticket.title }}</h3>
              <span :class="['status-tag', ticket.valid ? 'status-valid' : 'status-used']">
                {{ ticket.valid ? '有效' : '已使用' }}
              </span>
            </div>
            <div class="ticket-info">
              <span><el-icon><Calendar /></el-icon> {{ ticket.time }}</span>
              <span><el-icon><Location /></el-icon> {{ ticket.location }}</span>
            </div>
            <div class="qr-code">
              <el-icon :size="80"><Grid /></el-icon>
            </div>
            <div class="ticket-footer">
              <span>报名编号: {{ ticket.code }}</span>
              <span class="save-btn">保存凭证</span>
            </div>
          </div>
        </div>
      </div>

      <div v-show="activeTab === 'favorites'">
        <div class="favorite-list">
          <div v-for="item in favorites" :key="item.id" class="favorite-item card" @click="goToDetail(item.id)">
            <div class="item-image">
              <el-icon :size="32"><component :is="item.icon" /></el-icon>
            </div>
            <div class="item-content">
              <div class="item-meta">
                <span :class="['tag', `tag-${item.tagColor}`]">{{ item.type }}</span>
                <el-icon class="favorite-icon"><StarFilled /></el-icon>
              </div>
              <h3 class="line-clamp-2">{{ item.title }}</h3>
              <div class="item-info">
                <span><el-icon><Calendar /></el-icon> {{ item.time }}</span>
                <span><el-icon><Location /></el-icon> {{ item.location }}</span>
              </div>
              <div class="item-footer">
                <span class="quota">剩余名额: {{ item.remaining }}/{{ item.total }}</span>
                <span class="btn-primary">查看详情</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="logout-section">
      <el-button class="logout-btn" @click="handleLogout">退出登录</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { User, Calendar, Location, Grid, StarFilled, DataAnalysis, Headset } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const userInfo = computed(() => userStore.userInfo)

const tabs = [
  { label: '报名记录', value: 'registrations' },
  { label: '我的凭证', value: 'tickets' },
  { label: '我的收藏', value: 'favorites' }
]

const activeTab = ref('registrations')
const activeFilter = ref('all')

const statusFilters = [
  { label: '全部', value: 'all' },
  { label: '待审核', value: 'pending' },
  { label: '已通过', value: 'approved' },
  { label: '已取消', value: 'cancelled' },
  { label: '已签到', value: 'signed' }
]

const registrations = ref([
  {
    id: 1,
    title: '人工智能与未来教育发展学术讲座',
    time: '11-15 14:00',
    location: '主楼302',
    registerTime: '2024-11-12 10:30',
    status: 'pending',
    statusText: '待审核'
  },
  {
    id: 2,
    title: '校园志愿服务日 - 社区环境美化活动',
    time: '11-20 09:00',
    location: '校外社区',
    registerTime: '2024-11-10 15:45',
    status: 'approved',
    statusText: '已通过'
  },
  {
    id: 3,
    title: '校园音乐节 - 乐队演出与音乐工作坊',
    time: '11-05 18:00',
    location: '大学生活动中心',
    registerTime: '2024-11-05 17:45',
    status: 'signed',
    statusText: '已签到',
    credit: 2
  },
  {
    id: 4,
    title: '生物医学工程前沿技术与应用研讨会',
    time: '11-18 13:30',
    location: '科学馆报告厅',
    registerTime: '2024-11-16 09:20',
    status: 'cancelled',
    statusText: '已取消'
  }
])

const tickets = ref([
  {
    id: 1,
    title: '校园志愿服务日 - 社区环境美化活动',
    time: '11-20 09:00',
    location: '校外社区',
    code: 'EVT202411100023',
    valid: true
  },
  {
    id: 2,
    title: '校园音乐节 - 乐队演出与音乐工作坊',
    time: '11-05 18:00',
    location: '大学生活动中心',
    code: 'EVT202411010056',
    valid: false
  }
])

const favorites = ref([
  {
    id: 5,
    title: '生物医学工程前沿技术与应用研讨会',
    type: '学术讲座',
    tagColor: 'blue',
    time: '11-22 13:30',
    location: '科学馆报告厅',
    icon: DataAnalysis,
    remaining: 60,
    total: 100
  },
  {
    id: 4,
    title: '校园音乐节 - 乐队演出与音乐工作坊',
    type: '社团活动',
    tagColor: 'purple',
    time: '11-25 18:00',
    location: '大学生活动中心',
    icon: Headset,
    remaining: 120,
    total: 200
  }
])

function goToSignin() {
  router.push('/signin')
}

function goToDetail(id) {
  router.push(`/event/${id}`)
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  const tab = route.query.tab
  if (tab) {
    activeTab.value = tab
  }
})
</script>

<style lang="scss" scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 50;
  padding: 12px 16px;
  background: $white;
  box-shadow: $shadow-sm;
  text-align: center;
  
  h1 {
    font-size: 18px;
    font-weight: bold;
    color: $text-primary;
  }
}

.user-card {
  background: $primary;
  color: $white;
  padding: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  
  .avatar {
    background: rgba($white, 0.2);
  }
  
  .info {
    h2 {
      font-size: 20px;
      font-weight: bold;
      margin-bottom: 4px;
    }
    
    p {
      font-size: 13px;
      opacity: 0.8;
    }
  }
}

.stats {
  display: flex;
  justify-content: space-around;
}

.stat-item {
  text-align: center;
  
  .value {
    display: block;
    font-size: 20px;
    font-weight: bold;
  }
  
  .label {
    font-size: 12px;
    opacity: 0.8;
  }
}

.tabs-card {
  margin: -20px 16px 16px;
  position: relative;
  z-index: 10;
}

.tabs {
  display: flex;
  border-bottom: 1px solid $border-color;
}

.tab-item {
  flex: 1;
  padding: 12px;
  font-size: 14px;
  font-weight: 500;
  color: $text-secondary;
  background: transparent;
  border-bottom: 2px solid transparent;
  transition: $transition;
  
  &.active {
    color: $primary;
    border-bottom-color: $primary;
  }
}

.tab-content {
  padding: 0 16px;
}

.filter-bar {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding: 12px 0;
  margin-bottom: 12px;
}

.filter-item {
  flex-shrink: 0;
  padding: 6px 14px;
  background: $white;
  border: 1px solid $border-color;
  border-radius: $radius-full;
  font-size: 13px;
  color: $text-primary;
  transition: $transition;
  
  &.active {
    background: $primary;
    border-color: $primary;
    color: $white;
  }
}

.registration-list, .ticket-list, .favorite-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.registration-item, .ticket-item {
  padding: 16px;
  
  .item-header, .ticket-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 8px;
    
    h3 {
      font-size: 15px;
      font-weight: bold;
      color: $text-primary;
      flex: 1;
      margin-right: 8px;
    }
  }
  
  .item-info, .ticket-info {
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
  
  .item-footer, .ticket-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 12px;
    color: $text-muted;
  }
}

.status-tag {
  padding: 2px 8px;
  border-radius: $radius-full;
  font-size: 12px;
  
  &.status-pending {
    background: rgba(#eab308, 0.1);
    color: #ca8a04;
  }
  
  &.status-approved {
    background: rgba(#16a34a, 0.1);
    color: #16a34a;
  }
  
  &.status-signed {
    background: rgba($primary, 0.1);
    color: $primary;
  }
  
  &.status-cancelled {
    background: $bg-color;
    color: $text-muted;
  }
  
  &.status-valid {
    background: rgba(#16a34a, 0.1);
    color: #16a34a;
  }
  
  &.status-used {
    background: $bg-color;
    color: $text-muted;
  }
}

.cancel-btn {
  color: $text-secondary;
}

.signin-btn {
  background: $primary;
  color: $white;
  padding: 4px 12px;
  border-radius: $radius-full;
  font-size: 12px;
}

.credit-info {
  color: #16a34a;
}

.qr-code {
  display: flex;
  justify-content: center;
  padding: 16px;
  margin: 12px 0;
  background: $bg-color;
  border-radius: $radius;
  color: $text-muted;
}

.save-btn {
  color: $primary;
}

.favorite-item {
  display: flex;
  padding: 12px;
  
  .item-image {
    width: 96px;
    height: 96px;
    background: $bg-color;
    border-radius: $radius-sm;
    display: flex;
    align-items: center;
    justify-content: center;
    color: $text-muted;
    flex-shrink: 0;
  }
  
  .item-content {
    flex: 1;
    margin-left: 12px;
    display: flex;
    flex-direction: column;
  }
  
  .item-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 4px;
    
    .favorite-icon {
      color: #ef4444;
    }
  }
  
  h3 {
    font-size: 13px;
    font-weight: bold;
    color: $text-primary;
    margin-bottom: 4px;
    line-height: 1.4;
  }
  
  .item-info {
    display: flex;
    gap: 8px;
    font-size: 11px;
    color: $text-secondary;
    margin-bottom: 8px;
    
    span {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
  
  .item-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: auto;
    
    .quota {
      font-size: 11px;
      color: $text-muted;
    }
  }
}

.btn-primary {
  font-size: 12px;
  padding: 4px 12px;
}

.logout-section {
  padding: 32px 16px;
}

.logout-btn {
  width: 100%;
  background: transparent;
  border: 1px solid #ef4444;
  color: #ef4444;
  
  &:hover {
    background: rgba(#ef4444, 0.05);
  }
}
</style>

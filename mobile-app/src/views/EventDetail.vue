<template>
  <div class="detail-page page-container">
    <header class="header">
      <el-icon class="back-btn" @click="goBack"><ArrowLeft /></el-icon>
      <h1>活动详情</h1>
    </header>

    <div class="poster-section">
      <img :src="event.image" :alt="event.title" class="poster" />
      <div class="action-btns">
        <button class="action-btn" @click="handleShare">
          <el-icon><Share /></el-icon>
        </button>
        <button class="action-btn" @click="toggleFavorite">
          <el-icon :class="{ 'is-favorite': isFavorite }">
            <Star v-if="!isFavorite" />
            <StarFilled v-else />
          </el-icon>
        </button>
      </div>
    </div>

    <div class="content-section">
      <h2 class="title">{{ event.title }}</h2>
      
      <div class="meta-row">
        <span :class="['tag', `tag-${event.tagColor}`]">{{ event.type }}</span>
        <span class="organizer">{{ event.college }}</span>
      </div>

      <div class="info-grid">
        <div class="info-item">
          <el-icon><Calendar /></el-icon>
          <div>
            <p class="label">时间</p>
            <p class="value">{{ event.time }}</p>
          </div>
        </div>
        <div class="info-item">
          <el-icon><Location /></el-icon>
          <div>
            <p class="label">地点</p>
            <p class="value">{{ event.location }}</p>
          </div>
        </div>
      </div>

      <div class="progress-card">
        <div class="progress-header">
          <span><el-icon><User /></el-icon> 报名进度</span>
          <span class="progress-value">{{ event.registered }}/{{ event.total }}</span>
        </div>
        <el-progress 
          :percentage="progressPercent" 
          :stroke-width="8"
          :show-text="false"
          color="#1e40af"
        />
      </div>

      <div class="section">
        <h3>活动介绍</h3>
        <p class="description">{{ event.description }}</p>
      </div>

      <div class="section">
        <h3>活动流程</h3>
        <ul class="schedule-list">
          <li v-for="(item, index) in event.schedule" :key="index">
            <span class="step">{{ index + 1 }}</span>
            <span>{{ item }}</span>
          </li>
        </ul>
      </div>

      <div class="section">
        <h3>报名须知</h3>
        <ul class="notice-list">
          <li v-for="(item, index) in event.notice" :key="index">{{ item }}</li>
        </ul>
      </div>

      <div class="section">
        <h3>主讲人信息</h3>
        <div class="speaker-card">
          <el-avatar :size="48" class="speaker-avatar">
            <el-icon><User /></el-icon>
          </el-avatar>
          <div class="speaker-info">
            <h4>{{ event.speaker.name }}</h4>
            <p class="speaker-title">{{ event.speaker.title }}</p>
            <p class="speaker-desc">{{ event.speaker.desc }}</p>
          </div>
        </div>
      </div>
    </div>

    <div class="bottom-bar">
      <div class="deadline-info">
        <span>报名截止时间：</span>
        <span class="deadline">{{ event.deadline }}</span>
      </div>
      <el-button 
        type="primary" 
        size="large" 
        class="register-btn"
        :disabled="!canRegister"
        @click="goToRegister"
      >
        {{ registerBtnText }}
      </el-button>
    </div>

    <el-dialog v-model="showShareModal" title="分享活动" width="100%" class="share-modal">
      <div class="share-options">
        <div class="share-item" @click="shareToWechat">
          <div class="share-icon wechat">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <span>微信</span>
        </div>
        <div class="share-item" @click="shareToQQ">
          <div class="share-icon qq">
            <el-icon><ChatLineRound /></el-icon>
          </div>
          <span>QQ</span>
        </div>
        <div class="share-item" @click="copyLink">
          <div class="share-icon link">
            <el-icon><Link /></el-icon>
          </div>
          <span>复制链接</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  ArrowLeft, Share, Star, StarFilled, Calendar, Location, User, 
  ChatDotRound, ChatLineRound, Link 
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const isFavorite = ref(false)
const showShareModal = ref(false)

const event = ref({
  id: 1,
  title: '人工智能与未来教育发展学术讲座',
  type: '学术讲座',
  tagColor: 'blue',
  college: '计算机学院',
  time: '2024-11-15 14:00-16:00',
  location: '主楼302报告厅',
  image: 'https://p11-flow-imagex-sign.byteimg.com/tos-cn-i-a9rns2rl98/rc/pc/super_tool/715871161cd94c6fab196949cc21cece~tplv-a9rns2rl98-image.image',
  registered: 55,
  total: 100,
  deadline: '2024-11-14 23:59',
  description: '本次讲座将邀请人工智能领域知名专家，探讨AI技术如何改变未来教育模式。讲座内容包括：AI辅助教学系统的发展现状、个性化学习路径的构建、教育大数据分析与应用等热点话题。通过案例分析和互动讨论，帮助师生了解AI技术在教育领域的最新应用和发展趋势。',
  schedule: [
    '13:30-14:00 签到入场',
    '14:00-14:10 主持人介绍',
    '14:10-15:30 专家讲座',
    '15:30-16:00 问答互动'
  ],
  notice: [
    '请提前15分钟到场，凭报名凭证入场',
    '讲座过程中请保持安静，将手机调至静音模式',
    '可携带笔记本记录，讲座结束后将提供电子资料',
    '本次活动可获得2个第二课堂学分'
  ],
  speaker: {
    name: '李教授',
    title: '人工智能研究所 所长',
    desc: '专注于AI教育应用研究20年，发表论文100余篇，主持国家级科研项目多项。'
  }
})

const progressPercent = computed(() => {
  return Math.round((event.value.registered / event.value.total) * 100)
})

const canRegister = computed(() => {
  return event.value.registered < event.value.total
})

const registerBtnText = computed(() => {
  if (event.value.registered >= event.value.total) {
    return '名额已满'
  }
  return '立即报名'
})

function goBack() {
  router.back()
}

function goToRegister() {
  router.push(`/register/${event.value.id}`)
}

function handleShare() {
  showShareModal.value = true
}

function toggleFavorite() {
  isFavorite.value = !isFavorite.value
  ElMessage.success(isFavorite.value ? '收藏成功' : '已取消收藏')
}

function shareToWechat() {
  ElMessage.info('请打开微信分享')
  showShareModal.value = false
}

function shareToQQ() {
  ElMessage.info('请打开QQ分享')
  showShareModal.value = false
}

function copyLink() {
  navigator.clipboard.writeText(window.location.href)
  ElMessage.success('链接已复制')
  showShareModal.value = false
}
</script>

<style lang="scss" scoped>
.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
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

.poster-section {
  position: relative;
  margin-top: 48px;
  
  .poster {
    width: 100%;
    height: 224px;
    object-fit: cover;
  }
  
  .action-btns {
    position: absolute;
    top: 16px;
    right: 16px;
    display: flex;
    gap: 8px;
  }
  
  .action-btn {
    width: 36px;
    height: 36px;
    background: rgba($white, 0.8);
    backdrop-filter: blur(4px);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: $text-secondary;
    transition: $transition;
    
    .is-favorite {
      color: #ef4444;
    }
  }
}

.content-section {
  padding: 16px;
  
  .title {
    font-size: 20px;
    font-weight: bold;
    color: $text-primary;
    margin-bottom: 12px;
    line-height: 1.4;
  }
  
  .meta-row {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 16px;
    
    .organizer {
      font-size: 12px;
      color: $text-muted;
    }
  }
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .el-icon {
    color: $text-secondary;
    font-size: 18px;
  }
  
  .label {
    font-size: 12px;
    color: $text-muted;
  }
  
  .value {
    font-size: 14px;
    color: $text-primary;
  }
}

.progress-card {
  background: rgba($primary, 0.05);
  border-radius: $radius;
  padding: 12px;
  margin-bottom: 16px;
  
  .progress-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    font-size: 14px;
    color: $text-primary;
    
    .el-icon {
      margin-right: 4px;
    }
    
    .progress-value {
      font-weight: 600;
      color: $primary;
    }
  }
}

.section {
  border-top: 1px solid $border-color;
  padding-top: 16px;
  margin-bottom: 16px;
  
  h3 {
    font-size: 15px;
    font-weight: bold;
    color: $text-primary;
    margin-bottom: 12px;
  }
  
  .description {
    font-size: 14px;
    color: $text-secondary;
    line-height: 1.6;
  }
}

.schedule-list {
  li {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    font-size: 14px;
    color: $text-secondary;
    
    .step {
      width: 20px;
      height: 20px;
      background: $primary;
      color: $white;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 12px;
      flex-shrink: 0;
    }
  }
}

.notice-list {
  padding-left: 20px;
  
  li {
    list-style: disc;
    margin-bottom: 8px;
    font-size: 14px;
    color: $text-secondary;
    line-height: 1.5;
  }
}

.speaker-card {
  display: flex;
  gap: 12px;
  
  .speaker-avatar {
    background: $bg-color;
    color: $text-muted;
    flex-shrink: 0;
  }
  
  .speaker-info {
    h4 {
      font-size: 14px;
      font-weight: bold;
      color: $text-primary;
      margin-bottom: 4px;
    }
    
    .speaker-title {
      font-size: 12px;
      color: $text-muted;
      margin-bottom: 4px;
    }
    
    .speaker-desc {
      font-size: 12px;
      color: $text-secondary;
      line-height: 1.5;
    }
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
  
  .deadline-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    font-size: 14px;
    
    .deadline {
      font-weight: 500;
      color: $text-primary;
    }
  }
  
  .register-btn {
    width: 100%;
    background: $primary;
    border-color: $primary;
    
    &:hover {
      background: darken($primary, 10%);
    }
    
    &:disabled {
      background: #d1d5db;
      border-color: #d1d5db;
    }
  }
}

.share-options {
  display: flex;
  justify-content: space-around;
  padding: 16px 0;
}

.share-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  
  .share-icon {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: $white;
    font-size: 24px;
    
    &.wechat {
      background: #07c160;
    }
    
    &.qq {
      background: #12b7f5;
    }
    
    &.link {
      background: #374151;
    }
  }
  
  span {
    font-size: 12px;
    color: $text-primary;
  }
}
</style>

<template>
  <div class="home-page page-container">
    <header class="header">
      <div class="header-left">
        <img 
          src="https://p9-flow-imagex-sign.byteimg.com/tos-cn-i-a9rns2rl98/rc/pc/super_tool/451b467934614da5b112450481618483~tplv-a9rns2rl98-image.image" 
          alt="Logo" 
          class="logo" 
        />
        <span class="title">活动报名</span>
      </div>
      <div class="header-right">
        <router-link to="/messages" class="bell-icon">
          <el-icon :size="22"><Bell /></el-icon>
          <span class="badge">3</span>
        </router-link>
        <router-link to="/profile">
          <el-avatar :size="32" class="avatar">
            <el-icon><User /></el-icon>
          </el-avatar>
        </router-link>
      </div>
    </header>

    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索活动"
        :prefix-icon="Search"
        clearable
      />
    </div>

    <section class="category-section">
      <div class="section-header">
        <h2>活动分类</h2>
        <router-link to="/events" class="more-link">查看全部</router-link>
      </div>
      <div class="category-list scrollbar-hide">
        <span 
          v-for="cat in categories" 
          :key="cat.value"
          class="category-item"
          :class="{ active: activeCategory === cat.value }"
          @click="activeCategory = cat.value"
        >
          {{ cat.label }}
        </span>
      </div>
    </section>

    <section class="hot-section">
      <div class="section-header">
        <h2>热门活动</h2>
        <router-link to="/events?type=hot" class="more-link">更多</router-link>
      </div>
      <div class="event-grid">
        <div 
          v-for="event in hotEvents" 
          :key="event.id" 
          class="event-card card"
          @click="goToDetail(event.id)"
        >
          <img :src="event.image" :alt="event.title" class="event-image" loading="lazy" />
          <div class="event-content">
            <div class="event-meta">
              <span :class="['tag', `tag-${event.tagColor}`]">{{ event.type }}</span>
              <span class="college">{{ event.college }}</span>
            </div>
            <h3 class="event-title line-clamp-2">{{ event.title }}</h3>
            <div class="event-info">
              <span><el-icon><Calendar /></el-icon> {{ event.time }}</span>
              <span><el-icon><Location /></el-icon> {{ event.location }}</span>
            </div>
            <div class="event-footer">
              <span class="quota">剩余名额: {{ event.remaining }}/{{ event.total }}</span>
              <span 
                v-if="event.remaining > 0" 
                class="btn-primary"
                @click.stop="goToRegister(event.id)"
              >
                立即报名
              </span>
              <span v-else class="btn-disabled">名额已满</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="latest-section">
      <div class="section-header">
        <h2>最新活动</h2>
        <router-link to="/events?type=new" class="more-link">更多</router-link>
      </div>
      <div class="event-list">
        <div 
          v-for="event in latestEvents" 
          :key="event.id" 
          class="event-item card"
          @click="goToDetail(event.id)"
        >
          <img v-if="event.image" :src="event.image" :alt="event.title" class="item-image" loading="lazy" />
          <div v-else class="item-image placeholder">
            <el-icon :size="32"><component :is="event.icon" /></el-icon>
          </div>
          <div class="item-content">
            <div class="item-meta">
              <span :class="['tag', `tag-${event.tagColor}`]">{{ event.type }}</span>
              <span class="date">{{ event.publishDate }}</span>
            </div>
            <h3 class="item-title line-clamp-2">{{ event.title }}</h3>
            <div class="item-info">
              <span><el-icon><Calendar /></el-icon> {{ event.time }}</span>
              <span><el-icon><Location /></el-icon> {{ event.location }}</span>
            </div>
            <div class="item-footer">
              <span class="quota">剩余名额: {{ event.remaining }}/{{ event.total }}</span>
              <span v-if="event.remaining > 0" class="btn-primary" @click.stop="goToRegister(event.id)">报名</span>
              <span v-else class="btn-disabled">名额已满</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, User, Search, Calendar, Location, Headset, DataAnalysis } from '@element-plus/icons-vue'

const router = useRouter()
const searchKeyword = ref('')
const activeCategory = ref('all')

const categories = ref([
  { label: '全部', value: 'all' },
  { label: '学术讲座', value: 'academic' },
  { label: '文体活动', value: 'sports' },
  { label: '志愿活动', value: 'volunteer' },
  { label: '社团活动', value: 'club' }
])

const hotEvents = ref([
  {
    id: 1,
    title: '人工智能与未来教育发展学术讲座',
    type: '学术讲座',
    tagColor: 'blue',
    college: '计算机学院',
    time: '11-15 14:00',
    location: '主楼302',
    image: 'https://p11-flow-imagex-sign.byteimg.com/tos-cn-i-a9rns2rl98/rc/pc/super_tool/715871161cd94c6fab196949cc21cece~tplv-a9rns2rl98-image.image',
    remaining: 45,
    total: 100
  },
  {
    id: 2,
    title: '校园篮球联赛 - 决赛阶段',
    type: '文体活动',
    tagColor: 'orange',
    college: '体育学院',
    time: '11-18 15:30',
    location: '体育馆',
    image: 'https://p26-flow-imagex-sign.byteimg.com/tos-cn-i-a9rns2rl98/rc/pc/super_tool/59e13b683fc94caca73abb50dc6cf15e~tplv-a9rns2rl98-image.image',
    remaining: 0,
    total: 200
  }
])

const latestEvents = ref([
  {
    id: 3,
    title: '校园志愿服务日 - 社区环境美化活动',
    type: '志愿活动',
    tagColor: 'green',
    time: '11-20 09:00',
    location: '校外社区',
    image: 'https://p9-flow-imagex-sign.byteimg.com/tos-cn-i-a9rns2rl98/rc/pc/super_tool/bed51d26b7844c228403d8095c20c793~tplv-a9rns2rl98-image.image',
    publishDate: '11-10发布',
    remaining: 30,
    total: 50
  },
  {
    id: 4,
    title: '校园音乐节 - 乐队演出与音乐工作坊',
    type: '社团活动',
    tagColor: 'purple',
    time: '11-25 18:00',
    location: '大学生活动中心',
    icon: Headset,
    publishDate: '11-09发布',
    remaining: 120,
    total: 200
  },
  {
    id: 5,
    title: '生物医学工程前沿技术与应用研讨会',
    type: '学术讲座',
    tagColor: 'blue',
    time: '11-22 13:30',
    location: '科学馆报告厅',
    icon: DataAnalysis,
    publishDate: '11-08发布',
    remaining: 60,
    total: 100
  }
])

function goToDetail(id) {
  router.push(`/event/${id}`)
}

function goToRegister(id) {
  router.push(`/register/${id}`)
}
</script>

<style lang="scss" scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 50;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: $white;
  box-shadow: $shadow-sm;
}

.header-left {
  display: flex;
  align-items: center;
  
  .logo {
    width: 32px;
    height: 32px;
  }
  
  .title {
    margin-left: 8px;
    font-size: 18px;
    font-weight: bold;
    color: $primary;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.bell-icon {
  position: relative;
  color: $text-secondary;
  
  .badge {
    position: absolute;
    top: -4px;
    right: -4px;
    width: 16px;
    height: 16px;
    background: #ef4444;
    color: $white;
    font-size: 10px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

.avatar {
  background: $primary;
  color: $white;
}

.search-bar {
  padding: 12px 16px;
  
  :deep(.el-input__wrapper) {
    border-radius: $radius-full;
    background: $white;
    box-shadow: $shadow-sm;
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  
  h2 {
    font-size: 16px;
    font-weight: bold;
    color: $text-primary;
  }
  
  .more-link {
    font-size: 12px;
    color: $primary;
  }
}

.category-section {
  padding: 0 16px 16px;
}

.category-list {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.category-item {
  flex-shrink: 0;
  padding: 8px 16px;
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

.hot-section {
  padding: 0 16px 16px;
}

.event-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.event-card {
  .event-image {
    width: 100%;
    height: 120px;
    object-fit: cover;
  }
  
  .event-content {
    padding: 12px;
  }
  
  .event-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    
    .college {
      font-size: 11px;
      color: $text-muted;
    }
  }
  
  .event-title {
    font-size: 14px;
    font-weight: bold;
    color: $text-primary;
    margin-bottom: 8px;
    line-height: 1.4;
  }
  
  .event-info {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 8px;
    font-size: 11px;
    color: $text-secondary;
    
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

.btn-disabled {
  font-size: 12px;
  padding: 4px 12px;
  background: #e5e7eb;
  color: $text-muted;
  border-radius: $radius-full;
}

.latest-section {
  padding: 0 16px 16px;
}

.event-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.event-item {
  display: flex;
  padding: 12px;
  
  .item-image {
    width: 96px;
    height: 96px;
    border-radius: $radius-sm;
    object-fit: cover;
    flex-shrink: 0;
    
    &.placeholder {
      background: $bg-color;
      display: flex;
      align-items: center;
      justify-content: center;
      color: $text-muted;
    }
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
    
    .date {
      font-size: 11px;
      color: $text-muted;
    }
  }
  
  .item-title {
    font-size: 13px;
    font-weight: bold;
    color: $text-primary;
    margin-bottom: 4px;
    line-height: 1.4;
  }
  
  .item-info {
    display: flex;
    gap: 8px;
    margin-bottom: 8px;
    font-size: 11px;
    color: $text-secondary;
    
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
</style>

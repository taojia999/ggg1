<template>
  <div class="events-page page-container">
    <header class="header">
      <h1>活动列表</h1>
    </header>

    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索活动"
        :prefix-icon="Search"
        clearable
      />
    </div>

    <div class="filter-card card">
      <div class="filter-group">
        <h3>活动类型</h3>
        <div class="filter-list scrollbar-hide">
          <span 
            v-for="type in typeFilters" 
            :key="type.value"
            class="filter-item"
            :class="{ active: filters.type === type.value }"
            @click="filters.type = type.value"
          >
            {{ type.label }}
          </span>
        </div>
      </div>

      <div class="filter-group">
        <h3>举办学院</h3>
        <div class="filter-list scrollbar-hide">
          <span 
            v-for="college in collegeFilters" 
            :key="college.value"
            class="filter-item"
            :class="{ active: filters.college === college.value }"
            @click="filters.college = college.value"
          >
            {{ college.label }}
          </span>
        </div>
      </div>

      <div class="filter-group">
        <h3>报名状态</h3>
        <div class="filter-list scrollbar-hide">
          <span 
            v-for="status in statusFilters" 
            :key="status.value"
            class="filter-item"
            :class="{ active: filters.status === status.value }"
            @click="filters.status = status.value"
          >
            {{ status.label }}
          </span>
        </div>
      </div>
    </div>

    <div class="list-header">
      <h2>活动列表</h2>
      <div class="sort-select">
        <span>排序:</span>
        <select v-model="sortBy">
          <option value="time">最新发布</option>
          <option value="hot">最热</option>
          <option value="deadline">即将截止</option>
        </select>
      </div>
    </div>

    <div class="event-list">
      <div 
        v-for="event in events" 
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
            <span class="college">{{ event.college }}</span>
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

    <div class="load-more">
      <button class="btn-outline" @click="loadMore">加载更多</button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Calendar, Location, Headset, DataAnalysis, Brush } from '@element-plus/icons-vue'

const router = useRouter()
const searchKeyword = ref('')
const sortBy = ref('time')

const filters = reactive({
  type: 'all',
  college: 'all',
  status: 'all'
})

const typeFilters = [
  { label: '全部', value: 'all' },
  { label: '学术讲座', value: 'academic' },
  { label: '文体活动', value: 'sports' },
  { label: '志愿活动', value: 'volunteer' },
  { label: '社团活动', value: 'club' }
]

const collegeFilters = [
  { label: '全部', value: 'all' },
  { label: '计算机学院', value: 'computer' },
  { label: '体育学院', value: 'sports' },
  { label: '理学院', value: 'science' },
  { label: '人文学院', value: 'humanities' }
]

const statusFilters = [
  { label: '全部', value: 'all' },
  { label: '可报名', value: 'available' },
  { label: '已截止', value: 'closed' },
  { label: '名额已满', value: 'full' }
]

const events = ref([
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
  },
  {
    id: 3,
    title: '校园志愿服务日 - 社区环境美化活动',
    type: '志愿活动',
    tagColor: 'green',
    college: '校团委',
    time: '11-20 09:00',
    location: '校外社区',
    image: 'https://p9-flow-imagex-sign.byteimg.com/tos-cn-i-a9rns2rl98/rc/pc/super_tool/bed51d26b7844c228403d8095c20c793~tplv-a9rns2rl98-image.image',
    remaining: 30,
    total: 50
  },
  {
    id: 4,
    title: '校园音乐节 - 乐队演出与音乐工作坊',
    type: '社团活动',
    tagColor: 'purple',
    college: '学生会',
    time: '11-25 18:00',
    location: '大学生活动中心',
    icon: Headset,
    remaining: 120,
    total: 200
  },
  {
    id: 5,
    title: '生物医学工程前沿技术与应用研讨会',
    type: '学术讲座',
    tagColor: 'blue',
    college: '理学院',
    time: '11-22 13:30',
    location: '科学馆报告厅',
    icon: DataAnalysis,
    remaining: 60,
    total: 100
  },
  {
    id: 6,
    title: '传统文化艺术节 - 书法绘画作品展',
    type: '社团活动',
    tagColor: 'purple',
    college: '人文学院',
    time: '11-28 10:00',
    location: '图书馆展览厅',
    icon: Brush,
    remaining: 80,
    total: 150
  }
])

function goToDetail(id) {
  router.push(`/event/${id}`)
}

function goToRegister(id) {
  router.push(`/register/${id}`)
}

function loadMore() {
  console.log('加载更多...')
}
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

.search-bar {
  padding: 12px 16px;
  
  :deep(.el-input__wrapper) {
    border-radius: $radius-full;
    background: $white;
    box-shadow: $shadow-sm;
  }
}

.filter-card {
  margin: 0 16px 16px;
  padding: 16px;
}

.filter-group {
  margin-bottom: 16px;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  h3 {
    font-size: 13px;
    font-weight: 500;
    color: $text-primary;
    margin-bottom: 8px;
  }
}

.filter-list {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 4px;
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

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 16px;
  margin-bottom: 12px;
  
  h2 {
    font-size: 16px;
    font-weight: bold;
    color: $text-primary;
  }
  
  .sort-select {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: $text-secondary;
    
    select {
      background: transparent;
      color: $primary;
      font-size: 13px;
    }
  }
}

.event-list {
  padding: 0 16px;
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
    
    .college {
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

.load-more {
  padding: 24px 16px;
  text-align: center;
}
</style>

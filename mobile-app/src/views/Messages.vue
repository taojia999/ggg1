<template>
  <div class="messages-page page-container">
    <header class="header">
      <h1>消息中心</h1>
      <span class="mark-read" @click="markAllRead">全部已读</span>
    </header>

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

    <div class="message-list">
      <div v-for="group in groupedMessages" :key="group.date" class="message-group">
        <h3 class="group-title">{{ group.date }}</h3>
        <div 
          v-for="msg in group.messages" 
          :key="msg.id" 
          class="message-item card"
          @click="readMessage(msg)"
        >
          <div class="message-icon" :class="`icon-${msg.iconType}`">
            <el-icon><component :is="msg.icon" /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-header">
              <h4>{{ msg.title }}</h4>
              <span class="time">{{ msg.time }}</span>
            </div>
            <p class="message-text">{{ msg.content }}</p>
            <div class="message-footer">
              <span :class="['tag', `tag-${msg.tagColor}`]">{{ msg.tag }}</span>
              <span v-if="!msg.read" class="unread-dot"></span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  CircleCheck, Bell, Clock, Trophy, CircleClose, InfoFilled 
} from '@element-plus/icons-vue'

const tabs = [
  { label: '全部', value: 'all' },
  { label: '活动通知', value: 'activity' },
  { label: '系统消息', value: 'system' }
]

const activeTab = ref('all')

const messages = ref([
  {
    id: 1,
    title: '报名审核通过',
    content: '您报名的"校园志愿服务日 - 社区环境美化活动"已通过审核，请按时参加。',
    time: '10:30',
    date: '今天',
    icon: CircleCheck,
    iconType: 'green',
    tag: '活动通知',
    tagColor: 'blue',
    read: false,
    type: 'activity'
  },
  {
    id: 2,
    title: '活动提醒',
    content: '"人工智能与未来教育发展学术讲座"将于明天14:00开始，请提前15分钟到场签到。',
    time: '09:15',
    date: '今天',
    icon: Bell,
    iconType: 'blue',
    tag: '活动通知',
    tagColor: 'blue',
    read: false,
    type: 'activity'
  },
  {
    id: 3,
    title: '活动时间变更',
    content: '您报名的"生物医学工程前沿技术与应用研讨会"时间变更为11月22日13:30，请知悉。',
    time: '昨天 16:45',
    date: '昨天',
    icon: Clock,
    iconType: 'yellow',
    tag: '活动通知',
    tagColor: 'blue',
    read: true,
    type: 'activity'
  },
  {
    id: 4,
    title: '学分发放',
    content: '您参与的"校园音乐节 - 乐队演出与音乐工作坊"已发放2个第二课堂学分，请注意查收。',
    time: '昨天 14:20',
    date: '昨天',
    icon: Trophy,
    iconType: 'purple',
    tag: '系统消息',
    tagColor: 'purple',
    read: true,
    type: 'system'
  },
  {
    id: 5,
    title: '报名审核驳回',
    content: '您报名的"校园篮球联赛 - 决赛阶段"未通过审核，原因：名额已满，您已被加入候补名单。',
    time: '11-16',
    date: '更早',
    icon: CircleClose,
    iconType: 'red',
    tag: '活动通知',
    tagColor: 'blue',
    read: true,
    type: 'activity'
  },
  {
    id: 6,
    title: '系统公告',
    content: '系统将于11月12日凌晨2:00-4:00进行维护升级，期间可能影响部分功能使用，请提前做好准备。',
    time: '11-10',
    date: '更早',
    icon: InfoFilled,
    iconType: 'blue',
    tag: '系统消息',
    tagColor: 'purple',
    read: true,
    type: 'system'
  }
])

const groupedMessages = computed(() => {
  let filtered = messages.value
  if (activeTab.value !== 'all') {
    filtered = messages.value.filter(m => m.type === activeTab.value)
  }
  
  const groups = {}
  filtered.forEach(msg => {
    if (!groups[msg.date]) {
      groups[msg.date] = []
    }
    groups[msg.date].push(msg)
  })
  
  return Object.entries(groups).map(([date, msgs]) => ({
    date,
    messages: msgs
  }))
})

function markAllRead() {
  messages.value.forEach(msg => {
    msg.read = true
  })
  ElMessage.success('已将全部消息标记为已读')
}

function readMessage(msg) {
  msg.read = true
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
  
  h1 {
    flex: 1;
    text-align: center;
    font-size: 18px;
    font-weight: bold;
    color: $text-primary;
  }
  
  .mark-read {
    font-size: 13px;
    color: $primary;
  }
}

.tabs {
  display: flex;
  background: $white;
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

.message-list {
  padding: 16px;
}

.group-title {
  font-size: 12px;
  color: $text-muted;
  margin-bottom: 12px;
}

.message-item {
  display: flex;
  padding: 16px;
  margin-bottom: 12px;
}

.message-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
  
  &.icon-green {
    background: rgba(#16a34a, 0.1);
    color: #16a34a;
  }
  
  &.icon-blue {
    background: rgba($primary, 0.1);
    color: $primary;
  }
  
  &.icon-yellow {
    background: rgba(#eab308, 0.1);
    color: #ca8a04;
  }
  
  &.icon-purple {
    background: rgba(#9333ea, 0.1);
    color: #9333ea;
  }
  
  &.icon-red {
    background: rgba(#ef4444, 0.1);
    color: #ef4444;
  }
}

.message-content {
  flex: 1;
  
  .message-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 4px;
    
    h4 {
      font-size: 14px;
      font-weight: bold;
      color: $text-primary;
    }
    
    .time {
      font-size: 12px;
      color: $text-muted;
    }
  }
  
  .message-text {
    font-size: 13px;
    color: $text-secondary;
    line-height: 1.5;
    margin-bottom: 8px;
  }
  
  .message-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.unread-dot {
  width: 8px;
  height: 8px;
  background: #ef4444;
  border-radius: 50%;
}
</style>

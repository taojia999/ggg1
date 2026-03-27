<template>
  <div class="layout">
    <router-view />
    <nav v-if="$route.meta.showTabBar" class="tab-bar">
      <router-link 
        v-for="item in tabItems" 
        :key="item.path" 
        :to="item.path"
        class="tab-item"
        :class="{ active: $route.path === item.path }"
      >
        <el-icon :size="22">
          <component :is="item.icon" />
        </el-icon>
        <span>{{ item.name }}</span>
      </router-link>
    </nav>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { HomeFilled, Grid, Promotion, Bell, User } from '@element-plus/icons-vue'

const tabItems = ref([
  { name: '首页', path: '/home', icon: HomeFilled },
  { name: '活动', path: '/events', icon: Grid },
  { name: '签到', path: '/signin', icon: Promotion },
  { name: '消息', path: '/messages', icon: Bell },
  { name: '我的', path: '/profile', icon: User }
])
</script>

<style lang="scss" scoped>
.layout {
  min-height: 100vh;
  background-color: $bg-color;
}

.tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: $white;
  border-top: 1px solid $border-color;
  display: flex;
  justify-content: space-around;
  align-items: center;
  z-index: 100;
  padding-bottom: env(safe-area-inset-bottom);
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 16px;
  color: $text-secondary;
  transition: $transition;
  
  span {
    font-size: 12px;
    margin-top: 4px;
  }
  
  &.active {
    color: $primary;
  }
}
</style>

<template>
  <div class="messages">
    <el-card class="toolbar-card" shadow="hover">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-button type="primary" @click="sendNotification">
            <el-icon><Bell /></el-icon>
            发送通知
          </el-button>
          <el-button @click="markAllRead">全部标为已读</el-button>
        </div>
        <div class="toolbar-right">
          <el-radio-group v-model="filterType" size="small">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="unread">未读</el-radio-button>
            <el-radio-button label="read">已读</el-radio-button>
          </el-radio-group>
        </div>
      </div>
    </el-card>

    <el-card class="list-card" shadow="hover">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="系统通知" name="system">
          <div class="message-list">
            <div v-for="msg in systemMessages" :key="msg.id" class="message-item" :class="{ unread: !msg.read }">
              <div class="message-icon">
                <el-icon :size="24"><Bell /></el-icon>
              </div>
              <div class="message-content">
                <div class="message-title">{{ msg.title }}</div>
                <div class="message-desc">{{ msg.content }}</div>
                <div class="message-time">{{ msg.time }}</div>
              </div>
              <div class="message-actions">
                <el-button type="primary" link size="small" @click="viewMessage(msg)">查看</el-button>
                <el-button type="danger" link size="small" @click="deleteMessage(msg)">删除</el-button>
              </div>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="报名提醒" name="registration">
          <div class="message-list">
            <div v-for="msg in registrationMessages" :key="msg.id" class="message-item" :class="{ unread: !msg.read }">
              <div class="message-icon success">
                <el-icon :size="24"><Checked /></el-icon>
              </div>
              <div class="message-content">
                <div class="message-title">{{ msg.title }}</div>
                <div class="message-desc">{{ msg.content }}</div>
                <div class="message-time">{{ msg.time }}</div>
              </div>
              <div class="message-actions">
                <el-button type="primary" link size="small">查看</el-button>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="sendDialogVisible" title="发送通知" width="500px">
      <el-form :model="sendForm" label-width="80px">
        <el-form-item label="通知类型">
          <el-select v-model="sendForm.type" style="width: 100%">
            <el-option label="系统通知" value="system" />
            <el-option label="活动通知" value="event" />
          </el-select>
        </el-form-item>
        <el-form-item label="接收对象">
          <el-select v-model="sendForm.target" style="width: 100%">
            <el-option label="全部用户" value="all" />
            <el-option label="学生" value="student" />
            <el-option label="教师" value="teacher" />
          </el-select>
        </el-form-item>
        <el-form-item label="通知标题">
          <el-input v-model="sendForm.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知内容">
          <el-input v-model="sendForm.content" type="textarea" :rows="4" placeholder="请输入通知内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sendDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSend">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const filterType = ref('all')
const activeTab = ref('system')
const sendDialogVisible = ref(false)

const sendForm = reactive({ type: 'system', target: 'all', title: '', content: '' })

const systemMessages = ref([
  { id: 1, title: '系统维护通知', content: '系统将于今晚22:00-24:00进行维护升级，届时系统将暂停服务。', time: '2026-03-10 15:30', read: false },
  { id: 2, title: '新功能上线', content: '活动签到功能已上线，支持现场扫码签到。', time: '2026-03-09 10:00', read: true },
  { id: 3, title: '安全提醒', content: '请定期修改密码，确保账号安全。', time: '2026-03-08 09:00', read: true }
])

const registrationMessages = ref([
  { id: 1, title: '报名审核通过', content: '您报名的"Python编程讲座"已审核通过。', time: '2026-03-10 14:30', read: false },
  { id: 2, title: '活动即将开始', content: '您报名的"校园马拉松"将于明天07:00开始。', time: '2026-03-10 10:00', read: false }
])

function sendNotification() { sendDialogVisible.value = true }
function markAllRead() { ElMessage.success('已全部标为已读') }
function viewMessage(msg) { msg.read = true; ElMessage.info(`查看: ${msg.title}`) }
function deleteMessage(msg) { ElMessage.success('已删除') }
function confirmSend() {
  if (!sendForm.title || !sendForm.content) {
    ElMessage.warning('请填写完整信息')
    return
  }
  ElMessage.success('通知发送成功')
  sendDialogVisible.value = false
}
</script>

<style lang="scss" scoped>
.messages {
  .toolbar-card { margin-bottom: 16px; }
  .toolbar { display: flex; justify-content: space-between; align-items: center; }
  .message-list {
    .message-item {
      display: flex; align-items: flex-start; padding: 16px; border-bottom: 1px solid #ebeef5; transition: background 0.3s;
      &:hover { background: #f5f7fa; }
      &.unread { background: #ecf5ff; }
      .message-icon {
        width: 48px; height: 48px; border-radius: 50%; background: #e6a23c; color: #fff; display: flex; align-items: center; justify-content: center; margin-right: 16px;
        &.success { background: #67c23a; }
      }
      .message-content { flex: 1;
        .message-title { font-weight: 600; margin-bottom: 8px; }
        .message-desc { color: #606266; font-size: 14px; margin-bottom: 8px; }
        .message-time { color: #909399; font-size: 12px; }
      }
      .message-actions { display: flex; gap: 8px; }
    }
  }
}
</style>

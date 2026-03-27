<template>
  <div class="settings">
    <el-row :gutter="20">
      <el-col :xs="24" :lg="6">
        <el-card class="menu-card" shadow="hover">
          <el-menu :default-active="activeMenu" @select="handleMenuSelect">
            <el-menu-item index="basic">
              <el-icon><User /></el-icon>
              <span>基本设置</span>
            </el-menu-item>
            <el-menu-item index="security">
              <el-icon><Lock /></el-icon>
              <span>安全设置</span>
            </el-menu-item>
            <el-menu-item index="notification">
              <el-icon><Bell /></el-icon>
              <span>通知设置</span>
            </el-menu-item>
            <el-menu-item index="system">
              <el-icon><Setting /></el-icon>
              <span>系统配置</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="18">
        <el-card class="content-card" shadow="hover">
          <template v-if="activeMenu === 'basic'">
            <div class="section-title">基本设置</div>
            <el-form :model="basicForm" label-width="100px" style="max-width: 500px">
              <el-form-item label="头像">
                <el-upload class="avatar-uploader" action="#" :show-file-list="false">
                  <el-avatar :size="80" class="avatar">Admin</el-avatar>
                </el-upload>
              </el-form-item>
              <el-form-item label="用户名">
                <el-input v-model="basicForm.username" />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="basicForm.nickname" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="basicForm.email" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="basicForm.phone" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveBasic">保存修改</el-button>
              </el-form-item>
            </el-form>
          </template>

          <template v-if="activeMenu === 'security'">
            <div class="section-title">安全设置</div>
            <el-form :model="securityForm" label-width="100px" style="max-width: 500px">
              <el-form-item label="当前密码">
                <el-input v-model="securityForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="新密码">
                <el-input v-model="securityForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="确认密码">
                <el-input v-model="securityForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="changePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </template>

          <template v-if="activeMenu === 'notification'">
            <div class="section-title">通知设置</div>
            <div class="setting-item">
              <div class="setting-info">
                <div class="setting-name">新报名通知</div>
                <div class="setting-desc">有新的用户报名时发送通知</div>
              </div>
              <el-switch v-model="notificationSettings.newRegistration" />
            </div>
            <div class="setting-item">
              <div class="setting-info">
                <div class="setting-name">审核结果通知</div>
                <div class="setting-desc">报名审核结果发送通知</div>
              </div>
              <el-switch v-model="notificationSettings.auditResult" />
            </div>
            <div class="setting-item">
              <div class="setting-info">
                <div class="setting-name">活动提醒</div>
                <div class="setting-desc">活动开始前发送提醒</div>
              </div>
              <el-switch v-model="notificationSettings.eventReminder" />
            </div>
            <div class="setting-item">
              <div class="setting-info">
                <div class="setting-name">邮件通知</div>
                <div class="setting-desc">重要消息同时发送邮件</div>
              </div>
              <el-switch v-model="notificationSettings.emailNotify" />
            </div>
          </template>

          <template v-if="activeMenu === 'system'">
            <div class="section-title">系统配置</div>
            <el-form :model="systemForm" label-width="120px" style="max-width: 600px">
              <el-form-item label="系统名称">
                <el-input v-model="systemForm.name" />
              </el-form-item>
              <el-form-item label="系统Logo">
                <el-upload class="logo-uploader" action="#" :show-file-list="false">
                  <el-button>上传Logo</el-button>
                </el-upload>
              </el-form-item>
              <el-form-item label="报名截止时间">
                <el-input-number v-model="systemForm.deadlineHours" :min="1" :max="72" />
                <span class="form-tip">活动开始前多少小时截止报名</span>
              </el-form-item>
              <el-form-item label="最大报名人数">
                <el-input-number v-model="systemForm.maxRegistrations" :min="10" :max="10000" />
              </el-form-item>
              <el-form-item label="允许取消报名">
                <el-switch v-model="systemForm.allowCancel" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveSystem">保存配置</el-button>
              </el-form-item>
            </el-form>
          </template>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const activeMenu = ref('basic')

const basicForm = reactive({ username: 'admin', nickname: '管理员', email: 'admin@university.edu', phone: '13800138000' })
const securityForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const notificationSettings = reactive({ newRegistration: true, auditResult: true, eventReminder: true, emailNotify: false })
const systemForm = reactive({ name: '高校活动报名系统', deadlineHours: 24, maxRegistrations: 500, allowCancel: true })

function handleMenuSelect(key) { activeMenu.value = key }
function saveBasic() { ElMessage.success('保存成功') }
function changePassword() {
  if (securityForm.newPassword !== securityForm.confirmPassword) { ElMessage.error('两次密码不一致'); return }
  ElMessage.success('密码修改成功')
}
function saveSystem() { ElMessage.success('系统配置保存成功') }
</script>

<style lang="scss" scoped>
.settings {
  .menu-card { :deep(.el-menu) { border-right: none; } }
  .content-card {
    .section-title { font-size: 18px; font-weight: 600; margin-bottom: 24px; padding-bottom: 16px; border-bottom: 1px solid #ebeef5; }
    .setting-item { display: flex; justify-content: space-between; align-items: center; padding: 16px 0; border-bottom: 1px solid #ebeef5;
      .setting-info { .setting-name { font-weight: 500; margin-bottom: 4px; } .setting-desc { font-size: 13px; color: #909399; } }
    }
    .form-tip { margin-left: 12px; color: #909399; font-size: 13px; }
    .avatar { background-color: #1e40af; color: #fff; font-size: 24px; }
  }
}
</style>

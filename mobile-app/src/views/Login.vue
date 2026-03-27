<template>
  <div class="login-page">
    <div class="login-header">
      <img 
        src="https://p9-flow-imagex-sign.byteimg.com/tos-cn-i-a9rns2rl98/rc/pc/super_tool/451b467934614da5b112450481618483~tplv-a9rns2rl98-image.image" 
        alt="Logo" 
        class="logo" 
      />
      <h1>高校活动报名系统</h1>
      <p>统一身份认证登录</p>
    </div>

    <div class="login-form card">
      <el-form ref="formRef" :model="form" :rules="rules">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入学号/工号"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <div class="form-options">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          <el-link type="primary">忘记密码？</el-link>
        </div>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <p class="login-tip">本系统仅支持校园统一身份认证登录</p>
    </div>

    <div class="login-footer">
      <p>© 2026 高校活动报名系统 版权所有</p>
      <p>技术支持：信息中心</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const rememberMe = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入学号/工号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  
  setTimeout(() => {
    const mockToken = 'mock-token-' + Date.now()
    const mockUser = {
      id: 1,
      username: form.username,
      name: '张三',
      role: 'student',
      college: '计算机学院',
      major: '软件工程',
      className: '软件1班',
      studentId: '20210001'
    }
    
    userStore.setToken(mockToken)
    userStore.setUserInfo(mockUser)
    ElMessage.success('登录成功')
    router.push('/home')
    loading.value = false
  }, 500)
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: linear-gradient(135deg, $primary 0%, $secondary 100%);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;

  .logo {
    width: 80px;
    height: 80px;
    margin-bottom: 16px;
  }

  h1 {
    font-size: 24px;
    color: $white;
    margin-bottom: 8px;
  }

  p {
    font-size: 14px;
    color: rgba($white, 0.8);
  }
}

.login-form {
  width: 100%;
  max-width: 400px;
  padding: 32px 24px;
  border-radius: $radius-lg;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.login-btn {
  width: 100%;
  background: $primary;
  border-color: $primary;
  
  &:hover {
    background: darken($primary, 10%);
  }
}

.login-tip {
  text-align: center;
  font-size: 12px;
  color: $text-secondary;
  margin-top: 20px;
}

.login-footer {
  position: fixed;
  bottom: 20px;
  text-align: center;
  font-size: 12px;
  color: rgba($white, 0.7);

  p {
    margin: 4px 0;
  }
}
</style>

<template>
  <div class="register-container">
    <div class="register-box">
      <h2>账号注册</h2>
      
      <div class="register-type-switch">
        <el-radio-group v-model="registerType" size="large">
          <el-radio-button label="admin">管理员注册</el-radio-button>
          <el-radio-button label="user">用户注册</el-radio-button>
        </el-radio-group>
      </div>
      
      <el-form :model="registerForm" :rules="rules" ref="registerFormRef">
        <el-form-item prop="username">
          <el-input v-model="registerForm.username" placeholder="用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="密码" prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item prop="name">
          <el-input v-model="registerForm.name" placeholder="昵称" prefix-icon="Avatar" size="large" />
        </el-form-item>
        <el-form-item prop="phone">
          <el-input v-model="registerForm.phone" placeholder="手机号（选填）" prefix-icon="Phone" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRegister" size="large" style="width: 100%">注册</el-button>
        </el-form-item>
        <el-form-item>
          <el-button @click="handleLogin" size="large" style="width: 100%">返回登录</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const registerFormRef = ref()
const registerType = ref('user')

const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: '',
  name: '',
  phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ]
}

onMounted(() => {
  if (route.query.type) {
    registerType.value = route.query.type
  }
})

const handleRegister = async () => {
  await registerFormRef.value.validate()
  
  const apiUrl = registerType.value === 'admin' ? '/admin/register' : '/user/register'
  
  const requestData = {
    username: registerForm.value.username,
    password: registerForm.value.password,
    name: registerForm.value.name,
    phone: registerForm.value.phone || null
  }
  
  try {
    const res = await request.post(apiUrl, requestData)
    console.log('注册响应:', res)
    
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(res.message || '注册失败')
    }
  } catch (error) {
    console.error('注册错误:', error)
    ElMessage.error('注册失败：' + (error.message || '网络错误'))
  }
}

const handleLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.register-box {
  width: 420px;
  padding: 40px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}

.register-box h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 24px;
  font-weight: 600;
}

.register-type-switch {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
}

.register-type-switch :deep(.el-radio-group) {
  display: flex;
  width: 100%;
}

.register-type-switch :deep(.el-radio-button) {
  flex: 1;
}

.register-type-switch :deep(.el-radio-button__inner) {
  width: 100%;
  border-radius: 8px;
}

.register-type-switch :deep(.el-radio-button:first-child .el-radio-button__inner) {
  border-radius: 8px 0 0 8px;
}

.register-type-switch :deep(.el-radio-button:last-child .el-radio-button__inner) {
  border-radius: 0 8px 8px 0;
}

:deep(.el-form-item) {
  margin-bottom: 18px;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

:deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%);
}
</style>

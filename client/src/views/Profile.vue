<template>
  <div class="profile-page">
    <div class="profile-card">
      <div class="avatar-section">
        <el-avatar :size="80" icon="User" />
        <h2>{{ userInfo?.name || userInfo?.username }}</h2>
        <p>{{ userInfo?.phone || '未绑定手机' }}</p>
      </div>
      
      <el-divider />
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled />
        </el-form-item>
        <el-form-item label="昵称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="updateProfile" :loading="loading">
            保存修改
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="password-card">
      <h3>修改密码</h3>
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="updatePassword" :loading="pwdLoading">
            修改密码
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const formRef = ref()
const passwordFormRef = ref()
const loading = ref(false)
const pwdLoading = ref(false)

const userInfo = computed(() => {
  const info = localStorage.getItem('userInfo')
  return info ? JSON.parse(info) : null
})

const form = reactive({
  id: null,
  username: '',
  name: '',
  phone: '',
  email: ''
})

const rules = {
  name: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }]
}

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const loadUserInfo = () => {
  if (userInfo.value) {
    form.id = userInfo.value.id
    form.username = userInfo.value.username
    form.name = userInfo.value.name || userInfo.value.username
    form.phone = userInfo.value.phone || ''
    form.email = userInfo.value.email || ''
  }
}

const updateProfile = async () => {
  await formRef.value.validate()
  loading.value = true
  
  try {
    await request.put('/user/update', form)
    const newInfo = { ...userInfo.value, ...form }
    localStorage.setItem('userInfo', JSON.stringify(newInfo))
    ElMessage.success('修改成功')
  } catch (e) {
    ElMessage.error('修改失败')
  } finally {
    loading.value = false
  }
}

const updatePassword = async () => {
  await passwordFormRef.value.validate()
  pwdLoading.value = true
  
  try {
    await request.put('/user/password', {
      userId: form.id,
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('loginType')
    window.location.href = '/login'
  } catch (e) {
    ElMessage.error('密码修改失败')
  } finally {
    pwdLoading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  max-width: 600px;
  margin: 0 auto;
  padding-bottom: 40px;
}

.profile-card,
.password-card {
  background: white;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.avatar-section {
  text-align: center;
  padding: 20px 0;
}

.avatar-section h2 {
  margin: 15px 0 5px;
  font-size: 20px;
}

.avatar-section p {
  color: #999;
  font-size: 14px;
}

.password-card h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 20px;
}
</style>

<template>
  <div class="main-layout">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/')">
          <img class="logo-icon" src="/favicon.png" alt="校园超市">
          <span class="logo-text">校园超市</span>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item" :class="{ active: $route.path === '/' }">首页</router-link>
          <router-link to="/products" class="nav-item" :class="{ active: $route.path === '/products' }">全部商品</router-link>
          <router-link to="/cart" class="nav-item" :class="{ active: $route.path === '/cart' }">购物车</router-link>
        </nav>
        
        <div class="header-right">
          <div v-if="userInfo" class="user-menu">
            <span class="username">{{ userInfo.name || userInfo.username }}</span>
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                个人中心
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item command="address">地址管理</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
          <div v-else class="auth-buttons">
            <el-button text @click="router.push('/login')">登录</el-button>
            <el-button type="primary" @click="router.push('/register')">注册</el-button>
          </div>
        </div>
      </div>
    </header>
    
    <main class="main-content">
      <router-view />
    </main>
    
    <footer class="footer">
      <div class="footer-content">
        <p>&copy; 2026 校园超市 - 让校园生活更便捷</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElDropdown, ElDropdownMenu, ElDropdownItem } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const cartCount = ref(0)

const userInfo = computed(() => {
  const info = localStorage.getItem('userInfo')
  return info ? JSON.parse(info) : null
})

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'orders':
      router.push('/orders')
      break
    case 'address':
      router.push('/address')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        localStorage.removeItem('loginType')
        ElMessage.success('已退出登录')
        router.push('/login')
      })
      break
  }
}

const fetchCartCount = async () => {
  if (userInfo.value) {
    try {
      const res = await request.get('/cart/list', { params: { userId: userInfo.value.id } })
      cartCount.value = res.data?.length || 0
    } catch (e) {
      cartCount.value = 0
    }
  }
}

onMounted(() => {
  fetchCartCount()
})
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #FAFAF8;
}

.header {
  background-color: #FAFAF8;
  color: #1A1A1A;
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid rgba(0,0,0,0.05);
}

.header-content {
  max-width: 1440px;
  margin: 0 auto;
  padding: 0 64px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 32px;
  height: 32px;
  border-radius: 4px;
  object-fit: cover;
}

.logo-text {
  font-size: 18px;
  font-weight: 300;
  letter-spacing: 4px;
  color: #1A1A1A;
}

.nav-menu {
  display: flex;
  gap: 48px;
}

.nav-item {
  color: #6B6B6B;
  text-decoration: none;
  font-size: 13px;
  transition: color 0.3s;
  position: relative;
}

.nav-item:hover,
.nav-item.active {
  color: #1A1A1A;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: -4px;
  left: 0;
  right: 0;
  height: 1px;
  background: #1A1A1A;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-menu {
  display: flex;
  align-items: center;
  gap: 24px;
}

.username {
  font-size: 13px;
  color: #1A1A1A;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #1A1A1A;
  cursor: pointer;
}

.auth-buttons {
  display: flex;
  gap: 16px;
}

.auth-buttons :deep(.el-button--text) {
  color: #1A1A1A;
}

.main-content {
  flex: 1;
  max-width: 1440px;
  width: 100%;
  margin: 0 auto;
  padding: 20px 64px;
}

.footer {
  background: #1A1A1A;
  color: #6B6B6B;
  padding: 48px 64px;
  margin-top: auto;
}

.footer-content {
  max-width: 1440px;
  margin: 0 auto;
  text-align: center;
  font-size: 11px;
  font-weight: 300;
}
</style>

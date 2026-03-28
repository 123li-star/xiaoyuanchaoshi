<template>
  <div class="cart-page">
    <div class="cart-header">
      <h2>我的购物车</h2>
      <span class="cart-count">共 {{ cartItems.length }} 件商品</span>
    </div>
    
    <div class="cart-content" v-loading="loading">
      <div class="cart-list" v-if="cartItems.length > 0">
        <div class="cart-item" v-for="item in cartItems" :key="item.id">
          <el-checkbox v-model="item.selected" @change="updateTotal" />
          
          <div class="item-image" @click="goDetail(item.productId)">
            <img v-if="item.productImage" :src="item.productImage" alt="">
            <el-icon v-else size="60" color="#ddd"><Picture /></el-icon>
          </div>
          
          <div class="item-info">
            <h4 class="item-name" @click="goDetail(item.productId)">{{ item.productName }}</h4>
            <p class="item-desc">{{ item.productDesc }}</p>
          </div>
          
          <div class="item-price">¥{{ item.productPrice }}</div>
          
          <div class="item-quantity">
            <el-input-number 
              v-model="item.quantity" 
              :min="1" 
              :max="99"
              size="small"
              @change="updateQuantity(item)"
            />
          </div>
          
          <div class="item-subtotal">¥{{ (item.productPrice * item.quantity).toFixed(2) }}</div>
          
          <div class="item-action">
            <el-button type="danger" text @click="removeItem(item.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
      
      <el-empty v-else description="购物车是空的">
        <el-button type="primary" @click="router.push('/products')">去购物</el-button>
      </el-empty>
    </div>
    
    <div class="cart-footer" v-if="cartItems.length > 0">
      <div class="footer-left">
        <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
        <el-button type="danger" text @click="removeSelected">删除选中</el-button>
      </div>
      
      <div class="footer-right">
        <div class="total-info">
          <span>已选 {{ selectedCount }} 件商品</span>
          <span class="total-price">合计: <em>¥{{ totalPrice.toFixed(2) }}</em></span>
        </div>
        <el-button type="danger" size="large" @click="goCheckout" :disabled="selectedCount === 0">
          去结算
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const cartItems = ref([])

const selectAll = computed({
  get: () => cartItems.value.length > 0 && cartItems.value.every(item => item.selected),
  set: () => {}
})

const selectedCount = computed(() => {
  return cartItems.value.filter(item => item.selected).length
})

const totalPrice = computed(() => {
  return cartItems.value
    .filter(item => item.selected)
    .reduce((sum, item) => sum + item.productPrice * item.quantity, 0)
})

const fetchCartItems = async () => {
  const userInfo = localStorage.getItem('userInfo')
  if (!userInfo) {
    router.push('/login')
    return
  }
  
  const user = JSON.parse(userInfo)
  loading.value = true
  
  try {
    const res = await request.get('/cart/list', { params: { userId: user.id } })
    cartItems.value = (res.data || []).map(item => ({
      ...item,
      selected: true
    }))
  } catch (e) {
    console.error('获取购物车失败', e)
  } finally {
    loading.value = false
  }
}

const updateQuantity = async (item) => {
  try {
    await request.put('/cart/update', {
      id: item.id,
      quantity: item.quantity
    })
  } catch (e) {
    ElMessage.error('更新失败')
  }
}

const removeItem = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', { type: 'warning' })
    await request.delete(`/cart/delete/${id}`)
    cartItems.value = cartItems.value.filter(item => item.id !== id)
    ElMessage.success('删除成功')
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSelectAll = (val) => {
  cartItems.value.forEach(item => {
    item.selected = val
  })
}

const updateTotal = () => {}

const removeSelected = async () => {
  const selectedIds = cartItems.value.filter(item => item.selected).map(item => item.id)
  if (selectedIds.length === 0) {
    ElMessage.warning('请选择要删除的商品')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除选中的商品吗？', '提示', { type: 'warning' })
    for (const id of selectedIds) {
      await request.delete(`/cart/delete/${id}`)
    }
    cartItems.value = cartItems.value.filter(item => !item.selected)
    ElMessage.success('删除成功')
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const goDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const goCheckout = () => {
  const selectedItems = cartItems.value.filter(item => item.selected)
  localStorage.setItem('checkoutItems', JSON.stringify(selectedItems))
  router.push('/checkout')
}

onMounted(() => {
  fetchCartItems()
})
</script>

<style scoped>
.cart-page {
  padding-bottom: 40px;
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.cart-header h2 {
  font-size: 20px;
  font-weight: 600;
}

.cart-count {
  color: #999;
}

.cart-content {
  background: white;
  border-radius: 12px;
  padding: 20px;
  min-height: 400px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
  gap: 20px;
}

.cart-item:last-child {
  border-bottom: none;
}

.item-image {
  width: 100px;
  height: 100px;
  background: #f5f5f5;
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
  cursor: pointer;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-info {
  flex: 1;
}

.item-name {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
  cursor: pointer;
}

.item-name:hover {
  color: #409EFF;
}

.item-desc {
  color: #999;
  font-size: 13px;
}

.item-price {
  width: 100px;
  text-align: center;
  font-size: 16px;
  color: #f56c6c;
}

.item-quantity {
  width: 130px;
  text-align: center;
}

.item-subtotal {
  width: 100px;
  text-align: center;
  font-size: 16px;
  font-weight: 600;
  color: #f56c6c;
}

.item-action {
  width: 60px;
  text-align: center;
}

.cart-footer {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 30px;
}

.total-info {
  text-align: right;
}

.total-info span {
  display: block;
  color: #666;
  font-size: 14px;
}

.total-price {
  margin-top: 5px;
}

.total-price em {
  font-size: 24px;
  font-weight: 600;
  color: #f56c6c;
  font-style: normal;
}
</style>

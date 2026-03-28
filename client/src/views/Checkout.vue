<template>
  <div class="checkout-page">
    <h2 class="page-title">确认订单</h2>
    
    <div class="checkout-content" v-loading="loading">
      <div class="section">
        <div class="section-header">
          <h3>收货地址</h3>
          <el-button type="primary" text @click="router.push('/address')">
            管理地址
          </el-button>
        </div>
        
        <div class="address-list" v-if="addresses.length > 0">
          <div 
            class="address-item" 
            v-for="addr in addresses" 
            :key="addr.id"
            :class="{ active: selectedAddress?.id === addr.id }"
            @click="selectedAddress = addr"
          >
            <div class="address-info">
              <span class="name">{{ addr.receiver }}</span>
              <span class="phone">{{ addr.phone }}</span>
              <el-tag v-if="addr.isDefault" type="success" size="small">默认</el-tag>
            </div>
            <div class="address-detail">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</div>
          </div>
        </div>
        
        <el-empty v-else description="暂无收货地址">
          <el-button type="primary" @click="router.push('/address')">添加地址</el-button>
        </el-empty>
      </div>
      
      <div class="section">
        <h3>商品清单</h3>
        
        <div class="product-list">
          <div class="product-item" v-for="item in checkoutItems" :key="item.id">
            <div class="product-image">
              <img v-if="item.productImage" :src="item.productImage" alt="">
              <el-icon v-else size="50" color="#ddd"><Picture /></el-icon>
            </div>
            <div class="product-info">
              <h4>{{ item.productName }}</h4>
              <p>{{ item.productDesc }}</p>
            </div>
            <div class="product-price">¥{{ item.productPrice }}</div>
            <div class="product-quantity">x{{ item.quantity }}</div>
            <div class="product-subtotal">¥{{ (item.productPrice * item.quantity).toFixed(2) }}</div>
          </div>
        </div>
      </div>
      
      <div class="section">
        <h3>订单备注</h3>
        <el-input 
          v-model="remark" 
          type="textarea" 
          placeholder="选填，可以告诉卖家您的特殊需求"
          :rows="3"
        />
      </div>
    </div>
    
    <div class="checkout-footer">
      <div class="footer-info">
        <span>共 {{ totalCount }} 件商品</span>
        <span class="total-price">
          实付款: <em>¥{{ totalPrice.toFixed(2) }}</em>
        </span>
      </div>
      <el-button type="danger" size="large" @click="submitOrder" :loading="submitting">
        提交订单
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const addresses = ref([])
const selectedAddress = ref(null)
const checkoutItems = ref([])
const remark = ref('')

const totalCount = computed(() => {
  return checkoutItems.value.reduce((sum, item) => sum + item.quantity, 0)
})

const totalPrice = computed(() => {
  return checkoutItems.value.reduce((sum, item) => sum + item.productPrice * item.quantity, 0)
})

const fetchAddresses = async () => {
  const userInfo = localStorage.getItem('userInfo')
  if (!userInfo) {
    router.push('/login')
    return
  }
  
  const user = JSON.parse(userInfo)
  try {
    const res = await request.get('/address/list', { params: { userId: user.id } })
    addresses.value = res.data || []
    selectedAddress.value = addresses.value.find(a => a.isDefault) || addresses.value[0]
  } catch (e) {
    console.error('获取地址失败', e)
  }
}

const loadCheckoutItems = () => {
  const items = localStorage.getItem('checkoutItems')
  if (items) {
    checkoutItems.value = JSON.parse(items)
  } else {
    router.push('/cart')
  }
}

const submitOrder = async () => {
  if (!selectedAddress.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  
  if (checkoutItems.value.length === 0) {
    ElMessage.warning('请选择要购买的商品')
    return
  }
  
  const userInfo = localStorage.getItem('userInfo')
  const user = JSON.parse(userInfo)
  
  submitting.value = true
  try {
    const orderData = {
      userId: user.id,
      receiver: selectedAddress.value.receiver,
      phone: selectedAddress.value.phone,
      address: `${selectedAddress.value.province}${selectedAddress.value.city}${selectedAddress.value.district}${selectedAddress.value.detail}`,
      totalAmount: totalPrice.value,
      payAmount: totalPrice.value,
      remark: remark.value,
      items: checkoutItems.value.map(item => ({
        productId: item.productId,
        productName: item.productName,
        productImage: item.productImage,
        productPrice: item.productPrice,
        quantity: item.quantity
      }))
    }
    
    await request.post('/order/create', orderData)
    
    for (const item of checkoutItems.value) {
      await request.delete(`/cart/delete/${item.id}`)
    }
    
    localStorage.removeItem('checkoutItems')
    ElMessage.success('订单提交成功')
    router.push('/orders')
  } catch (e) {
    ElMessage.error('订单提交失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadCheckoutItems()
  fetchAddresses()
})
</script>

<style scoped>
.checkout-page {
  padding-bottom: 100px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 20px;
}

.section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.section h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 15px;
}

.address-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.address-item {
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.address-item:hover {
  border-color: #409EFF;
}

.address-item.active {
  border-color: #409EFF;
  background: #ecf5ff;
}

.address-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.address-info .name {
  font-weight: 600;
}

.address-info .phone {
  color: #666;
}

.address-detail {
  color: #999;
  font-size: 13px;
}

.product-list {
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #ebeef5;
  gap: 15px;
}

.product-item:last-child {
  border-bottom: none;
}

.product-image {
  width: 80px;
  height: 80px;
  background: #f5f5f5;
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
}

.product-info h4 {
  font-size: 14px;
  margin-bottom: 5px;
}

.product-info p {
  font-size: 12px;
  color: #999;
}

.product-price,
.product-quantity,
.product-subtotal {
  width: 100px;
  text-align: center;
}

.product-price {
  color: #f56c6c;
}

.product-subtotal {
  font-weight: 600;
  color: #f56c6c;
}

.checkout-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  padding: 15px 20px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 30px;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.1);
  z-index: 100;
}

.footer-info {
  text-align: right;
}

.footer-info span {
  display: block;
  color: #666;
  font-size: 14px;
}

.total-price em {
  font-size: 24px;
  font-weight: 600;
  color: #f56c6c;
  font-style: normal;
}
</style>

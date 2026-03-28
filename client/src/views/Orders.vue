<template>
  <div class="orders-page">
    <div class="page-header">
      <h2>我的订单</h2>
      <el-radio-group v-model="statusFilter" @change="fetchOrders">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="0">待付款</el-radio-button>
        <el-radio-button label="1">待发货</el-radio-button>
        <el-radio-button label="2">待收货</el-radio-button>
        <el-radio-button label="3">已完成</el-radio-button>
      </el-radio-group>
    </div>
    
    <div class="order-list" v-loading="loading">
      <div class="order-item" v-for="order in orders" :key="order.id">
        <div class="order-header">
          <span class="order-no">订单号: {{ order.orderNo }}</span>
          <span class="order-time">{{ order.createTime }}</span>
          <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
        </div>
        
        <div class="order-products">
          <div class="product-item" v-for="item in order.items" :key="item.id">
            <div class="product-image">
              <img v-if="item.productImage" :src="item.productImage" alt="">
              <el-icon v-else size="40" color="#ddd"><Picture /></el-icon>
            </div>
            <div class="product-info">
              <h4>{{ item.productName }}</h4>
              <p>¥{{ item.productPrice }} x {{ item.quantity }}</p>
            </div>
          </div>
        </div>
        
        <div class="order-footer">
          <div class="order-total">
            共 {{ getTotalQuantity(order) }} 件商品，实付款: 
            <span class="price">¥{{ order.payAmount }}</span>
          </div>
          <div class="order-actions">
            <el-button v-if="order.status === 0" type="danger" @click="payOrder(order)">
              立即付款
            </el-button>
            <el-button v-if="order.status === 2" type="primary" @click="confirmReceive(order)">
              确认收货
            </el-button>
            <el-button v-if="order.status === 0" @click="cancelOrder(order)">
              取消订单
            </el-button>
          </div>
        </div>
      </div>
      
      <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />
    </div>
    
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="current"
        :total="total"
        :page-size="10"
        layout="total, prev, pager, next"
        @current-change="fetchOrders"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const current = ref(1)
const statusFilter = ref('')

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info', 4: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消' }
  return texts[status] || '未知'
}

const getTotalQuantity = (order) => {
  return (order.items || []).reduce((sum, item) => sum + item.quantity, 0)
}

const fetchOrders = async () => {
  const userInfo = localStorage.getItem('userInfo')
  if (!userInfo) return
  
  const user = JSON.parse(userInfo)
  loading.value = true
  
  try {
    const params = { userId: user.id, current: current.value, size: 10 }
    if (statusFilter.value !== '') {
      params.status = statusFilter.value
    }
    
    const res = await request.get('/order/list', { params })
    orders.value = res.data.records || res.data || []
    total.value = res.data.total || orders.value.length
  } catch (e) {
    console.error('获取订单失败', e)
  } finally {
    loading.value = false
  }
}

const payOrder = async (order) => {
  try {
    await ElMessageBox.confirm('确认支付该订单吗？', '支付确认', { type: 'info' })
    await request.put(`/order/pay/${order.id}`)
    ElMessage.success('支付成功')
    fetchOrders()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('支付失败')
    }
  }
}

const confirmReceive = async (order) => {
  try {
    await ElMessageBox.confirm('确认已收到商品吗？', '确认收货', { type: 'info' })
    await request.put(`/order/finish/${order.id}`)
    ElMessage.success('已确认收货')
    fetchOrders()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const cancelOrder = async (order) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '取消订单', { type: 'warning' })
    await request.put(`/order/cancel/${order.id}`)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-page {
  padding-bottom: 40px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 600;
}

.order-list {
  min-height: 400px;
}

.order-item {
  background: white;
  border-radius: 12px;
  margin-bottom: 15px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.order-header {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px 20px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}

.order-no {
  font-weight: 500;
}

.order-time {
  color: #999;
  font-size: 13px;
}

.order-products {
  padding: 15px 20px;
}

.product-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 10px 0;
}

.product-image {
  width: 60px;
  height: 60px;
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

.product-info h4 {
  font-size: 14px;
  margin-bottom: 5px;
}

.product-info p {
  color: #999;
  font-size: 13px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-top: 1px solid #ebeef5;
}

.order-total {
  color: #666;
}

.order-total .price {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>

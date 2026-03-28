<template>
  <div class="product-detail" v-loading="loading">
    <div class="detail-card" v-if="product">
      <div class="product-gallery">
        <div class="main-image">
          <img v-if="product.image" :src="getImageUrl(product.image)" alt="商品图片">
          <el-icon v-else size="200" color="#ddd"><Picture /></el-icon>
        </div>
      </div>
      
      <div class="product-info">
        <h1 class="product-name">{{ product.name }}</h1>
        <p class="product-desc">{{ product.description }}</p>
        
        <div class="price-section">
          <span class="label">价格</span>
          <span class="price">¥{{ product.price }}</span>
        </div>
        
        <div class="info-row">
          <span class="label">库存</span>
          <span>{{ product.stock || 0 }} 件</span>
        </div>
        
        <div class="info-row">
          <span class="label">分类</span>
          <span>{{ categoryName }}</span>
        </div>
        
        <div class="info-row">
          <span class="label">销量</span>
          <span>{{ product.sales || 0 }} 件</span>
        </div>
        
        <div class="quantity-section">
          <span class="label">数量</span>
          <el-input-number 
            v-model="quantity" 
            :min="1" 
            :max="product.stock || 99"
          />
        </div>
        
        <div class="action-buttons">
          <el-button type="primary" size="large" @click="addToCart">
            <el-icon><ShoppingCart /></el-icon>
            加入购物车
          </el-button>
          <el-button type="danger" size="large" @click="buyNow">
            立即购买
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="detail-tabs" v-if="product">
      <el-tabs>
        <el-tab-pane label="商品详情">
          <div class="detail-content">
            <p v-if="product.detail">{{ product.detail }}</p>
            <p v-else>暂无详细描述</p>
          </div>
        </el-tab-pane>
        <el-tab-pane label="商品参数">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="商品名称">{{ product.name }}</el-descriptions-item>
            <el-descriptions-item label="商品价格">¥{{ product.price }}</el-descriptions-item>
            <el-descriptions-item label="库存数量">{{ product.stock || 0 }} 件</el-descriptions-item>
            <el-descriptions-item label="销量">{{ product.sales || 0 }} 件</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const baseUrl = 'http://localhost:8080/api'

const getImageUrl = (image) => {
  if (!image) return ''
  if (image.startsWith('http')) return image
  return baseUrl + image
}

const loading = ref(false)
const product = ref(null)
const quantity = ref(1)
const categoryName = ref('')

const fetchProduct = async () => {
  loading.value = true
  try {
    const res = await request.get(`/product/${route.params.id}`)
    product.value = res.data
    
    if (product.value?.categoryId) {
      const catRes = await request.get(`/category/${product.value.categoryId}`)
      categoryName.value = catRes.data?.name || ''
    }
  } catch (e) {
    ElMessage.error('获取商品信息失败')
    router.push('/products')
  } finally {
    loading.value = false
  }
}

const addToCart = async () => {
  const userInfo = localStorage.getItem('userInfo')
  if (!userInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  const user = JSON.parse(userInfo)
  try {
    await request.post('/cart/add', {
      userId: user.id,
      productId: product.value.id,
      quantity: quantity.value
    })
    ElMessage.success('已加入购物车')
  } catch (e) {
    ElMessage.error('加入购物车失败')
  }
}

const buyNow = async () => {
  const userInfo = localStorage.getItem('userInfo')
  if (!userInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  await addToCart()
  router.push('/cart')
}

onMounted(() => {
  fetchProduct()
})
</script>

<style scoped>
.product-detail {
  padding-bottom: 40px;
}

.detail-card {
  background: white;
  border-radius: 12px;
  padding: 30px;
  display: flex;
  gap: 40px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.product-gallery {
  width: 450px;
  flex-shrink: 0;
}

.main-image {
  width: 100%;
  height: 450px;
  background: #f5f5f5;
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 15px;
}

.product-desc {
  color: #666;
  font-size: 14px;
  margin-bottom: 20px;
}

.price-section {
  background: #fff5f5;
  padding: 15px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.price-section .label {
  color: #999;
  margin-right: 15px;
}

.price-section .price {
  font-size: 28px;
  font-weight: 600;
  color: #f56c6c;
}

.info-row {
  margin-bottom: 15px;
}

.info-row .label {
  color: #999;
  width: 60px;
  display: inline-block;
}

.quantity-section {
  margin: 25px 0;
}

.quantity-section .label {
  color: #999;
  margin-right: 15px;
}

.action-buttons {
  display: flex;
  gap: 15px;
  margin-top: 30px;
}

.action-buttons .el-button {
  flex: 1;
}

.detail-tabs {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.detail-content {
  padding: 20px 0;
  line-height: 1.8;
  color: #666;
}

@media (max-width: 900px) {
  .detail-card {
    flex-direction: column;
  }
  .product-gallery {
    width: 100%;
  }
  .main-image {
    height: 300px;
  }
}
</style>

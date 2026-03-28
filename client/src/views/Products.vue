<template>
  <div class="products-page">
    <div class="category-section">
      <div class="category-header">
        <h3>商品分类</h3>
      </div>
      <div class="category-list">
        <div 
          class="category-item"
          :class="{ active: !filter.categoryId }"
          @click="selectCategory(null)"
        >
          <div class="category-image">
            <el-icon size="24"><Grid /></el-icon>
          </div>
          <span>全部</span>
        </div>
        <div 
          class="category-item"
          :class="{ active: filter.categoryId === cat.id }"
          v-for="cat in categories" 
          :key="cat.id"
          @click="selectCategory(cat.id)"
        >
          <div class="category-image">
            <img v-if="cat.image" :src="getImageUrl(cat.image)" alt="分类图片">
            <el-icon v-else size="24" color="#ddd"><Picture /></el-icon>
          </div>
          <span>{{ cat.name }}</span>
        </div>
      </div>
    </div>
    
    <div class="filter-bar">
      <div class="filter-left">
        <el-input 
          v-model="filter.keyword" 
          placeholder="搜索商品" 
          clearable
          @keyup.enter="handleFilter"
          style="width: 300px"
        >
          <template #append>
            <el-button @click="handleFilter">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
      
      <div class="filter-right">
        <el-radio-group v-model="filter.sortBy" @change="handleFilter">
          <el-radio-button label="default">默认</el-radio-button>
          <el-radio-button label="price_asc">价格升序</el-radio-button>
          <el-radio-button label="price_desc">价格降序</el-radio-button>
        </el-radio-group>
      </div>
    </div>
    
    <div class="product-list" v-loading="loading">
      <div 
        class="product-card" 
        v-for="product in products" 
        :key="product.id"
        @click="goDetail(product.id)"
      >
        <div class="product-image">
          <img v-if="product.image" :src="getImageUrl(product.image)" alt="商品图片">
          <el-icon v-else size="80" color="#ddd"><Picture /></el-icon>
        </div>
        <div class="product-info">
          <h4 class="product-name">{{ product.name }}</h4>
          <p class="product-desc">{{ product.description }}</p>
          <div class="product-bottom">
            <span class="product-price">¥{{ product.price }}</span>
            <el-button type="primary" size="small" @click.stop="addToCart(product)">
              加入购物车
            </el-button>
          </div>
        </div>
      </div>
      
      <el-empty v-if="!loading && products.length === 0" description="暂无商品" />
    </div>
    
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="filter.current"
        v-model:page-size="filter.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchProducts"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture, Grid } from '@element-plus/icons-vue'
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
const categories = ref([])
const products = ref([])
const total = ref(0)

const filter = reactive({
  categoryId: null,
  keyword: '',
  sortBy: 'default',
  current: 1,
  size: 12
})

const fetchCategories = async () => {
  try {
    const res = await request.get('/category/list')
    categories.value = res.data || []
  } catch (e) {
    console.error('获取分类失败', e)
  }
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const params = {
      current: filter.current,
      size: filter.size
    }
    
    if (filter.categoryId) {
      params.categoryId = filter.categoryId
    }
    if (filter.keyword) {
      params.keyword = filter.keyword
    }
    
    const res = await request.get('/product/list', { params })
    products.value = res.data.records || res.data || []
    total.value = res.data.total || products.value.length
    
    if (filter.sortBy === 'price_asc') {
      products.value.sort((a, b) => a.price - b.price)
    } else if (filter.sortBy === 'price_desc') {
      products.value.sort((a, b) => b.price - a.price)
    }
  } catch (e) {
    console.error('获取商品失败', e)
  } finally {
    loading.value = false
  }
}

const selectCategory = (categoryId) => {
  filter.categoryId = categoryId
  filter.current = 1
  fetchProducts()
}

const handleFilter = () => {
  filter.current = 1
  fetchProducts()
}

const goDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const addToCart = async (product) => {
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
      productId: product.id,
      quantity: 1
    })
    ElMessage.success('已加入购物车')
  } catch (e) {
    ElMessage.error('加入购物车失败')
  }
}

watch(() => route.query, (query) => {
  if (query.categoryId) {
    filter.categoryId = parseInt(query.categoryId)
  }
  if (query.keyword) {
    filter.keyword = query.keyword
  }
  fetchProducts()
}, { immediate: true })

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.products-page {
  padding-bottom: 40px;
}

.category-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.category-header {
  margin-bottom: 16px;
}

.category-header h3 {
  font-size: 16px;
  font-weight: 500;
  color: #1A1A1A;
  margin: 0;
}

.category-list {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid transparent;
}

.category-item:hover {
  background: #f5f5f5;
}

.category-item.active {
  background: #E8E4DF;
  border-color: #1A1A1A;
}

.category-item span {
  font-size: 13px;
  color: #1A1A1A;
  white-space: nowrap;
}

.category-image {
  width: 60px;
  height: 60px;
  background: #f5f5f5;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.category-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.filter-bar {
  background: white;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.filter-left {
  display: flex;
  align-items: center;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  min-height: 400px;
}

.product-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.product-image {
  height: 200px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f5f5f5;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  padding: 15px;
}

.product-name {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media (max-width: 1200px) {
  .product-list {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
    gap: 15px;
  }
  .filter-left {
    flex-direction: column;
    width: 100%;
  }
  .product-list {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>

<template>
  <div class="home">
    <section class="hero">
      <div class="hero-content">
        <span class="hero-subtitle">SPRING 2026</span>
        <h1 class="hero-title">校园超市<br/>品质生活</h1>
        <p class="hero-desc">精选优质商品，为您的校园生活保驾护航</p>
      </div>
      <div class="hero-image">
        <img src="/hero-image.png" alt="校园超市">
      </div>
    </section>
    
    <section class="product-section">
      <div class="section-header">
        <span class="section-subtitle">热门推荐</span>
        <h2 class="section-title">精选商品</h2>
      </div>
      
      <div class="product-grid">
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
            <p class="product-price">¥{{ product.price }}</p>
          </div>
        </div>
      </div>
    </section>
    
    <section class="category-section">
      <div class="section-header">
        <span class="section-subtitle">分类浏览</span>
        <h2 class="section-title">商品分类</h2>
      </div>
      
      <div class="category-grid">
        <div 
          class="category-card" 
          v-for="cat in categories" 
          :key="cat.id"
          @click="goProducts(cat.id)"
        >
          <div class="category-image">
            <img v-if="cat.image" :src="getImageUrl(cat.image)" alt="分类图片">
            <el-icon v-else size="32" color="#ddd"><Picture /></el-icon>
          </div>
          <span class="category-name">{{ cat.name }}</span>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Picture } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const baseUrl = 'http://localhost:8080/api'

const getImageUrl = (image) => {
  if (!image) return ''
  if (image.startsWith('http')) return image
  return baseUrl + image
}

const categories = ref([])
const products = ref([])

const fetchCategories = async () => {
  try {
    const res = await request.get('/category/list')
    categories.value = (res.data || []).slice(0, 8)
  } catch (e) {
    console.error('获取分类失败', e)
  }
}

const fetchProducts = async () => {
  try {
    const res = await request.get('/product/list', { params: { size: 8 } })
    products.value = res.data.records || res.data || []
  } catch (e) {
    console.error('获取商品失败', e)
  }
}

const goProducts = (categoryId) => {
  router.push({ path: '/products', query: { categoryId } })
}

const goDetail = (productId) => {
  router.push(`/product/${productId}`)
}

onMounted(() => {
  fetchCategories()
  fetchProducts()
})
</script>

<style scoped>
.home {
  padding-bottom: 80px;
}

.hero {
  height: 600px;
  background: #E8E4DF;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin: -20px -64px 0;
  padding: 0 64px;
}

.hero-content {
  text-align: center;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.hero-subtitle {
  font-size: 11px;
  font-weight: 400;
  letter-spacing: 6px;
  color: #6B6B6B;
}

.hero-title {
  font-size: 56px;
  font-weight: 300;
  line-height: 1.15;
  color: #1A1A1A;
  margin: 0;
}

.hero-desc {
  font-size: 14px;
  font-weight: 300;
  color: #6B6B6B;
  line-height: 1.6;
  margin-bottom: 40px;
}

.hero-image {
  width: 100%;
  max-width: 1200px;
  height: 314px;
  overflow: hidden;
  border-radius: 8px;
}

.hero-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-section,
.category-section {
  margin-top: 80px;
}

.section-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 48px;
}

.section-subtitle {
  font-size: 11px;
  font-weight: 400;
  letter-spacing: 3px;
  color: #6B6B6B;
}

.section-title {
  font-size: 32px;
  font-weight: 300;
  color: #1A1A1A;
  margin: 0;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 32px;
}

.product-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.product-card:hover {
  transform: translateY(-8px);
}

.product-image {
  width: 100%;
  height: 360px;
  background: #E8E4DF;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  margin-bottom: 16px;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.product-name {
  font-size: 14px;
  font-weight: 400;
  color: #1A1A1A;
  margin: 0;
}

.product-price {
  font-size: 13px;
  font-weight: 300;
  color: #6B6B6B;
  margin: 0;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.category-card {
  background: white;
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid rgba(0,0,0,0.05);
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
}

.category-image {
  width: 100%;
  height: 160px;
  background: #E8E4DF;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 8px;
}

.category-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.category-name {
  font-size: 13px;
  color: #1A1A1A;
}

@media (max-width: 1200px) {
  .product-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  .category-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .category-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .hero-title {
    font-size: 36px;
  }
}
</style>

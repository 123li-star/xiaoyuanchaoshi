<template>
  <div class="address-page">
    <div class="page-header">
      <h2>地址管理</h2>
      <el-button type="primary" @click="handleAdd">新增地址</el-button>
    </div>
    
    <div class="address-list" v-loading="loading">
      <div class="address-item" v-for="addr in addresses" :key="addr.id">
        <div class="address-content">
          <div class="address-info">
            <span class="name">{{ addr.receiver }}</span>
            <span class="phone">{{ addr.phone }}</span>
            <el-tag v-if="addr.isDefault" type="success" size="small">默认</el-tag>
          </div>
          <div class="address-detail">
            {{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}
          </div>
        </div>
        <div class="address-actions">
          <el-button type="primary" text @click="handleEdit(addr)">编辑</el-button>
          <el-button type="warning" text @click="setDefault(addr)" v-if="!addr.isDefault">
            设为默认
          </el-button>
          <el-button type="danger" text @click="handleDelete(addr.id)">删除</el-button>
        </div>
      </div>
      
      <el-empty v-if="!loading && addresses.length === 0" description="暂无收货地址" />
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="收货人" prop="receiver">
          <el-input v-model="form.receiver" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="省份" prop="province">
          <el-input v-model="form.province" />
        </el-form-item>
        <el-form-item label="城市" prop="city">
          <el-input v-model="form.city" />
        </el-form-item>
        <el-form-item label="区县" prop="district">
          <el-input v-model="form.district" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="form.detail" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="form.isDefault" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const addresses = ref([])
const formRef = ref()

const form = reactive({
  id: null,
  userId: null,
  receiver: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false
})

const rules = {
  receiver: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  district: [{ required: true, message: '请输入区县', trigger: 'blur' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const fetchAddresses = async () => {
  const userInfo = localStorage.getItem('userInfo')
  if (!userInfo) return
  
  const user = JSON.parse(userInfo)
  form.userId = user.id
  loading.value = true
  
  try {
    const res = await request.get('/address/list', { params: { userId: user.id } })
    addresses.value = res.data || []
  } catch (e) {
    console.error('获取地址失败', e)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增地址'
  form.id = null
  form.receiver = ''
  form.phone = ''
  form.province = ''
  form.city = ''
  form.district = ''
  form.detail = ''
  form.isDefault = false
  dialogVisible.value = true
}

const handleEdit = (addr) => {
  dialogTitle.value = '编辑地址'
  Object.assign(form, addr)
  dialogVisible.value = true
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', { type: 'warning' })
    await request.delete(`/address/delete/${id}`)
    ElMessage.success('删除成功')
    fetchAddresses()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const setDefault = async (addr) => {
  try {
    await request.put(`/address/setDefault/${addr.id}`, null, { params: { userId: form.userId } })
    ElMessage.success('设置成功')
    fetchAddresses()
  } catch (e) {
    ElMessage.error('设置失败')
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  
  try {
    const submitData = { ...form }
    submitData.isDefault = form.isDefault ? 1 : 0
    
    if (form.id) {
      await request.put('/address/update', submitData)
    } else {
      await request.post('/address/add', submitData)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchAddresses()
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchAddresses()
})
</script>

<style scoped>
.address-page {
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

.address-list {
  min-height: 300px;
}

.address-item {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.address-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.address-info .name {
  font-weight: 600;
  font-size: 16px;
}

.address-info .phone {
  color: #666;
}

.address-detail {
  color: #999;
  font-size: 14px;
}

.address-actions {
  display: flex;
  gap: 5px;
}
</style>

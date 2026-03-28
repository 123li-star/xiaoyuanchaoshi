<template>
  <div class="stock">
    <el-card>
      <el-form :inline="true">
        <el-form-item>
          <el-button type="primary" @click="handleAdd">新增入库</el-button>
          <el-button type="danger" @click="handleOut">新增出库</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="recordNo" label="出入库编号" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'success' : 'danger'">
              {{ row.type === 1 ? '入库' : '出库' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="120" />
        <el-table-column prop="totalQuantity" label="总数量" width="100" />
        <el-table-column prop="totalAmount" label="总金额" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="类型">
          <el-radio-group v-model="form.type" disabled>
            <el-radio :label="1">入库</el-radio>
            <el-radio :label="2">出库</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="供应商" v-if="form.type === 1">
          <el-select v-model="form.supplierId" placeholder="请选择供应商">
            <el-option v-for="item in supplierList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const tableData = ref([])
const supplierList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')

const form = ref({
  type: 1,
  supplierId: null,
  remark: ''
})

const handleQuery = async () => {
  const res = await request.get('/admin/stock/list')
  tableData.value = res.data.records || res.data
}

const handleAdd = () => {
  dialogTitle.value = '新增入库'
  form.value = { type: 1, supplierId: null, remark: '' }
  dialogVisible.value = true
}

const handleOut = () => {
  dialogTitle.value = '新增出库'
  form.value = { type: 2, supplierId: null, remark: '' }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await request.post('/admin/stock/add', form.value)
  ElMessage.success('操作成功')
  dialogVisible.value = false
  handleQuery()
}

onMounted(() => {
  handleQuery()
})
</script>

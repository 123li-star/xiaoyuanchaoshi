<template>
  <div class="order">
    <el-card>
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="订单状态">
          <el-select v-model="queryForm.status" placeholder="请选择">
            <el-option label="全部" :value="null" />
            <el-option label="待支付" :value="0" />
            <el-option label="待发货" :value="1" />
            <el-option label="待收货" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNo" label="订单编号" />
        <el-table-column prop="totalAmount" label="订单金额" width="120" />
        <el-table-column prop="receiver" label="收货人" width="100" />
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryForm.current"
        v-model:page-size="queryForm.size"
        :total="total"
        @current-change="handleQuery"
        @size-change="handleQuery"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="订单详情" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ orderDetail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ orderDetail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ orderDetail.receiver }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ orderDetail.phone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ orderDetail.address }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const queryForm = ref({
  current: 1,
  size: 10,
  status: null
})

const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const orderDetail = ref({})

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'info', 3: 'success', 4: 'danger' }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = { 0: '待支付', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消' }
  return texts[status] || ''
}

const handleQuery = async () => {
  const res = await request.get('/admin/order/list', { params: queryForm.value })
  tableData.value = res.data.records
  total.value = res.data.total
}

const handleReset = () => {
  queryForm.value = { current: 1, size: 10, status: null }
  handleQuery()
}

const handleView = (row) => {
  orderDetail.value = row
  dialogVisible.value = true
}

onMounted(() => {
  handleQuery()
})
</script>

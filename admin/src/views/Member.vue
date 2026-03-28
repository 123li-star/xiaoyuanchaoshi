<template>
  <div class="member">
    <el-card>
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="memberNo" label="会员编号" />
        <el-table-column prop="level" label="会员等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)">
              {{ getLevelText(row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="100" />
        <el-table-column prop="balance" label="余额" width="100" />
        <el-table-column prop="totalConsumption" label="累计消费" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const tableData = ref([])

const getLevelType = (level) => {
  const types = { 1: '', 2: 'success', 3: 'warning' }
  return types[level] || ''
}

const getLevelText = (level) => {
  const texts = { 1: '普通会员', 2: '银卡会员', 3: '金卡会员' }
  return texts[level] || ''
}

const handleQuery = async () => {
  const res = await request.get('/admin/member/list')
  tableData.value = res.data.records || res.data
}

onMounted(() => {
  handleQuery()
})
</script>

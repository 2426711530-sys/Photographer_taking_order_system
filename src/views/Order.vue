<template>
  <div class="order-container">
    <div class="order-header">
      <h2>订单管理</h2>
    </div>

    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单编号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单编号" />
        </el-form-item>
        <el-form-item label="套餐标题">
          <el-input v-model="searchForm.packageTitle" placeholder="请输入套餐标题" />
        </el-form-item>
        <el-form-item label="订单状态" style="width: 200px;">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option
              v-for="item in orderStatusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table v-loading="loading" :data="orderList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNo" label="订单编号" width="220" />
        <el-table-column prop="packageTitle" label="套餐标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="支付金额" width="140">
          <template #default="{ row }">
            <span class="price">¥{{ formatPrice(row.price) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="140">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ formatStatus(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="退款状态" width="140">
          <template #default="{ row }">
            <el-tag v-if="Number(row.refundStatus) > 0" :type="getRefundStatusTagType(row.refundStatus)">
              {{ formatRefundStatus(row.refundStatus) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="contactName" label="联系人" width="120" />
        <el-table-column prop="contactPhone" label="联系电话" width="160" />
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">查看详情</el-button>
            <el-button size="small" type="primary" @click="handleStatusUpdate(row)">修改状态</el-button>
            <el-button
              v-if="Number(row.refundStatus) === 1"
              size="small"
              type="warning"
              @click="handleRefundReview(row)"
            >
              退款审核
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog title="订单详情" v-model="detailDialogVisible" width="820px">
      <div v-if="orderDetail" class="order-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单编号">{{ orderDetail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusTagType(orderDetail.status)">
              {{ formatStatus(orderDetail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="套餐标题">{{ orderDetail.packageTitle }}</el-descriptions-item>
          <el-descriptions-item label="支付金额">¥{{ formatPrice(orderDetail.price) }}</el-descriptions-item>
          <el-descriptions-item label="套餐原价">¥{{ formatPrice(orderDetail.originalPrice) }}</el-descriptions-item>
          <el-descriptions-item label="参与人数">{{ orderDetail.peopleCount || 0 }}人</el-descriptions-item>
          <el-descriptions-item label="服务日期">{{ formatDate(orderDetail.serviceDate) }}</el-descriptions-item>
          <el-descriptions-item label="服务时间">{{ orderDetail.serviceTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="服务地点" :span="2">{{ orderDetail.serviceLocation || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户昵称">{{ orderDetail.wxNickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="摄影师姓名">{{ orderDetail.photographerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系人姓名">{{ orderDetail.contactName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ orderDetail.contactPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ formatPaymentType(orderDetail.paymentType) }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ formatDate(orderDetail.paymentTime) }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDate(orderDetail.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDate(orderDetail.updateTime) }}</el-descriptions-item>
          <el-descriptions-item label="退款状态">
            <el-tag v-if="Number(orderDetail.refundStatus) > 0" :type="getRefundStatusTagType(orderDetail.refundStatus)">
              {{ formatRefundStatus(orderDetail.refundStatus) }}
            </el-tag>
            <span v-else>无退款</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="orderDetail.refundAmount" label="退款金额">¥{{ formatPrice(orderDetail.refundAmount) }}</el-descriptions-item>
          <el-descriptions-item v-if="orderDetail.refundReason" label="退款原因">{{ orderDetail.refundReason }}</el-descriptions-item>
          <el-descriptions-item v-if="orderDetail.refundNo" label="退款单号">{{ orderDetail.refundNo }}</el-descriptions-item>
          <el-descriptions-item v-if="orderDetail.refundTime" label="退款时间">{{ formatDate(orderDetail.refundTime) }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <el-dialog title="修改订单状态" v-model="statusDialogVisible" width="500px">
      <el-form :model="statusForm" label-width="100px">
        <el-form-item label="当前状态">
          <el-tag :type="getStatusTagType(currentOrder?.status)">
            {{ formatStatus(currentOrder?.status) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新状态" prop="status">
          <el-select v-model="statusForm.status" placeholder="请选择新状态">
            <el-option
              v-for="item in orderStatusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="statusDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitStatusUpdate">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog title="退款审核" v-model="refundDialogVisible" width="500px">
      <el-form :model="refundForm" label-width="100px">
        <el-form-item label="退款原因">
          <span>{{ currentOrder?.refundReason || '-' }}</span>
        </el-form-item>
        <el-form-item label="订单实付">
          <span style="color: #f56c6c; font-weight: bold;">¥{{ formatPrice(currentOrder?.price) }}</span>
        </el-form-item>
        <el-form-item label="审核结果">
          <el-radio-group v-model="refundForm.action">
            <el-radio label="approve">同意退款</el-radio>
            <el-radio label="reject">拒绝退款</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="refundForm.action === 'approve'" label="退款金额">
          <el-input-number v-model="refundForm.amount" :min="0" :max="currentOrder?.price" :precision="2" :step="10" />
        </el-form-item>
        <el-form-item v-if="refundForm.action === 'reject'" label="管理员备注">
          <el-input v-model="refundForm.note" type="textarea" placeholder="请输入拒绝原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="refundDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitRefundReview">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import orderApi from '../api/order'

const orderStatusOptions = [
  { label: '待支付', value: 0 },
  { label: '待接单', value: 1 },
  { label: '待拍摄', value: 2 },
  { label: '拍摄中', value: 3 },
  { label: '待交付', value: 4 },
  { label: '已完成', value: 5 },
  { label: '已取消', value: 6 },
  { label: '已关闭', value: 7 }
]

const loading = ref(false)
const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const statusDialogVisible = ref(false)
const refundDialogVisible = ref(false)
const orderDetail = ref(null)
const currentOrder = ref(null)

const searchForm = reactive({
  orderNo: '',
  packageTitle: '',
  status: ''
})

const statusForm = reactive({
  status: ''
})

const refundForm = reactive({
  action: 'approve',
  amount: 0,
  note: ''
})

const fetchOrderList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      orderNo: searchForm.orderNo || undefined,
      packageTitle: searchForm.packageTitle || undefined,
      status: searchForm.status !== '' ? searchForm.status : undefined
    }
    const res = await orderApi.getOrderList(params)
    if (res && Object.prototype.hasOwnProperty.call(res, 'list')) {
      orderList.value = res.list || []
      total.value = res.total || 0
    } else if (res && Object.prototype.hasOwnProperty.call(res, 'rows')) {
      orderList.value = res.rows || []
      total.value = res.total || 0
    } else {
      orderList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    ElMessage.error('获取订单列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchOrderList()
})

const handleSearch = () => {
  currentPage.value = 1
  fetchOrderList()
}

const resetSearch = () => {
  searchForm.orderNo = ''
  searchForm.packageTitle = ''
  searchForm.status = ''
  currentPage.value = 1
  fetchOrderList()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchOrderList()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchOrderList()
}

const handleView = async (row) => {
  try {
    const res = await orderApi.getOrderById(row.id)
    if (res.code === 200) {
      orderDetail.value = res.data
      detailDialogVisible.value = true
    } else {
      ElMessage.error(res.message || '获取订单详情失败')
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('获取订单详情失败，请稍后重试')
  }
}

const handleStatusUpdate = (row) => {
  currentOrder.value = row
  statusForm.status = row.status
  statusDialogVisible.value = true
}

const submitStatusUpdate = async () => {
  try {
    const res = await orderApi.updateOrderStatus(currentOrder.value.id, statusForm.status)
    if (res.code === 200) {
      ElMessage.success('订单状态更新成功')
      statusDialogVisible.value = false
      fetchOrderList()
    } else {
      ElMessage.error(res.message || '订单状态更新失败')
    }
  } catch (error) {
    console.error('更新订单状态失败:', error)
    ElMessage.error('更新订单状态失败，请稍后重试')
  }
}

const handleRefundReview = async (row) => {
  try {
    const res = await orderApi.getOrderById(row.id)
    if (res.code === 200) {
      currentOrder.value = res.data
      refundForm.action = 'approve'
      refundForm.amount = res.data.price || 0
      refundForm.note = ''
      refundDialogVisible.value = true
    } else {
      ElMessage.error('获取退款详情失败')
    }
  } catch (error) {
    console.error('获取退款详情失败:', error)
    ElMessage.error('请求失败')
  }
}

const submitRefundReview = async () => {
  try {
    if (refundForm.action === 'approve') {
      const refundNo = 'REF' + new Date().getTime()
      const res = await orderApi.approveRefund(currentOrder.value.id, refundForm.amount, refundNo)
      if (res.code === 200) {
        ElMessage.success('已同意退款')
        refundDialogVisible.value = false
        fetchOrderList()
      } else {
        ElMessage.error(res.message || '退款失败')
      }
      return
    }

    if (!refundForm.note) {
      ElMessage.warning('请输入拒绝原因')
      return
    }

    const res = await orderApi.rejectRefund(currentOrder.value.id, refundForm.note)
    if (res.code === 200) {
      ElMessage.success('已拒绝退款')
      refundDialogVisible.value = false
      fetchOrderList()
    } else {
      ElMessage.error(res.message || '拒绝退款操作失败')
    }
  } catch (error) {
    console.error('退款审核失败:', error)
    ElMessage.error('操作失败')
  }
}

const formatStatus = (status) => {
  const statusMap = {
    0: '待支付',
    1: '待接单',
    2: '待拍摄',
    3: '拍摄中',
    4: '待交付',
    5: '已完成',
    6: '已取消',
    7: '已关闭'
  }
  return statusMap[status] || '未知状态'
}

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'warning',
    3: 'primary',
    4: 'success',
    5: 'success',
    6: 'danger',
    7: 'info'
  }
  return typeMap[status] || 'info'
}

const formatRefundStatus = (status) => {
  const statusMap = {
    0: '无退款',
    1: '申请中',
    2: '退款中',
    3: '已退款',
    4: '退款拒绝'
  }
  return statusMap[status] || '未知'
}

const getRefundStatusTagType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'warning',
    3: 'success',
    4: 'danger'
  }
  return typeMap[status] || 'info'
}

const formatPrice = (price) => {
  if (!price) return '0.00'
  return Number(price).toFixed(2)
}

const formatDate = (date) => {
  if (!date) return '-'
  try {
    const d = new Date(date)
    const pad = (n) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
  } catch (e) {
    return String(date)
  }
}

const formatPaymentType = (type) => {
  const typeMap = {
    1: '微信支付',
    2: '支付宝',
    3: '钱包支付'
  }
  return typeMap[type] || '未知'
}
</script>

<style scoped>
.order-container {
  width: 100%;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.order-detail {
  padding: 10px 0;
}

.price {
  color: #f56c6c;
  font-weight: 600;
}
</style>

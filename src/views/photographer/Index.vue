<template>
  <div class="photographer-container">
    <div class="photographer-header">
      <h2>摄影师管理</h2>
      <el-button type="primary" @click="handleCreate">新增摄影师</el-button>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="searchForm.realName" placeholder="请输入摄影师姓名"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="认证状态" style="width: 200px;">
          <el-select v-model="searchForm.certificationStatus" placeholder="请选择状态" clearable>
            <el-option label="未提交" :value="0" />
            <el-option label="审核中" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card>
      <el-table v-loading="loading" :data="list" border style="width: 100%">
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column label="身份证号" min-width="160">
          <template #default="{row}">{{ maskIdCard(row.idCard) }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column label="性别" width="80">
          <template #default="{row}">{{ formatGender(row.gender) }}</template>
        </el-table-column>
        <el-table-column label="从业年限" width="100">
          <template #default="{row}">{{ formatWorkingYears(row.workingYears) }}</template>
        </el-table-column>
        <el-table-column label="认证状态" width="120">
          <template #default="{row}">
            <el-tag :type="getStatusTagType(row.certificationStatus)">
              {{ formatStatus(row.certificationStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="常驻地点" min-width="160" show-overflow-tooltip />

        <el-table-column label="创建时间" width="180">
          <template #default="{row}">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{row}">
            <el-button size="small" @click="handleView(row)">详情</el-button>
            <el-button size="small" @click="handleUpdate(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination 
          v-if="!searchForm.realName && !searchForm.phone && (searchForm.certificationStatus === '' || searchForm.certificationStatus === null || searchForm.certificationStatus === undefined)"
          background 
          layout="total, sizes, prev, pager, next, jumper" 
          :current-page="pagination.pageNum"
          :page-sizes="[10, 20, 50, 100]" 
          :page-size="pagination.pageSize" 
          :total="total" 
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange">
        </el-pagination>
        <div v-else class="search-result-info">
          <el-text type="info">当前显示搜索结果，共 {{ total }} 条记录</el-text>
        </div>
      </div>
    </el-card>

    <!-- 新增/编辑摄影师对话框 -->
    <FormDialog ref="dialogRef" @submit="onSubmit" />

    <!-- 摄影师详情对话框 -->
    <el-dialog title="摄影师详情" v-model="detailDialogVisible" width="800px">
      <div v-if="photographerDetail" class="photographer-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="真实姓名">{{ photographerDetail.realName }}</el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ maskIdCard(photographerDetail.idCard) }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ photographerDetail.phone }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ formatGender(photographerDetail.gender) }}</el-descriptions-item>
          <el-descriptions-item label="从业年限">{{ formatWorkingYears(photographerDetail.workingYears) }}</el-descriptions-item>
          <el-descriptions-item label="认证状态">
            <el-tag :type="getStatusTagType(photographerDetail.certificationStatus)">
              {{ formatStatus(photographerDetail.certificationStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="常驻地点">{{ photographerDetail.location || '-' }}</el-descriptions-item>
          <el-descriptions-item label="专业特长">{{ photographerDetail.specialty || '-' }}</el-descriptions-item>
          <el-descriptions-item label="个人简介" :span="2">
            {{ photographerDetail.description || '暂无描述' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDate(photographerDetail.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDate(photographerDetail.updateTime) }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import photographerApi from '@/api/photographer'
import FormDialog from '@/views/photographer/components/FormDialog.vue'

const list = ref([])
const loading = ref(false)
const total = ref(0)
const pagination = ref({
  pageNum: 1,
  pageSize: 10
})

// 详情对话框相关
const detailDialogVisible = ref(false)
const photographerDetail = ref(null)

// 搜索表单
const searchForm = reactive({
  realName: '',
  phone: '',
  certificationStatus: ''
})

const getList = async () => {
  try {
    loading.value = true
    
    // 如果有搜索条件，使用条件查询接口
    if (searchForm.realName || searchForm.phone || (searchForm.certificationStatus !== '' && searchForm.certificationStatus !== null && searchForm.certificationStatus !== undefined)) {
      const searchParams = {}
      
      if (searchForm.realName && searchForm.realName.trim() !== '') {
        searchParams.name = searchForm.realName.trim()
      }
      if (searchForm.phone && searchForm.phone.trim() !== '') {
        searchParams.phone = searchForm.phone.trim()
      }
      if (searchForm.certificationStatus !== '' && searchForm.certificationStatus !== null && searchForm.certificationStatus !== undefined) {
        searchParams.certificationStatus = searchForm.certificationStatus
      }
      
      // 验证至少有一个搜索条件
      if (Object.keys(searchParams).length === 0) {
        ElMessage.warning('请至少提供一个搜索条件')
        return
      }
      
      console.log('搜索参数:', searchParams)
      console.log('搜索表单状态:', searchForm)
      
      const res = await photographerApi.getPhotographerByConditions(searchParams)
      console.log('条件查询API返回:', res)
      
      if (res.code === 200) {
        list.value = res.data || []
        total.value = res.data ? res.data.length : 0
      } else {
        list.value = []
        total.value = 0
        ElMessage.error(res.message || '搜索失败')
      }
    } else {
      // 没有搜索条件时，使用分页查询接口
      const params = {
        pageNum: pagination.value.pageNum,
        pageSize: pagination.value.pageSize
      }
      
      const res = await photographerApi.getPhotographersByPage(params)
      list.value = res.data?.list || []
      total.value = res.data?.total || 0
    }
  } catch (error) {
    console.error('获取摄影师列表失败:', error)
    ElMessage.error('获取摄影师列表失败，请稍后重试')
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getList()
})

// 搜索
const handleSearch = () => {
  // 验证至少有一个搜索条件
  if (!searchForm.realName && !searchForm.phone && (searchForm.certificationStatus === '' || searchForm.certificationStatus === null || searchForm.certificationStatus === undefined)) {
    ElMessage.warning('请至少提供一个搜索条件')
    return
  }
  
  // 重置分页到第一页
  pagination.value.pageNum = 1
  // 执行搜索
  getList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.realName = ''
  searchForm.phone = ''
  searchForm.certificationStatus = ''
  pagination.value.pageNum = 1
  getList()
}

// 分页大小变化
const handleSizeChange = (val) => {
  // 只有在没有搜索条件时才允许分页
  if (!searchForm.realName && !searchForm.phone && (searchForm.certificationStatus === '' || searchForm.certificationStatus === null || searchForm.certificationStatus === undefined)) {
    pagination.value.pageSize = val
    getList()
  }
}

// 当前页变化
const handleCurrentChange = (val) => {
  // 只有在没有搜索条件时才允许分页
  if (!searchForm.realName && !searchForm.phone && (searchForm.certificationStatus === '' || searchForm.certificationStatus === null || searchForm.certificationStatus === undefined)) {
    pagination.value.pageNum = val
    getList()
  }
}

const formatStatus = (status) => {
  const map = { 0: '未提交', 1: '审核中', 2: '已通过', 3: '已拒绝' }
  return map[status] ?? '未知'
}

const getStatusTagType = (status) => {
  switch (status) {
    case 2:
      return 'success'
    case 1:
      return 'warning'
    case 3:
      return 'danger'
    default:
      return 'info'
  }
}

const maskIdCard = (id) => {
  if (!id) return ''
  if (String(id).length <= 8) return '********'
  return String(id).replace(/^(\w{4})\w+(\w{4})$/, '$1****$2')
}

const formatGender = (g) => {
  const map = { 0: '女', 1: '男', 2: '保密' }
  return map[g] ?? '未知'
}

const formatWorkingYears = (y) => {
  if (y == null) return '-'
  return `${y} 年`
}

const formatDate = (v) => {
  if (!v) return ''
  try {
    const d = new Date(v)
    const pad = (n) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
  } catch (e) {
    return String(v)
  }
}

const dialogRef = ref(null)

const handleCreate = () => {
  dialogRef.value?.open()
}

const handleUpdate = (row) => {
  dialogRef.value?.open(row)
}

const handleView = async (row) => {
  try {
    const res = await photographerApi.getPhotographerById(row.id)
    if (res.code === 200) {
      photographerDetail.value = res.data
      detailDialogVisible.value = true
    } else {
      ElMessage.error(res.message || '获取摄影师详情失败')
    }
  } catch (error) {
    console.error('获取摄影师详情失败:', error)
    ElMessage.error('获取摄影师详情失败，请稍后重试')
  }
}

const onSubmit = async (formData) => {
  try {
    if (formData.id) {
      const res = await photographerApi.updatePhotographer(formData.id, formData)
      if (res.code === 200) {
        ElMessage.success('更新成功')
      } else {
        ElMessage.error(res.message || '更新失败')
      }
    } else {
      const res = await photographerApi.addPhotographer(formData)
      if (res.code === 200) {
        ElMessage.success('新增成功')
      } else {
        ElMessage.error(res.message || '新增失败')
      }
    }
    await getList()
  } catch (e) {
    ElMessage.error('请求失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该摄影师吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await photographerApi.deletePhotographer(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        await getList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (e) {
      ElMessage.error('请求失败')
    }
  }).catch(() => {})
}
</script>

<style scoped>
.photographer-container {
  width: 100%;
}

.photographer-header {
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
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.search-result-info {
  margin-top: 20px;
  text-align: center;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}

.photographer-detail {
  padding: 20px 0;
}

.photographer-detail :deep(.el-descriptions__label) {
  font-weight: 600;
  color: #606266;
}

.photographer-detail :deep(.el-descriptions__content) {
  color: #303133;
}
</style>
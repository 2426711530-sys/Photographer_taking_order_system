<template>
  <div class="content-audit-container">
    <div class="content-audit-header">
      <h2>内容审核管理</h2>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="帖子状态" style="width: 200px;">
          <el-select v-model="searchForm.statusCode" placeholder="请选择状态" clearable>
            <el-option label="待审核" :value="3" />
            <el-option label="通过" :value="1" />
            <el-option label="拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" style="margin-right: 10px;">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card>
      <el-table v-loading="loading" :data="postList" border style="width: 100%">
        <el-table-column prop="id" label="帖子ID" width="80"></el-table-column>
        <el-table-column prop="title" label="帖子标题" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
        <el-table-column label="帖子状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ formatStatus(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="80"></el-table-column>
        <el-table-column prop="likeCount" label="点赞数" width="80"></el-table-column>
        <el-table-column prop="commentCount" label="评论数" width="80"></el-table-column>
        <el-table-column prop="shareCount" label="分享数" width="80"></el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleView(scope.row)">查看详情</el-button>
            <el-button 
              v-if="scope.row.status === 0" 
              size="small" 
              type="primary" 
              @click="handleAudit(scope.row)">审核</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination 
          background 
          layout="total, sizes, prev, pager, next, jumper" 
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]" 
          :page-size="pageSize" 
          :total="total" 
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange">
        </el-pagination>
      </div>
    </el-card>

    <!-- 帖子详情对话框 -->
    <el-dialog title="帖子详情" v-model="detailDialogVisible" width="900px">
      <div v-if="postDetail" class="post-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="帖子ID">{{ postDetail.id }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ postDetail.userId }}</el-descriptions-item>
          <el-descriptions-item label="帖子标题">{{ postDetail.title }}</el-descriptions-item>
          <el-descriptions-item label="帖子类型">
            {{ postDetail.postType === 1 ? '客户晒照/攻略' : '摄影师客片/套餐' }}
          </el-descriptions-item>
          <el-descriptions-item label="帖子状态">
            <el-tag :type="getPostStatusTagType(postDetail.status)">
              {{ formatPostStatus(postDetail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="分类ID">{{ postDetail.categoryId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="标签">{{ postDetail.tags || '-' }}</el-descriptions-item>
          <el-descriptions-item label="拍摄地点">{{ postDetail.location || '-' }}</el-descriptions-item>
          <el-descriptions-item label="浏览量">{{ postDetail.viewCount }}</el-descriptions-item>
          <el-descriptions-item label="点赞数">{{ postDetail.likeCount }}</el-descriptions-item>
          <el-descriptions-item label="评论数">{{ postDetail.commentCount }}</el-descriptions-item>
          <el-descriptions-item label="分享数">{{ postDetail.shareCount }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDate(postDetail.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDate(postDetail.updateTime) }}</el-descriptions-item>
          <el-descriptions-item label="发布时间">{{ formatDate(postDetail.publishTime) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="套餐标题" v-if="postDetail.postType === 2">{{ postDetail.packageTitle || '-' }}</el-descriptions-item>
          <el-descriptions-item label="套餐价格" v-if="postDetail.postType === 2">
            {{ postDetail.packagePrice ? '¥' + postDetail.packagePrice : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="个人小店链接" v-if="postDetail.postType === 2">{{ postDetail.shopUrl || '-' }}</el-descriptions-item>
          <el-descriptions-item label="帖子描述" :span="2">
            <div v-html="postDetail.description"></div>
          </el-descriptions-item>
        </el-descriptions>
        
        <!-- 图片展示 -->
        <div v-if="postDetail.imageInfoList && postDetail.imageInfoList.length > 0" class="image-section">
          <h4>帖子图片</h4>
          <div class="image-gallery">
            <el-image 
              v-for="(img, index) in postDetail.imageInfoList" 
              :key="index"
              :src="img.storagePath" 
              style="width: 150px; height: 120px; object-fit: cover; margin: 5px;"
              :preview-src-list="postDetail.imageInfoList.map(img => img.storagePath)">
            </el-image>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog title="内容审核" v-model="auditDialogVisible" width="600px">
      <el-form :model="auditForm" :rules="auditRules" ref="auditFormRef" label-width="120px">
        <el-form-item label="审核状态" prop="auditStatus">
          <el-radio-group v-model="auditForm.auditStatus">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核规则" prop="auditRule">
          <el-select v-model="auditForm.auditRule" placeholder="请选择审核规则" style="width: 100%">
            <el-option label="通过" value="通过" />
            <el-option label="图片涉黄" value="图片涉黄" />
            <el-option label="文案敏感词" value="文案敏感词" />
            <el-option label="违规内容" value="违规内容" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="拒绝原因" prop="rejectReason" v-if="auditForm.auditStatus === 2">
          <el-input 
            v-model="auditForm.rejectReason" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入拒绝原因，详细说明问题">
          </el-input>
        </el-form-item>
        <el-form-item label="扩展信息" prop="extInfo">
          <el-input 
            v-model="auditForm.extInfo" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入扩展信息，如违规图片ID、敏感词位置等">
          </el-input>
        </el-form-item>
        <el-form-item label="审核时间" prop="auditTime">
          <el-date-picker
            v-model="auditForm.auditTime"
            type="datetime"
            placeholder="请选择审核完成时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%">
          </el-date-picker>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="auditDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAudit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import contentAuditApi from '../api/contentAudit'

const loading = ref(false)
const postList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const auditDialogVisible = ref(false)
const debugInfoVisible = ref(false)
const debugData = ref('')
const postDetail = ref(null)
const auditFormRef = ref(null)
const currentPost = ref(null)

// 搜索表单
const searchForm = reactive({
  statusCode: '' // 修改：将初始值改为 null 或 undefined，避免空字符串干扰
})

// 审核表单
const auditForm = reactive({
  id: null,
  auditStatus: 0,
  auditRule: '',
  rejectReason: '',
  extInfo: '',
  auditTime: ''
})

// 获取帖子列表
const fetchPostList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      // 修改：简化条件判断，只检查 null 和 undefined，确保数值 0 能被正确传递
      statusCode: searchForm.statusCode !== null && searchForm.statusCode !== undefined ? searchForm.statusCode : undefined
    }
    
    console.log('发送到后端的参数:', params)

    const res = await contentAuditApi.getContentAuditList(params)
    console.log('帖子列表API返回:', res)

    if (res && res.hasOwnProperty('list')) {
      postList.value = res.list || []
      total.value = res.total || 0
    } else if (res && res.hasOwnProperty('rows')) {
      postList.value = res.rows || []
      total.value = res.total || 0
    } else {
      postList.value = []
      total.value = 0
    }

    ElMessage.success('帖子列表获取成功')
  } catch (error) {
    console.error('获取帖子列表失败:', error)
    ElMessage.error('获取帖子列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchPostList()
})

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchPostList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.statusCode = ''
  currentPage.value = 1
  fetchPostList()
}

// 分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  fetchPostList()
}

// 当前页变化
const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchPostList()
}

// 查看帖子详情
const handleView = async (row) => {
  console.log('查看帖子详情，row:', row)
  if (!row || !row.id) {
    ElMessage.error('无效的帖子信息')
    return
  }
  
  try {
    const res = await contentAuditApi.getContentAuditById(row.id)
    console.log('获取帖子详情返回:', res)
    if (res && res.code === 200) {
      postDetail.value = res.data
      detailDialogVisible.value = true
    } else {
      ElMessage.error(res.message || '获取帖子详情失败')
    }
  } catch (error) {
    console.error('获取帖子详情失败:', error)
    ElMessage.error('获取帖子详情失败，请稍后重试')
  }
}

// 审核帖子
const handleAudit = (row) => {
  currentPost.value = row
  auditForm.id = row.auditId
  auditForm.auditStatus = 0
  auditForm.auditRule = ''
  auditForm.rejectReason = ''
  auditForm.extInfo = ''
  auditForm.auditTime = ''
  auditDialogVisible.value = true
}

// 显示调试信息
const showDebugInfo = (rowData) => {
  // 格式化数据以便显示
  const formattedData = {
    原始数据: JSON.stringify(rowData, null, 2)
  }
  
  debugData.value = formattedData.原始数据
  debugInfoVisible.value = true
  console.log('调试信息:', rowData)
}

// 提交审核结果
const submitAudit = async () => {
  if (!auditFormRef.value) return

  await auditFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const res = await contentAuditApi.submitAuditResult(auditForm)
        if (res.code === 200) {
          ElMessage.success('审核提交成功')
          auditDialogVisible.value = false
          fetchPostList()
        } else {
          ElMessage.error(res.message || '审核提交失败')
        }
      } catch (error) {
        console.error('审核提交失败:', error)
        ElMessage.error('审核提交失败，请稍后重试')
      }
    }
  })
}

// 格式化帖子状态
const formatStatus = (status) => {
  const statusMap = {
    0: '待审核',
    1: '通过',
    2: '拒绝'
  }
  return statusMap[status] || '未知状态'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    0: 'warning',   // 待审核
    1: 'success',   // 通过
    2: 'danger'     // 拒绝
  }
  return typeMap[status] || 'info'
}

// 获取状态标签类型
const getPostStatusTagType = (status) => {
  const typeMap = {
    0: 'info',//草稿
    1: 'warning',   // 待审核
    2: 'success',   // 通过
    3: 'danger'     // 拒绝
  }
  return typeMap[status] || 'info'
}

// 格式化帖子详情弹窗中的帖子状态 (0=草稿，1=待审核，2=已发布，3=已下架)
const formatPostStatus = (status) => {
  const statusMap = {
    0: '草稿',
    1: '待审核',
    2: '已发布',
    3: '已下架'
  }
  return statusMap[status] || '未知状态'
}

// 格式化日期
function formatDate(date) {
  if (!date) return '-'
  try {
    const d = new Date(date)
    const pad = (n) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
  } catch (e) {
    return String(date)
  }
}
</script>

<style scoped>
.content-audit-container {
  width: 100%;
}

.content-audit-header {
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

.post-detail {
  padding: 20px 0;
}

.post-detail :deep(.el-descriptions__label) {
  font-weight: 600;
  color: #606266;
}

.post-detail :deep(.el-descriptions__content) {
  color: #303133;
}

.dialog-footer {
  text-align: right;
}

.debug-info {
  max-height: 400px;
  overflow-y: auto;
}

.image-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.image-section h4 {
  margin-bottom: 15px;
  color: #606266;
}

.image-gallery {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
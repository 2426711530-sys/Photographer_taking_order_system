<template>
  <div class="package-container">
    <div class="package-header">
      <h2>套餐管理</h2>
      <el-button type="primary" @click="handleAdd">添加套餐</el-button>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="套餐标题">
          <el-input v-model="searchForm.title" placeholder="请输入套餐标题"></el-input>
        </el-form-item>
        <el-form-item label="摄影师">
          <el-input v-model="searchForm.photographer" placeholder="请输入摄影师"></el-input>
        </el-form-item>
        <el-form-item label="状态" style="width: 200px;">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="2" />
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
      <el-table v-loading="loading" :data="packageList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="title" label="套餐标题" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="套餐价格" width="120">
          <template #default="scope">
            <span class="price">¥{{ formatPrice(scope.row.price) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="原价" width="120">
          <template #default="scope">
            <span class="original-price">¥{{ formatPrice(scope.row.originalPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ formatStatus(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="photographer" label="摄影师" width="120"></el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <el-button size="small" @click="handleView(scope.row)">查看详情</el-button>
            <el-button size="small" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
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

    <!-- 套餐详情对话框 -->
    <el-dialog title="套餐详情" v-model="detailDialogVisible" width="800px">
      <div v-if="packageDetail" class="package-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="套餐标题">{{ packageDetail.title }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(packageDetail.status)">
              {{ formatStatus(packageDetail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="套餐价格">¥{{ formatPrice(packageDetail.price) }}</el-descriptions-item>
          <el-descriptions-item label="原价">¥{{ formatPrice(packageDetail.originalPrice) }}</el-descriptions-item>
          <el-descriptions-item label="有效天数">{{ packageDetail.validDays }}天</el-descriptions-item>
          <el-descriptions-item label="适用人数">{{ packageDetail.minPeople }}-{{ packageDetail.maxPeople }}人</el-descriptions-item>
          <el-descriptions-item label="排序">{{ packageDetail.sortOrder }}</el-descriptions-item>
          <el-descriptions-item label="标签">{{ packageDetail.tags || '-' }}</el-descriptions-item>
          <el-descriptions-item label="摄影师">{{ packageDetail.photographer }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDate(packageDetail.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDate(packageDetail.updateTime) }}</el-descriptions-item>
          <el-descriptions-item label="套餐描述" :span="2">
            <div class="package-description" v-html="packageDetail.description"></div>
          </el-descriptions-item>
          <el-descriptions-item label="封面图片" :span="2">
            <el-image 
              :src="packageDetail.coverImage" 
              style="width: 100px; height: 100px;"
              fit="cover"
              :preview-src-list="[packageDetail.coverImage]">
              <template #error>
                <div class="image-slot">
                  <el-icon><icon-picture /></el-icon>
                </div>
              </template>
            </el-image>
          </el-descriptions-item>
          <el-descriptions-item label="套餐图片" :span="2">
            <div class="image-list">
              <el-image 
                v-for="(image, index) in packageDetail.imageList" 
                :key="index"
                :src="image" 
                style="width: 100px; height: 100px; margin-right: 10px;"
                fit="cover"
                :preview-src-list="packageDetail.imageList">
                <template #error>
                  <div class="image-slot">
                    <el-icon><icon-picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 编辑套餐对话框 -->
    <el-dialog :title="dialogType === 'add' ? '添加套餐' : '编辑套餐'" v-model="dialogVisible" width="800px">
      <el-form :model="packageForm" :rules="packageRules" ref="packageFormRef" label-width="100px">
        <el-form-item label="套餐标题" prop="title">
          <el-input v-model="packageForm.title" placeholder="请输入套餐标题"></el-input>
        </el-form-item>
        <el-form-item label="套餐描述" prop="description">
          <el-input type="textarea" v-model="packageForm.description" placeholder="请输入套餐描述"></el-input>
        </el-form-item>
        <el-form-item label="套餐价格" prop="price">
          <el-input-number v-model="packageForm.price" :min="0" controls-position="right"></el-input-number>
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="packageForm.originalPrice" :min="0" controls-position="right"></el-input-number>
        </el-form-item>
        <el-form-item label="有效天数" prop="validDays">
          <el-input-number v-model="packageForm.validDays" :min="1" controls-position="right"></el-input-number>
        </el-form-item>
        <el-form-item label="适用人数" required>
          <el-col :span="11">
            <el-form-item prop="minPeople">
              <el-input-number v-model="packageForm.minPeople" :min="1" controls-position="right"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col class="text-center" :span="2">-</el-col>
          <el-col :span="11">
            <el-form-item prop="maxPeople">
              <el-input-number v-model="packageForm.maxPeople" :min="1" controls-position="right"></el-input-number>
            </el-form-item>
          </el-col>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="packageForm.sortOrder" :min="0" controls-position="right"></el-input-number>
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-input v-model="packageForm.tags" placeholder="请输入标签，多个标签用逗号分隔"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="packageForm.status" placeholder="请选择状态">
            <el-option label="草稿" :value="0" />
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <el-upload
            class="avatar-uploader"
            :http-request="customCoverImageUpload"
            :show-file-list="false"
            :on-success="handleCoverImageSuccess"
            :before-upload="beforeCoverImageUpload">
            <img v-if="packageForm.coverImage" :src="packageForm.coverImage" class="avatar">
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="套餐图片" prop="imageList">
          <el-upload
            :http-request="customImageListUpload"
            list-type="picture-card"
            :on-preview="handlePictureCardPreview"
            :on-success="handleImageListSuccess"
            :on-remove="handleImageListRemove"
            :file-list="imageFileList">
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPackage">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Picture as IconPicture } from '@element-plus/icons-vue'
import packageApi from '../api/package'
import uploadApi from '../api/upload'

const loading = ref(false)
const packageList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const detailDialogVisible = ref(false)
const packageDetail = ref(null)
const packageFormRef = ref(null)
const imageFileList = ref([])

// 搜索表单
const searchForm = reactive({
  title: '',
  photographer: '',
  status: ''
})

// 套餐表单
const packageForm = reactive({
  id: null,
  title: '',
  description: '',
  coverImage: null,
  imageList: [],
  price: 0,
  originalPrice: 0,
  status: 0,
  sortOrder: 0,
  validDays: 30,
  minPeople: 1,
  maxPeople: 10,
  tags: ''
})

// 表单验证规则
const packageRules = {
  title: [
    { required: true, message: '请输入套餐标题', trigger: 'blur' },
    { max: 255, message: '套餐标题长度不能超过255个字符', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入套餐价格', trigger: 'blur' },
    { type: 'number', min: 0, message: '套餐价格不能小于0', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入套餐描述', trigger: 'blur' }
  ],
  minPeople: [
    { required: true, message: '请输入最低人数', trigger: 'blur' },
    { type: 'number', min: 1, message: '最低人数不能小于1', trigger: 'blur' }
  ],
  maxPeople: [
    { required: true, message: '请输入最高人数', trigger: 'blur' },
    { type: 'number', min: 1, message: '最高人数不能小于1', trigger: 'blur' }
  ]
}

// 获取套餐列表
const fetchPackageList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      title: searchForm.title || undefined,
      photographer: searchForm.photographer || undefined,
      status: searchForm.status !== '' ? searchForm.status : undefined
    }

    const res = await packageApi.getPackageList(params)
    console.log('套餐列表API返回:', res)

    if (res && res.hasOwnProperty('list')) {
      packageList.value = res.list || []
      total.value = res.total || 0
    } else if (res && res.hasOwnProperty('rows')) {
      packageList.value = res.rows || []
      total.value = res.total || 0
    } else {
      packageList.value = []
      total.value = 0
    }

    ElMessage.success('套餐列表获取成功')
  } catch (error) {
    console.error('获取套餐列表失败:', error)
    ElMessage.error('获取套餐列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchPackageList()
})

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchPackageList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.title = ''
  searchForm.photographer = ''
  searchForm.status = ''
  currentPage.value = 1
  fetchPackageList()
}

// 分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  fetchPackageList()
}

// 当前页变化
const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchPackageList()
}

// 查看套餐详情
const handleView = async (row) => {
  try {
    const res = await packageApi.getPackageById(row.id)
    if (res.code === 200) {
      packageDetail.value = res.data
      detailDialogVisible.value = true
    } else {
      ElMessage.error(res.message || '获取套餐详情失败')
    }
  } catch (error) {
    console.error('获取套餐详情失败:', error)
    ElMessage.error('获取套餐详情失败，请稍后重试')
  }
}

// 编辑套餐
const handleEdit = async (row) => {
  try {
    const res = await packageApi.getPackageById(row.id)
    if (res.code === 200) {
      const data = res.data
      Object.assign(packageForm, data)
      imageFileList.value = data.imageList?.map((url, index) => ({
        name: `image_${index}.jpg`,
        url: url
      })) || []
      dialogType.value = 'edit'
      dialogVisible.value = true
    } else {
      ElMessage.error(res.message || '获取套餐信息失败')
    }
  } catch (error) {
    console.error('获取套餐信息失败:', error)
    ElMessage.error('获取套餐信息失败，请稍后重试')
  }
}

// 添加套餐
const handleAdd = () => {
  // 重置表单
  Object.assign(packageForm, {
    id: null,
    title: '',
    description: '',
    coverImage: null,
    imageList: [],
    price: 0,
    originalPrice: 0,
    status: 0,
    sortOrder: 0,
    validDays: 30,
    minPeople: 1,
    maxPeople: 10,
    tags: ''
  })
  imageFileList.value = []
  dialogType.value = 'add'
  dialogVisible.value = true
}

// 删除套餐
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除套餐"${row.title}"吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      const res = await packageApi.deletePackage(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchPackageList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      console.error('删除套餐失败:', error)
      ElMessage.error('删除套餐失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 提交套餐表单
const submitPackage = () => {
  packageFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (dialogType.value === 'add') {
          res = await packageApi.addPackage(packageForm)
        } else {
          res = await packageApi.updatePackage(packageForm)
        }
        
        if (res.code === 200) {
          ElMessage.success(`${dialogType.value === 'add' ? '添加' : '更新'}套餐成功`)
          dialogVisible.value = false
          fetchPackageList()
        } else {
          ElMessage.error(res.message || `${dialogType.value === 'add' ? '添加' : '更新'}套餐失败`)
        }
      } catch (error) {
        console.error(`${dialogType.value === 'add' ? '添加' : '更新'}套餐失败:`, error)
        ElMessage.error(`${dialogType.value === 'add' ? '添加' : '更新'}套餐失败，请稍后重试`)
      }
    }
  })
}

// 处理封面图片上传成功
const handleCoverImageSuccess = (response, uploadFile) => {
  if (response.code === 200) {
    packageForm.coverImage = response.data.url
  } else {
    ElMessage.error(response.message || '上传封面图片失败')
  }
}

// 处理套餐图片上传成功
const handleImageListSuccess = (response, uploadFile) => {
  if (response.code === 200) {
    packageForm.imageList.push(response.data.url)
  } else {
    ElMessage.error(response.message || '上传套餐图片失败')
  }
}

// 自定义封面图片上传请求
const customCoverImageUpload = async (options) => {
  const { file, onSuccess, onError, onProgress } = options
  
  const formData = new FormData()
  formData.append('fill', file)
  formData.append('folder', 'package') // 指定上传文件夹
  
  try {
    const response = await uploadApi.uploadFile(formData)
    onSuccess(response, file)
  } catch (error) {
    onError(error)
    ElMessage.error('上传封面图片失败: ' + (error.message || '未知错误'))
  }
}

// 自定义套餐图片上传请求
const customImageListUpload = async (options) => {
  const { file, onSuccess, onError } = options
  
  const formData = new FormData()
  formData.append('fills', file)
  formData.append('folder', 'package') // 指定上传文件夹
  
  try {
    const response = await uploadApi.uploadMultiFile(formData)
    // 多文件上传返回数组，取第一个
    if (response.code === 200 && response.data.length > 0) {
      onSuccess(response, file)
    } else {
      onError(new Error('上传失败'))
      ElMessage.error(response.message || '上传套餐图片失败')
    }
  } catch (error) {
    onError(error)
    ElMessage.error('上传套餐图片失败: ' + (error.message || '未知错误'))
  }
}

// 处理套餐图片移除
const handleImageListRemove = (uploadFile, uploadFiles) => {
  packageForm.imageList = uploadFiles.map(file => file.url || file.response.data.url)
}

// 封面图片上传前检查
const beforeCoverImageUpload = (rawFile) => {
  if (rawFile.type !== 'image/jpeg' && rawFile.type !== 'image/png') {
    ElMessage.error('封面图片必须是 JPG 或 PNG 格式!')
    return false
  }
  return true
}

// 图片预览
const handlePictureCardPreview = (uploadFile) => {
  // 可以添加预览逻辑
}

// 格式化套餐状态
const formatStatus = (status) => {
  const statusMap = {
    0: '草稿',
    1: '上架',
    2: '下架'
  }
  return statusMap[status] || '未知状态'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    0: 'info',      // 草稿
    1: 'success',   // 上架
    2: 'danger'     // 下架
  }
  return typeMap[status] || 'info'
}

// 格式化价格
const formatPrice = (price) => {
  if (!price) return '0.00'
  return Number(price).toFixed(2)
}

// 格式化日期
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
</script>

<style scoped>
.package-container {
  width: 100%;
}

.package-header {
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

.price {
  color: #f56c6c;
  font-weight: 600;
  font-size: 14px;
}

.original-price {
  color: #909399;
  text-decoration: line-through;
  font-size: 14px;
}

.package-detail {
  padding: 20px 0;
}

.package-detail :deep(.el-descriptions__label) {
  font-weight: 600;
  color: #606266;
}

.package-detail :deep(.el-descriptions__content) {
  color: #303133;
}

.package-description {
  padding: 10px 0;
}

.package-description :deep(p) {
  margin: 10px 0;
  line-height: 1.6;
}

.package-description :deep(ul) {
  margin: 10px 0;
  padding-left: 20px;
}

.package-description :deep(li) {
  margin: 5px 0;
  line-height: 1.6;
}

.dialog-footer {
  text-align: right;
}

.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
}
</style>
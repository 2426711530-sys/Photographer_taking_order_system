<template>
  <div class="category-container">
    <div class="category-header">
      <h2>分类管理</h2>
      <el-button type="primary" @click="handleAdd">新增分类</el-button>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="分类名称">
          <el-input v-model="searchForm.categoryName" placeholder="请输入分类名称"></el-input>
        </el-form-item>
        <el-form-item label="分类编码">
          <el-input v-model="searchForm.categoryCode" placeholder="请输入分类编码"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.isEnabled" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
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
      <el-table v-loading="loading" :data="categoryList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="categoryName" label="分类名称" width="150"></el-table-column>
        <el-table-column prop="categoryCode" label="分类编码" width="150"></el-table-column>
        <el-table-column label="封面图片" width="120">
          <template #default="scope">
            <el-image 
              v-if="scope.row.coverImage" 
              :src="scope.row.coverImage" 
              style="width: 60px; height: 40px; object-fit: cover;"
              :preview-src-list="[scope.row.coverImage]">
            </el-image>
            <span v-else class="no-image">无图片</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="分类描述" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isEnabled === 1 ? 'success' : 'danger'">
              {{ scope.row.isEnabled === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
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

    <!-- 添加/编辑分类对话框 -->
    <el-dialog :title="dialogType === 'add' ? '新增分类' : '编辑分类'" v-model="dialogVisible" width="600px">
      <el-form :model="categoryForm" :rules="categoryRules" ref="categoryFormRef" label-width="100px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="categoryForm.categoryName" placeholder="请输入分类名称"></el-input>
        </el-form-item>
        <el-form-item label="分类编码" prop="categoryCode">
          <el-input v-model="categoryForm.categoryCode" placeholder="请输入分类编码"></el-input>
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <el-input v-model="categoryForm.coverImage" placeholder="请输入封面图片URL"></el-input>
        </el-form-item>
        <el-form-item label="分类描述" prop="description">
          <el-input v-model="categoryForm.description" type="textarea" :rows="3" placeholder="请输入分类描述"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="isEnabled" v-if="dialogType === 'edit'">
          <el-select v-model="categoryForm.isEnabled" placeholder="请选择状态">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import categoryApi from '../api/category'

const loading = ref(false)
const categoryList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const categoryFormRef = ref(null)

// 搜索表单
const searchForm = reactive({
  categoryName: '',
  categoryCode: '',
  isEnabled: ''
})

// 分类表单
const categoryForm = reactive({
  id: null,
  categoryName: '',
  categoryCode: '',
  coverImage: '',
  description: '',
  isEnabled: 1
})

// 表单验证规则
const categoryRules = {
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ],
  categoryCode: [
    { required: true, message: '请输入分类编码', trigger: 'blur' }
  ],
  description: [
    { max: 50, message: '分类描述不能超过50个字符', trigger: 'blur' }
  ]
}

// 获取分类列表
const fetchCategoryList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      categoryName: searchForm.categoryName || undefined,
      categoryCode: searchForm.categoryCode || undefined,
      isEnabled: searchForm.isEnabled !== '' ? searchForm.isEnabled : undefined
    }

    const res = await categoryApi.getCategoryList(params)
    console.log('分类列表API返回:', res)

    if (res && res.hasOwnProperty('list')) {
      categoryList.value = res.list || []
      total.value = res.total || 0
    } else if (res && res.hasOwnProperty('rows')) {
      categoryList.value = res.rows || []
      total.value = res.total || 0
    } else {
      categoryList.value = []
      total.value = 0
    }

    ElMessage.success('分类列表获取成功')
  } catch (error) {
    console.error('获取分类列表失败:', error)
    ElMessage.error('获取分类列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchCategoryList()
})

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchCategoryList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.categoryName = ''
  searchForm.categoryCode = ''
  searchForm.isEnabled = ''
  currentPage.value = 1
  fetchCategoryList()
}

// 分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  fetchCategoryList()
}

// 当前页变化
const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchCategoryList()
}

// 添加分类
const handleAdd = () => {
  dialogType.value = 'add'
  categoryForm.id = null
  categoryForm.categoryName = ''
  categoryForm.categoryCode = ''
  categoryForm.coverImage = ''
  categoryForm.description = ''
  categoryForm.isEnabled = 1
  dialogVisible.value = true
}

// 编辑分类
const handleEdit = (row) => {
  dialogType.value = 'edit'
  categoryForm.id = row.id
  categoryForm.categoryName = row.categoryName
  categoryForm.categoryCode = row.categoryCode
  categoryForm.coverImage = row.coverImage
  categoryForm.description = row.description
  categoryForm.isEnabled = row.isEnabled
  dialogVisible.value = true
}

// 删除分类
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该分类吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await categoryApi.deleteCategory(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchCategoryList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      console.error('删除分类失败:', error)
      ElMessage.error('删除分类失败，请稍后重试')
    }
  }).catch(() => {})
}

// 提交表单
const submitForm = async () => {
  if (!categoryFormRef.value) return

  await categoryFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (dialogType.value === 'add') {
          res = await categoryApi.addCategory(categoryForm)
        } else {
          res = await categoryApi.updateCategory(categoryForm)
        }

        if (res.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '添加成功' : '更新成功')
          dialogVisible.value = false
          fetchCategoryList()
        } else {
          ElMessage.error(res.message || (dialogType.value === 'add' ? '添加失败' : '更新失败'))
        }
      } catch (error) {
        console.error(dialogType.value === 'add' ? '添加分类失败:' : '更新分类失败:', error)
        ElMessage.error((dialogType.value === 'add' ? '添加' : '更新') + '分类失败，请稍后重试')
      }
    }
  })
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
.category-container {
  width: 100%;
}

.category-header {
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

.no-image {
  color: #909399;
  font-size: 12px;
}

.dialog-footer {
  text-align: right;
}
</style>

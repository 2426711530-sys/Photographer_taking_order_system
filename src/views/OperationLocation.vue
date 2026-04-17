<template>
  <div class="operation-location-container">
    <div class="page-header">
      <h2>运营位置管理</h2>
      <el-button type="primary" @click="handleAdd">新增位置</el-button>
    </div>

    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="位置名称">
          <el-input v-model="searchForm.name" placeholder="请输入位置名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table v-loading="loading" :data="filteredList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="位置名称" width="150" />
        <el-table-column prop="code" label="位置编码" width="160" />
        <el-table-column prop="city" label="城市" width="100" />
        <el-table-column prop="address" label="地址描述" min-width="220" show-overflow-tooltip />
        <el-table-column label="经纬度" width="220">
          <template #default="scope">
            {{ scope.row.latitude }}, {{ scope.row.longitude }}
          </template>
        </el-table-column>
        <el-table-column prop="radiusMeters" label="半径(米)" width="110" />
        <el-table-column prop="sort" label="排序" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="运营文案" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button
              size="small"
              :type="scope.row.status === 1 ? 'warning' : 'success'"
              @click="handleStatusChange(scope.row)"
            >
              {{ scope.row.status === 1 ? '停用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="dialogType === 'add' ? '新增运营位置' : '编辑运营位置'" v-model="dialogVisible" width="700px">
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="位置名称" prop="name">
              <el-input v-model="formData.name" placeholder="例如：观音桥" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="位置编码" prop="code">
              <el-input v-model="formData.code" placeholder="例如：guanyinqiao" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="城市" prop="city">
              <el-input v-model="formData.city" placeholder="例如：重庆" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="formData.sort" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="地址描述" prop="address">
          <el-input v-model="formData.address" placeholder="请输入地址描述" />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="纬度" prop="latitude">
              <el-input v-model="formData.latitude" placeholder="例如：29.5824250" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经度" prop="longitude">
              <el-input v-model="formData.longitude" placeholder="例如：106.5318120" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="覆盖半径" prop="radiusMeters">
              <el-input-number v-model="formData.radiusMeters" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="formData.status" style="width: 100%">
                <el-option label="启用" :value="1" />
                <el-option label="停用" :value="0" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="封面图" prop="coverImage">
          <el-input v-model="formData.coverImage" placeholder="请输入封面图 URL，可选" />
        </el-form-item>

        <el-form-item label="运营文案" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入运营文案，可选" />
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  addOperationLocation,
  getOperationLocationList,
  updateOperationLocation,
  updateOperationLocationStatus
} from '../api/operationLocation'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogType = ref('add')
const formRef = ref(null)
const locationList = ref([])

const searchForm = reactive({
  name: '',
  status: ''
})

const formData = reactive({
  id: null,
  name: '',
  code: '',
  city: '重庆',
  address: '',
  latitude: '',
  longitude: '',
  radiusMeters: 1500,
  sort: 0,
  status: 1,
  description: '',
  coverImage: ''
})

const rules = {
  name: [{ required: true, message: '请输入位置名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入位置编码', trigger: 'blur' }],
  latitude: [{ required: true, message: '请输入纬度', trigger: 'blur' }],
  longitude: [{ required: true, message: '请输入经度', trigger: 'blur' }],
  radiusMeters: [{ required: true, message: '请输入覆盖半径', trigger: 'change' }]
}

const filteredList = computed(() => {
  return locationList.value.filter(item => {
    const matchesName = !searchForm.name || (item.name || '').includes(searchForm.name.trim())
    const matchesStatus = searchForm.status === '' || item.status === searchForm.status
    return matchesName && matchesStatus
  })
})

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getOperationLocationList()
    if (res.code === 200) {
      locationList.value = res.data || []
    } else {
      ElMessage.error(res.message || '获取运营位置列表失败')
    }
  } catch (error) {
    console.error('获取运营位置列表失败:', error)
    ElMessage.error('获取运营位置列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchList()
})

const resetFormData = () => {
  formData.id = null
  formData.name = ''
  formData.code = ''
  formData.city = '重庆'
  formData.address = ''
  formData.latitude = ''
  formData.longitude = ''
  formData.radiusMeters = 1500
  formData.sort = 0
  formData.status = 1
  formData.description = ''
  formData.coverImage = ''
}

const handleAdd = () => {
  dialogType.value = 'add'
  resetFormData()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  formData.id = row.id
  formData.name = row.name || ''
  formData.code = row.code || ''
  formData.city = row.city || '重庆'
  formData.address = row.address || ''
  formData.latitude = row.latitude ?? ''
  formData.longitude = row.longitude ?? ''
  formData.radiusMeters = row.radiusMeters ?? 1500
  formData.sort = row.sort ?? 0
  formData.status = row.status ?? 1
  formData.description = row.description || ''
  formData.coverImage = row.coverImage || ''
  dialogVisible.value = true
}

const handleSearch = () => {}

const resetSearch = () => {
  searchForm.name = ''
  searchForm.status = ''
}

const handleStatusChange = async (row) => {
  const nextStatus = row.status === 1 ? 0 : 1
  const actionText = nextStatus === 1 ? '启用' : '停用'
  try {
    await ElMessageBox.confirm(`确认${actionText}位置“${row.name}”吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await updateOperationLocationStatus(row.id, nextStatus)
    if (res.code === 200) {
      ElMessage.success(`${actionText}成功`)
      fetchList()
    } else {
      ElMessage.error(res.message || `${actionText}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${actionText}位置失败:`, error)
    }
  }
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    const payload = {
      ...formData,
      latitude: Number(formData.latitude),
      longitude: Number(formData.longitude)
    }
    try {
      const res = dialogType.value === 'add'
        ? await addOperationLocation(payload)
        : await updateOperationLocation(payload)
      if (res.code === 200) {
        ElMessage.success(dialogType.value === 'add' ? '新增成功' : '更新成功')
        dialogVisible.value = false
        fetchList()
      } else {
        ElMessage.error(res.message || '保存失败')
      }
    } catch (error) {
      console.error('保存运营位置失败:', error)
      ElMessage.error('保存运营位置失败')
    }
  })
}
</script>

<style scoped>
.operation-location-container {
  width: 100%;
}

.page-header {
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
  flex-wrap: wrap;
}
</style>

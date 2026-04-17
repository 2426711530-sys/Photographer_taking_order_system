<template>
  <div class="user-container">
    <div class="user-header">
      <h2>用户管理</h2>
      <el-button type="primary" @click="handleAdd">添加用户</el-button>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px;">
            <el-option label="正常" :value="0" />
            <el-option label="禁用" :value="1" />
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
      <el-table v-loading="loading" :data="userList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <!-- 替换原来的头像列 -->
        <el-table-column prop="wxAvatar" label="头像">
          <template #default="scope">
            <el-image :src="scope.row.wxAvatar" style="width: 40px; height: 40px; border-radius: 50%;" fit="cover"
              :preview-src-list="[scope.row.wxAvatar]" preview-teleported lazy>
              <template #error>
                <div class="image-slot">
                  <el-icon>
                    <User />
                  </el-icon>
                </div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="wxNickname" label="昵称"></el-table-column>
        <el-table-column prop="phone" label="手机号"></el-table-column>
        <el-table-column prop="openid" label="OpenID" min-width="160" show-overflow-tooltip></el-table-column>
        <el-table-column prop="unionid" label="UnionID" min-width="160" show-overflow-tooltip></el-table-column>
        <el-table-column prop="roleNames" label="角色"></el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
              {{ scope.row.status === 0 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column prop="lastLoginTime" label="最近登录" width="180"></el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination background layout="total, sizes, prev, pager, next, jumper" :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]" :page-size="pageSize" :total="total" @size-change="handleSizeChange"
          @current-change="handleCurrentChange">
        </el-pagination>
      </div>
    </el-card>
    <!-- 添加/编辑用户对话框 -->
    <el-dialog :title="dialogType === 'add' ? '添加用户' : '编辑用户'" v-model="dialogVisible" width="500px">
      <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="dialogType === 'add'">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname" placeholder="请输入昵称"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号"></el-input>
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
import { ElMessage } from 'element-plus'
import { getUserList, addUser, updateUser, deleteUser } from '../api/user'

const loading = ref(false)
const userList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const userFormRef = ref(null)

// 搜索表单
const searchForm = reactive({
  phone: '',
  status: ''
})

// 用户表单
const userForm = reactive({
  id: null,
  username: '',
  password: '',
  nickname: '',
  phone: '',
  roleNames: '',
  wxAvatar: '',
  wxNickname: '',
  wxOpenid: '',
  wxUnionid: '',
})

// 表单验证规则
const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度应在3~20个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应在6~20个字符之间', trigger: 'blur' }
  ],
  nickname: [
    { max: 50, message: '昵称不能超过50个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^\d{11}$/, message: '手机号必须为11位数字', trigger: 'blur' }
  ]
}

// 获取用户列表
const fetchUserList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      phone: searchForm.phone && searchForm.phone.trim() !== '' ? searchForm.phone.trim() : undefined,
      status: (searchForm.status !== '' && searchForm.status !== null && searchForm.status !== undefined) ? searchForm.status : undefined
    }

    const res = await getUserList(params)
    console.log('用户列表API返回:', res)

    // 根据实际返回的数据结构调整处理逻辑
    if (res && res.hasOwnProperty('list')) {
      // 处理后端返回格式: {list: [...], total: 5, ...}
      userList.value = res.list || []
      total.value = res.total || 0
    } else if (res && res.hasOwnProperty('rows')) {
      // 处理另一种可能的格式: {rows: [...], total: 5, ...}
      userList.value = res.rows || []
      total.value = res.total || 0
    } else {
      userList.value = []
      total.value = 0
    }

    ElMessage.success('用户列表获取成功')
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchUserList()
})

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchUserList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.phone = ''
  searchForm.status = ''
  currentPage.value = 1
  fetchUserList()
}

// 分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  fetchUserList()
}

// 当前页变化
const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchUserList()
}

// 添加用户
const handleAdd = () => {
  dialogType.value = 'add'
  userForm.id = null
  userForm.username = ''
  userForm.password = ''
  userForm.nickname = ''
  userForm.phone = ''
  dialogVisible.value = true
}

// 编辑用户
const handleEdit = (row) => {
  dialogType.value = 'edit'
  userForm.id = row.id
  userForm.username = row.username
  userForm.password = '' // 编辑时不需要填写密码
  userForm.nickname = row.nickname
  userForm.phone = row.phone
  dialogVisible.value = true
}

// 删除用户
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteUser(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchUserList()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch (error) {
      console.error('删除用户失败:', error)
      ElMessage.error('删除用户失败，请稍后重试')
    }
  }).catch(() => { })
}

// 提交表单
const submitForm = async () => {
  if (!userFormRef.value) return

  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (dialogType.value === 'add') {
          res = await addUser(userForm)
        } else {
          // 编辑时移除密码字段
          const { password, ...updateData } = userForm
          res = await updateUser(updateData)
        }

        if (res.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '添加成功' : '更新成功')
          dialogVisible.value = false
          fetchUserList()
        } else {
          ElMessage.error(res.msg || (dialogType.value === 'add' ? '添加失败' : '更新失败'))
        }
      } catch (error) {
        console.error(dialogType.value === 'add' ? '添加用户失败:' : '更新用户失败:', error)
        ElMessage.error((dialogType.value === 'add' ? '添加' : '更新') + '用户失败，请稍后重试')
      }
    }
  })
}
</script>

<style scoped>
.user-container {
  width: 100%;
}

.user-header {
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

/* 头像相关样式 */
.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 14px;
}

.image-slot .el-icon {
  font-size: 20px;
}
</style>
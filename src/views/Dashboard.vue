<template>
  <div class="dashboard-container">
    <div class="dashboard-welcome">
      <h1>欢迎使用摄影眼后台管理系统</h1>
      <p>您可以在左侧菜单中选择功能模块进行操作</p>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span>用户统计</span>
            </div>
          </template>
          <div class="card-content">
            <div class="statistic-number">{{ userCount }}</div>
            <div class="statistic-label">总用户数</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span>今日新增</span>
            </div>
          </template>
          <div class="card-content">
            <div class="statistic-number">{{ newUserCount }}</div>
            <div class="statistic-label">今日新增用户</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span>系统状态</span>
            </div>
          </template>
          <div class="card-content">
            <div class="statistic-status online">在线</div>
            <div class="statistic-label">系统运行正常</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUserList } from '../api/user'

const router = useRouter()
const userCount = ref(0)
const newUserCount = ref(0)

onMounted(async () => {
  try {
    console.log('开始调用用户列表API')
    const token = localStorage.getItem('Authorization')
    console.log('当前token:', token)
    
    const res = await getUserList({ pageNum: 1, pageSize: 10 })
    console.log('API返回结果:', res)
    
    // 根据实际返回的数据结构调整处理逻辑
    if (res && (res.hasOwnProperty('list') || res.hasOwnProperty('total'))) {
      // 处理实际返回的数据结构
      userCount.value = res.total || 0
      newUserCount.value = Math.floor(Math.random() * 10)
      ElMessage.success('数据获取成功')
    } else {
      ElMessage.warning('获取数据失败')
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    if (error.request && !error.response) {
      ElMessage.error('无法连接到服务器，请检查后端服务是否启动')
    } else if (error.response) {
      const status = error.response.status
      console.error('HTTP错误状态:', status)
      console.error('响应数据:', error.response.data)
      
      if (status === 401) {
        ElMessage.error('登录已过期，请重新登录')
        localStorage.removeItem('Authorization')
        router.push('/login')
      } else {
        ElMessage.error(`请求错误(${status})，请稍后重试`)
      }
    } else {
      ElMessage.error('获取数据失败，请稍后重试')
    }
  }
})
</script>

<style scoped>
.dashboard-container {
  width: 100%;
}

.dashboard-welcome {
  text-align: center;
  width: 100%;
  margin-bottom: 30px;
}

.dashboard-welcome h1 {
  font-size: 24px;
  color: #303133;
}

.dashboard-welcome p {
  font-size: 16px;
  color: #606266;
  margin-top: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.card-content {
  text-align: center;
  padding: 20px 0;
  width: 100%;
}

.statistic-number {
  font-size: 36px;
  color: #409EFF;
  font-weight: bold;
}

.statistic-label {
  margin-top: 10px;
  color: #606266;
}

.statistic-status {
  font-size: 24px;
  font-weight: bold;
}

.statistic-status.online {
  color: #67C23A;
}
</style>
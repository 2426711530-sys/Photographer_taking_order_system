<template>
  <el-container class="app-container">
    <el-aside width="220px" class="sidebar">
      <div class="sidebar-header">
        <h2>摄影平台后台管理</h2>
      </div>
      <el-menu
        router
        :default-active="$route.path"
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <el-icon><Menu /></el-icon>
          <span>首页</span>
        </el-menu-item>

        <el-menu-item index="/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>

        <el-menu-item index="/photographer">
          <el-icon><Camera /></el-icon>
          <span>摄影师管理</span>
        </el-menu-item>

        <el-menu-item index="/order">
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </el-menu-item>

        <el-menu-item index="/contentAudit">
          <el-icon><Checked /></el-icon>
          <span>内容审核管理</span>
        </el-menu-item>

        <el-menu-item index="/package">
          <el-icon><Box /></el-icon>
          <span>套餐管理</span>
        </el-menu-item>

        <el-menu-item index="/category">
          <el-icon><CollectionTag /></el-icon>
          <span>分类管理</span>
        </el-menu-item>

        <el-menu-item index="/operation-location">
          <el-icon><Location /></el-icon>
          <span>运营位置管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container class="content-container">
      <el-header class="header">
        <div class="header-right">
          <span class="welcome-text">欢迎你，管理员</span>
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              <el-avatar size="small">
                管
              </el-avatar>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Box,
  Camera,
  Checked,
  CollectionTag,
  Document,
  Location,
  Menu,
  User
} from '@element-plus/icons-vue'
import { logout } from '../api/user'

const router = useRouter()

const handleCommand = async (command) => {
  if (command !== 'logout') return
  try {
    await logout()
    ElMessage.success('退出登录成功')
  } catch (error) {
    console.error('退出登录失败:', error)
  } finally {
    localStorage.removeItem('Authorization')
    router.push('/login')
  }
}
</script>

<style scoped>
.app-container {
  width: 100%;
  min-height: 100vh;
  margin: 0;
  padding: 0;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.sidebar {
  background-color: #304156;
  color: #fff;
  min-height: 100vh;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
  background-color: #263445;
}

.sidebar-menu {
  border-right: none;
  min-height: calc(100vh - 60px);
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding-right: 20px;
}

.header-right {
  display: flex;
  align-items: center;
}

.welcome-text {
  margin-right: 15px;
  color: #333;
}

.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
}

.main-content {
  padding: 20px;
  overflow: auto;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}
</style>

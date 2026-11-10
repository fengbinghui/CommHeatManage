<template>
  <div class="dashboard">
    <el-container>
      <el-header>
        <div class="header-wrapper">
          <div class="header-left">
            <el-icon class="header-logo">
              <OfficeBuilding />
            </el-icon>
            <div class="header-title">社区健康管理系统</div>
          </div>
          <div class="header-actions">
            <el-button type="text"
                       @click="goToProfile">
              <el-icon>
                <User />
              </el-icon>
              <span>个人资料</span>
            </el-button>
            <el-divider direction="vertical"></el-divider>
            <el-button type="text"
                       @click="logout">
              <el-icon>
                <SwitchButton />
              </el-icon>
              <span>退出</span>
            </el-button>
          </div>
        </div>
      </el-header>
      <el-container class="main-container">
        <el-aside width="200px">
          <el-menu :default-active="activeMenu"
                   class="el-menu-vertical"
                   router>
            <!-- 仪表盘 -->
            <el-menu-item index="/">
              <el-icon>
                <Odometer />
              </el-icon>
              <span>首页</span>
            </el-menu-item>

            <!-- 居民管理：所有已认证用户可见 -->
            <el-menu-item index="/residents">
              <el-icon>
                <UserFilled />
              </el-icon>
              <span>居民管理</span>
            </el-menu-item>

            <!-- 用户管理：仅管理员可见 -->
            <el-menu-item index="/users"
                          v-if="canViewUsers">
              <el-icon>
                <User />
              </el-icon>
              <span>用户管理</span>
            </el-menu-item>

            <!-- 健康报告：所有用户可见 -->
            <el-menu-item index="/health-reports">
              <el-icon>
                <Document />
              </el-icon>
              <span>健康报告</span>
            </el-menu-item>

            <!-- 健康通知：仅管理员可见 -->
            <el-menu-item index="/health-notifications"
                          v-if="canViewNotifications">
              <el-icon>
                <Bell />
              </el-icon>
              <span>健康通知</span>
            </el-menu-item>

            <!-- 数据统计：所有用户可见 -->
            <el-menu-item index="/stats">
              <el-icon>
                <DataLine />
              </el-icon>
              <span>数据统计</span>
            </el-menu-item>

            <!-- 高级统计：仅管理员可见 -->
            <el-menu-item index="/advanced-stats"
                          v-if="canViewAdvancedStats">
              <el-icon>
                <DataAnalysis />
              </el-icon>
              <span>高级统计</span>
            </el-menu-item>

            <!-- 数据归档：仅管理员可见 -->
            <el-menu-item index="/archive"
                          v-if="canViewArchive">
              <el-icon>
                <FolderOpened />
              </el-icon>
              <span>数据归档</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view v-slot="{ Component }">
            <transition name="fade"
                        mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { permissionManager } from '@/utils/permissionManager'

export default {
  name: 'DashboardLayout',
  data () {
    return {
      userRole: localStorage.getItem('role') || ''
    }
  },
  computed: {
    activeMenu () {
      // 匹配当前路由路径
      const path = this.$route.path
      // 处理嵌套路由的选中状态，比如 /residents/new 也应该高亮 /residents
      if (path.startsWith('/residents')) return '/residents'
      if (path === '/') return '/'
      return path
    },
    isAdmin () {
      return permissionManager.hasAdminPermission(this.userRole)
    },
    // 用户管理：仅管理员及以上可见
    canViewUsers () {
      return this.isAdmin
    },
    // 健康通知：管理员及以上可见
    canViewNotifications () {
      return this.isAdmin
    },
    // 高级统计：管理员及以上可见
    canViewAdvancedStats () {
      return this.isAdmin
    },
    // 数据归档：管理员及以上可见
    canViewArchive () {
      return this.isAdmin
    }
  },
  methods: {
    logout () {
      // 清除本地存储
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      // 显示消息
      this.$message.success('退出成功')
      // 跳转到登录页
      this.$router.push({ name: 'Login' })
    },
    goToProfile () {
      this.$router.push({ name: 'UserProfile' })
    }
  }
}
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  height: 100vh;
}

:deep(.dashboard .el-container) {
  display: flex;
  flex-direction: column;
  height: 100%;
  width: 100%;
}

.main-container {
  display: flex !important;
  flex-direction: row !important;
  flex: 1;
  height: auto !important;
}

:deep(.dashboard .el-header) {
  width: 100%;
  height: 60px;
  flex-shrink: 0;
}

:deep(.dashboard .el-aside) {
  width: 200px;
  height: auto;
  flex-shrink: 0;
  display: block;
  overflow-y: auto;
}

:deep(.dashboard .el-main) {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 24px;
  width: auto;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecef 100%);
}

.header-wrapper {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  height: 100%;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-logo {
  font-size: 24px;
  color: var(--color-primary);
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  white-space: nowrap;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

:deep(.header-actions .el-button--text) {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--color-text-regular);
  padding: 0 12px;
  font-size: 14px;
  transition: all var(--transition-base);
}

:deep(.header-actions .el-button--text:hover) {
  color: var(--color-primary);
}

.el-aside {
  background: #f8f9fb;
  overflow-y: auto;
  overflow-x: hidden;
}

.el-menu {
  border: none;
  background: transparent;
}

:deep(.el-menu-item) {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  padding: 12px 20px;
  margin: 4px 8px;
  border-radius: var(--radius-sm);
  transition: all var(--transition-base);
}

:deep(.el-menu-item .el-icon) {
  font-size: 18px;
  color: var(--color-text-secondary);
  transition: all var(--transition-base);
}

:deep(.el-menu-item:hover .el-icon) {
  color: var(--color-primary);
  transform: translateX(2px);
}

:deep(.el-menu-item.is-active) {
  background: linear-gradient(
    90deg,
    rgba(90, 123, 161, 0.1) 0%,
    transparent 100%
  );
  border-left: 3px solid var(--color-primary);
  padding-left: 17px;
}

:deep(.el-menu-item.is-active .el-icon) {
  color: var(--color-primary);
}

/* 页面过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>

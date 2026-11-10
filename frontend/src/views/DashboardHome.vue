<template>
  <div class="dashboard-content">
    <div class="page-header">
      <h3 class="page-title">
        <el-icon class="page-title-icon">
          <Odometer />
        </el-icon>
        欢迎使用社区健康管理系统
      </h3>
    </div>
    <el-row :gutter="20">
      <el-col :span="6"
              v-if="isAdmin">
        <el-card class="dashboard-card">
          <div class="card-content">
            <div class="stat-card-icon primary">
              <el-icon>
                <UserFilled />
              </el-icon>
            </div>
            <div class="card-title">居民总数</div>
            <div class="card-value">{{ stats.totalResidents || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6"
              v-if="isAdmin">
        <el-card class="dashboard-card">
          <div class="card-content">
            <div class="stat-card-icon success">
              <el-icon>
                <Document />
              </el-icon>
            </div>
            <div class="card-title">健康报告</div>
            <div class="card-value">{{ stats.totalReports || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6"
              v-if="isAdmin">
        <el-card class="dashboard-card">
          <div class="card-content">
            <div class="stat-card-icon warning">
              <el-icon>
                <Clock />
              </el-icon>
            </div>
            <div class="card-title">待审批</div>
            <div class="card-value">{{ stats.pendingApprovals || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6"
              v-if="isAdmin">
        <el-card class="dashboard-card">
          <div class="card-content">
            <div class="stat-card-icon info">
              <el-icon>
                <User />
              </el-icon>
            </div>
            <div class="card-title">活跃用户</div>
            <div class="card-value">{{ stats.activeUsers || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { statsAPI } from '@/services/api'
import { permissionManager } from '@/utils/permissionManager'

export default {
  name: 'DashboardHome',
  data () {
    return {
      stats: {},
      userRole: localStorage.getItem('role') || ''
    }
  },
  computed: {
    isAdmin () {
      return permissionManager.hasAdminPermission(this.userRole)
    }
  },
  async created () {
    await this.fetchStats()
  },
  methods: {
    async fetchStats () {
      try {
        const res = await statsAPI.getOverallStats()
        this.stats = res.data || {}
      } catch (e) {
        console.error('加载统计数据失败', e)
      }
    }
  }
}
</script>

<style scoped>
.page-header {
  margin-bottom: var(--spacing-lg);
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 var(--spacing-xs) 0;
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.page-title-icon {
  font-size: 28px;
  color: var(--color-primary);
}

.dashboard-card {
  text-align: center;
  border-radius: var(--radius-md);
  overflow: hidden;
  background: linear-gradient(135deg, var(--color-bg-card) 0%, #fafbfc 100%);
  border: 1px solid var(--color-border-extra-light);
  transition: all var(--transition-base) var(--transition-timing);
}

.dashboard-card:hover {
  box-shadow: var(--shadow-lg);
  transform: translateY(-3px);
}

.card-content {
  padding: 24px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 160px;
}

.stat-card-icon {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-bottom: var(--spacing-base);
  transition: all var(--transition-base);
}

.stat-card-icon.primary {
  background: linear-gradient(
    135deg,
    rgba(90, 123, 161, 0.12) 0%,
    rgba(90, 123, 161, 0.06) 100%
  );
  color: var(--color-primary);
}

.stat-card-icon.success {
  background: linear-gradient(
    135deg,
    rgba(107, 154, 136, 0.12) 0%,
    rgba(107, 154, 136, 0.06) 100%
  );
  color: var(--color-success);
}

.stat-card-icon.warning {
  background: linear-gradient(
    135deg,
    rgba(179, 152, 98, 0.12) 0%,
    rgba(179, 152, 98, 0.06) 100%
  );
  color: var(--color-warning);
}

.stat-card-icon.info {
  background: linear-gradient(
    135deg,
    rgba(140, 168, 194, 0.12) 0%,
    rgba(140, 168, 194, 0.06) 100%
  );
  color: var(--color-info);
}

.dashboard-card:hover .stat-card-icon {
  transform: scale(1.1);
}

.card-title {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: 12px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.card-value {
  font-size: 36px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1;
}
</style>

<template>
  <div class="residents-page">
    <!-- 页面标题与操作栏 -->
    <div class="page-header">
      <h2>👥 居民管理</h2>
      <el-button v-if="isAdmin"
                 type="primary"
                 @click="goToNewResident">新增居民</el-button>
    </div>

    <!-- 搜索条件栏 -->
    <div class="search-card">
      <div class="search-title">🔍 快速搜索</div>
      <div class="search-form">
        <el-input v-model="searchForm.name"
                  placeholder="姓名"
                  @keyup.enter="searchResidents" />
        <el-input v-model="searchForm.idCard"
                  placeholder="身份证号"
                  @keyup.enter="searchResidents" />
        <el-input v-model="searchForm.address"
                  placeholder="地址"
                  @keyup.enter="searchResidents" />
        <div class="search-buttons">
          <el-button type="primary"
                     @click="searchResidents">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
      </div>
    </div>

    <!-- 居民列表 -->
    <div class="table-card">
      <div class="table-header">
        <span class="table-title">📋 居民列表</span>
      </div>
      <el-table :data="residents"
                stripe
                class="residents-table">
        <el-table-column prop="id"
                         label="ID"
                         width="70"
                         align="center" />
        <el-table-column prop="realName"
                         label="姓名"
                         width="120"
                         show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.realName || scope.row.username }}
          </template>
        </el-table-column>
        <el-table-column prop="username"
                         label="用户名"
                         width="120"
                         show-overflow-tooltip />
        <el-table-column prop="phone"
                         label="电话"
                         width="120" />
        <el-table-column prop="idCard"
                         label="身份证号"
                         width="160"
                         show-overflow-tooltip />
        <el-table-column prop="address"
                         label="地址"
                         show-overflow-tooltip />
        <el-table-column prop="active"
                         label="状态"
                         width="100"
                         align="center">
          <template #default="scope">
            <el-tag :type="scope.row.active ? 'success' : 'danger'"
                    size="small">
              {{ scope.row.active ? '激活' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作"
                         width="200"
                         align="center">
          <template #default="scope">
            <el-button-group>
              <el-button type="primary"
                         size="small"
                         @click="goToResidentDetail(scope.row)">详情</el-button>
              <el-button v-if="isAdmin"
                         size="small"
                         @click="toggleUserStatus(scope.row)">
                {{ scope.row.active ? '停用' : '激活' }}
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import { residentAPI, authAPI } from '@/services/api'
import { ArrowDown } from '@element-plus/icons-vue'

export default {
  name: 'ResidentsList',
  components: {
    ArrowDown
  },
  data () {
    return {
      residents: [],
      searchForm: {
        name: '',
        idCard: '',
        address: ''
      }
    }
  },
  computed: {
    isAdmin () {
      const role = localStorage.getItem('role')
      // 支持多种角色格式：ROLE_ADMIN、ROLE_SUPER_ADMIN、ADMIN、SUPER_ADMIN
      const normalizedRole = role ? role.toString().toUpperCase() : ''
      const isAdminRole = normalizedRole === 'ROLE_ADMIN' ||
        normalizedRole === 'ROLE_SUPER_ADMIN' ||
        normalizedRole === 'ADMIN' ||
        normalizedRole === 'SUPER_ADMIN'
      console.log('检查管理员权限 - 存储角色:', role, '规范化角色:', normalizedRole, '是否为管理员:', isAdminRole)
      return isAdminRole
    }
  },
  async created () {
    await this.fetch()
  },
  methods: {
    async fetch () {
      try {
        let params = {}
        if (this.searchForm.name) params.name = this.searchForm.name
        if (this.searchForm.idCard) params.idCard = this.searchForm.idCard
        if (this.searchForm.address) params.address = this.searchForm.address

        // 始终使用搜索接口,后端会根据角色返回相应数据
        const res = await residentAPI.searchResident(params)
        this.residents = res.data || []

        console.log('加载居民数据:', this.residents.length, '条')

        // 如果是普通用户且没有数据，给出提示
        if (!this.isAdmin && this.residents.length === 0) {
          this.$message.info('未找到您的居民信息，请联系管理员')
        }
      } catch (e) {
        console.error('加载失败:', e)
        if (e.response && e.response.status === 403) {
          this.$message.error('无权访问该数据')
        } else {
          this.$message.error('加载失败')
        }
      }
    },
    async searchResidents () {
      await this.fetch()
    },
    async resetSearch () {
      this.searchForm = {
        name: '',
        idCard: '',
        address: ''
      }
      await this.fetch()
    },
    async toggleUserStatus (user) {
      try {
        if (user.active) {
          await this.$confirm('确定要停用该用户吗?', '停用用户', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          })
          await authAPI.deactivateUser(user.id)
          this.$message.success('用户已停用')
        } else {
          await this.$confirm('确定要激活该用户吗?', '激活用户', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'info'
          })
          await authAPI.approveUser(user.id)
          this.$message.success('用户已激活')
        }
        await this.fetch()
      } catch (e) {
        if (e !== 'cancel') {
          console.error('操作失败:', e)
          this.$message.error('操作失败')
        }
      }
    },
    goToNewResident () {
      try {
        console.log('点击新增居民按钮')
        this.$router.push({ name: 'ResidentNew' })
      } catch (error) {
        console.error('跳转到新增居民页面失败:', error)
        this.$message.error('页面跳转失败: ' + error.message)
      }
    },
    goToResidentDetail (resident) {
      try {
        console.log('点击居民详情,ID:', resident.id)
        this.$router.push({ name: 'ResidentDetail', params: { id: resident.id } })
      } catch (error) {
        console.error('跳转到居民详情页面失败:', error)
        this.$message.error('页面跳转失败')
      }
    }
  }
}
</script>

<style scoped>
.residents-page {
  padding: 24px;
  background: #f5f7fa;
  min-height: 100%;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  background: white;
  padding: 20px 24px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.page-header h2 {
  margin: 0;
  color: #333;
  font-size: 22px;
  font-weight: 600;
}

/* 搜索卡片 */
.search-card {
  background: white;
  border-radius: 8px;
  padding: 20px 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.search-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.search-form {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: stretch;
}

.search-buttons {
  display: flex;
  gap: 8px;
  align-items: stretch;
}

:deep(.el-input) {
  width: 180px;
  height: 40px !important;
}

:deep(.el-input__wrapper) {
  height: 40px !important;
  padding: 4px 11px;
  display: flex;
  align-items: center;
}

:deep(.el-input__inner) {
  height: 100%;
  line-height: normal;
  padding: 0;
}

:deep(.el-select) {
  width: 120px;
  height: 40px !important;
}

:deep(.el-select__wrapper) {
  height: 40px !important;
  padding: 0 !important;
  display: flex;
  align-items: center;
}

:deep(.el-select__input) {
  height: 100%;
  line-height: normal;
}

:deep(.search-buttons .el-button) {
  height: 40px;
  padding: 0 16px;
  line-height: 40px;
  font-size: 14px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
}

:deep(.search-buttons .el-button:first-child) {
  min-width: 80px;
}

:deep(.search-buttons .el-button:last-child) {
  min-width: 80px;
}

/* 表格卡片 */
.table-card {
  background: white;
  border-radius: 8px;
  padding: 20px 24px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.table-header {
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

:deep(.residents-table) {
  border-radius: 4px;
  overflow: hidden;
}

:deep(.residents-table .el-table__header) {
  background-color: #f8f9fa;
}

:deep(.residents-table .el-table__header .el-table__cell) {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #333;
  border-bottom: 1px solid #ebeef5;
}

:deep(.residents-table .el-table__row) {
  transition: background-color 0.2s;
}

:deep(.residents-table .el-table__body-wrapper) {
  background: white;
}

:deep(.el-tag) {
  border-radius: 4px;
  font-size: 12px;
  padding: 4px 10px;
}

:deep(.residents-table .el-table__body-wrapper .el-button) {
  height: 32px;
  padding: 0 12px;
  line-height: 32px;
  font-size: 13px;
  margin: 2px 4px;
}

:deep(.residents-table .el-table__body-wrapper .el-button-group) {
  display: flex;
  gap: 4px;
}

:deep(.residents-table .el-table__body-wrapper .more-actions-btn) {
  padding: 0 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .residents-page {
    padding: 12px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    padding: 16px 12px;
  }

  .search-form {
    flex-direction: column;
    align-items: stretch;
  }

  :deep(.el-input) {
    width: 100%;
  }

  :deep(.el-select) {
    width: 100%;
  }

  .search-buttons {
    width: 100%;
  }

  .search-buttons .el-button {
    flex: 1;
  }
}
</style>
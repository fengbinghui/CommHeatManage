<template>
  <div class="page-wrapper">
    <div class="page-header">
      <h2>🔔 健康通知</h2>
      <el-button v-if="isAdmin" type="primary" @click="showCreateDialog = true">创建通知</el-button>
    </div>
    
    <div class="tabs-bar">
      <el-button @click="fetchActiveNotifications" :type="activeTab === 'active' ? 'primary' : ''">有效通知</el-button>
      <el-button @click="fetchAllNotifications" :type="activeTab === 'all' ? 'primary' : ''">所有通知</el-button>
      <el-button @click="fetchTopNotifications" :type="activeTab === 'top' ? 'primary' : ''">置顶通知</el-button>
    </div>

    <div class="table-card">
      <div class="table-header">
        <span class="table-title">📋 通知列表</span>
      </div>
      <el-table :data="notifications" stripe class="health-notifications-table">
        <el-table-column prop="id" label="ID" width="70" align="center"/>
        <el-table-column prop="title" label="标题" show-overflow-tooltip/>
        <el-table-column prop="targetAudience" label="目标受众" width="100" show-overflow-tooltip/>
        <el-table-column prop="location" label="地点" width="100" show-overflow-tooltip/>
        <el-table-column prop="eventTime" label="事件时间" width="150">
          <template #default="scope">
            {{ formatDate(scope.row.eventTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="isTop" label="置顶" width="70" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.isTop ? 'warning' : 'info'" size="small">
              {{ scope.row.isTop ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="revoked" label="撤销" width="70" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.revoked ? 'danger' : 'success'" size="small">
              {{ scope.row.revoked ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button size="small" @click="viewNotification(scope.row)">查看</el-button>
              <el-button size="small" @click="editNotification(scope.row)" v-if="isAdmin">编辑</el-button>
              <el-button size="small" type="warning" @click="toggleTop(scope.row)" v-if="isAdmin">
                {{ scope.row.isTop ? '取消置顶' : '置顶' }}
              </el-button>
              <el-button size="small" type="danger" @click="revokeNotification(scope.row)" v-if="isAdmin && !scope.row.revoked">
                撤销
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          background
        />
      </div>
    </div>
    
    <!-- 创建/编辑通知对话框 -->
    <el-dialog v-model="showCreateDialog" :title="isEdit ? '编辑健康通知' : '创建健康通知'" width="700px">
      <el-form :model="notificationForm" label-width="100px">
        <el-form-item label="通知标题">
          <el-input v-model="notificationForm.title"/>
        </el-form-item>
        <el-form-item label="通知内容">
          <el-input v-model="notificationForm.content" type="textarea" :rows="4"/>
        </el-form-item>
        <el-form-item label="事件时间">
          <el-date-picker
            v-model="notificationForm.eventTime"
            type="datetime"
            placeholder="选择日期时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="notificationForm.location"/>
        </el-form-item>
        <el-form-item label="目标受众">
          <el-input v-model="notificationForm.targetAudience"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveNotification">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { healthNotificationAPI } from '@/services/api'
export default {
  name: 'HealthNotifications',
  data() {
    return {
      notifications: [],
      showCreateDialog: false,
      notificationForm: {
        id: null,
        title: '',
        content: '',
        eventTime: '',
        location: '',
        targetAudience: ''
      },
      isEdit: false,
      activeTab: 'active', // active, all, top
      currentPage: 1,
      pageSize: 10,
      total: 0
    }
  },
  computed: {
    isAdmin() {
      const role = localStorage.getItem('role');
      return role === 'ROLE_ADMIN' || role === 'ROLE_SUPER_ADMIN';
    }
  },
  async created() {
    await this.fetchActiveNotifications()
  },
  methods: {
    formatDate(dateString) {
      if (!dateString) return ''
      // 处理可能的多种日期格式
      try {
        // 如果是字符串格式，尝试解析
        let date = new Date(dateString)
        
        // 如果解析失败，尝试其他格式
        if (isNaN(date.getTime())) {
          // 尝试解析ISO格式或包含T的格式
          const isoDate = dateString.replace(' ', 'T')
          date = new Date(isoDate)
        }
        
        if (isNaN(date.getTime())) {
          return dateString // 如果还是无法解析，返回原始值
        }
        
        return date.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit',
          second: '2-digit'
        })
      } catch (e) {
        console.error('日期格式化错误:', e, dateString)
        return dateString
      }
    },
    async fetchActiveNotifications() {
      try {
        if (this.activeTab !== 'active') {
          this.currentPage = 1 // 切换标签时重置页码
        }
        const params = {
            page: this.currentPage,
            size: this.pageSize
        }
        const res = await healthNotificationAPI.getActiveNotifications(params)
        const data = res.data
        this.notifications = data.records || []
        this.total = data.total || 0
        this.activeTab = 'active'
      } catch (e) {
        this.$message.error('加载有效通知失败')
        this.notifications = []
        this.total = 0
      }
    },
    async fetchAllNotifications() {
      try {
        if (this.activeTab !== 'all') {
          this.currentPage = 1
        }
        const params = {
            page: this.currentPage,
            size: this.pageSize
        }
        const res = await healthNotificationAPI.getAllNotifications(params)
        const data = res.data
        this.notifications = data.records || []
        this.total = data.total || 0
        this.activeTab = 'all'
      } catch (e) {
        this.$message.error('加载所有通知失败')
        this.notifications = []
        this.total = 0
      }
    },
    async fetchTopNotifications() {
      try {
        if (this.activeTab !== 'top') {
          this.currentPage = 1
        }
        const params = {
            page: this.currentPage,
            size: this.pageSize
        }
        const res = await healthNotificationAPI.getTopNotifications(params)
        const data = res.data
        this.notifications = data.records || []
        this.total = data.total || 0
        this.activeTab = 'top'
      } catch (e) {
        this.$message.error('加载置顶通知失败')
        this.notifications = []
        this.total = 0
      }
    },
    
    handleSizeChange(val) {
      this.pageSize = val
      this.loadCurrentTab()
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadCurrentTab()
    },
    
    loadCurrentTab() {
        if (this.activeTab === 'active') {
          this.fetchActiveNotifications()
        } else if (this.activeTab === 'all') {
          this.fetchAllNotifications()
        } else if (this.activeTab === 'top') {
          this.fetchTopNotifications()
        }
    },
    viewNotification(notification) {
      this.$alert(`
        <div><strong>标题：</strong>${notification.title}</div>
        <div style="margin-top: 10px;"><strong>内容：</strong>${notification.content}</div>
        <div style="margin-top: 10px;"><strong>事件时间：</strong>${this.formatDate(notification.eventTime)}</div>
        <div style="margin-top: 10px;"><strong>地点：</strong>${notification.location || '无'}</div>
        <div style="margin-top: 10px;"><strong>目标受众：</strong>${notification.targetAudience || '无'}</div>
        <div style="margin-top: 10px;"><strong>发布者：</strong>${notification.publisher || '无'}</div>
        <div style="margin-top: 10px;"><strong>发布时间：</strong>${this.formatDate(notification.createdAt)}</div>
        <div style="margin-top: 10px;"><strong>是否置顶：</strong>${notification.isTop ? '是' : '否'}</div>
        <div style="margin-top: 10px;"><strong>是否撤销：</strong>${notification.revoked ? '是' : '否'}</div>
        ${notification.revoked ? `<div style="margin-top: 10px;"><strong>撤销时间：</strong>${this.formatDate(notification.revokedAt)}</div>` : ''}
        ${notification.revoked ? `<div style="margin-top: 10px;"><strong>撤销人：</strong>${notification.revokedBy || '无'}</div>` : ''}
      `, '健康通知详情', {
        dangerouslyUseHTMLString: true,
        customClass: 'notification-dialog'
      })
    },
    editNotification(notification) {
      this.notificationForm = {
        id: notification.id,
        title: notification.title,
        content: notification.content,
        eventTime: notification.eventTime,
        location: notification.location,
        targetAudience: notification.targetAudience
      }
      this.isEdit = true
      this.showCreateDialog = true
    },
    async saveNotification() {
      try {
        if (this.isEdit) {
          await healthNotificationAPI.updateNotification(this.notificationForm.id, this.notificationForm)
          this.$message.success('通知更新成功')
        } else {
          await healthNotificationAPI.createNotification(this.notificationForm)
          this.$message.success('通知创建成功')
        }
        this.showCreateDialog = false
        this.notificationForm = {
          id: null,
          title: '',
          content: '',
          eventTime: '',
          location: '',
          targetAudience: ''
        }
        this.isEdit = false
        
        // 根据当前标签页重新加载数据
        if (this.activeTab === 'active') {
          await this.fetchActiveNotifications()
        } else if (this.activeTab === 'all') {
          await this.fetchAllNotifications()
        } else if (this.activeTab === 'top') {
          await this.fetchTopNotifications()
        }
      } catch (e) {
        this.$message.error('保存通知失败')
      }
    },
    async toggleTop(notification) {
      try {
        await healthNotificationAPI.toggleTopNotification(notification.id, !notification.isTop)
        this.$message.success(notification.isTop ? '已取消置顶' : '已置顶')
        
        // 根据当前标签页重新加载数据
        if (this.activeTab === 'active') {
          await this.fetchActiveNotifications()
        } else if (this.activeTab === 'all') {
          await this.fetchAllNotifications()
        } else if (this.activeTab === 'top') {
          await this.fetchTopNotifications()
        }
      } catch (e) {
        this.$message.error('操作失败')
      }
    },
    async revokeNotification(notification) {
      this.$confirm('确定要撤销此通知吗？', '撤销通知', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await healthNotificationAPI.revokeNotification(notification.id)
          this.$message.success('通知已撤销')
          
          // 根据当前标签页重新加载数据
          if (this.activeTab === 'active') {
            await this.fetchActiveNotifications()
          } else if (this.activeTab === 'all') {
            await this.fetchAllNotifications()
          } else if (this.activeTab === 'top') {
            await this.fetchTopNotifications()
          }
        } catch (e) {
          this.$message.error('撤销失败')
        }
      }).catch(() => {
        // 用户取消操作
      })
    }
  }
}
</script>

<style scoped>
.page-wrapper {
  padding: 24px;
  background: #f5f7fa;
  min-height: 100%;
}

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

.tabs-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  background: white;
  padding: 16px 24px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

/* 表格卡片 */
.table-card {
  background: white;
  border-radius: 8px;
  padding: 20px 24px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  overflow-x: auto;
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

:deep(.health-notifications-table) {
  border-radius: 4px;
  overflow: hidden;
  min-width: 1300px;
}

:deep(.health-notifications-table .el-table__header) {
  background-color: #f8f9fa;
}

:deep(.health-notifications-table .el-table__header .el-table__cell) {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #333;
  border-bottom: 1px solid #ebeef5;
}

:deep(.health-notifications-table .el-table__row) {
  transition: background-color 0.2s;
}

:deep(.health-notifications-table .el-table__body-wrapper) {
  background: white;
}

:deep(.el-tag) {
  border-radius: 4px;
  font-size: 12px;
  padding: 4px 10px;
}

:deep(.health-notifications-table .el-table__body-wrapper .el-button) {
  height: 28px;
  padding: 0 8px;
  line-height: 28px;
  font-size: 12px;
  margin: 2px 2px;
}

:deep(.health-notifications-table .el-table__body-wrapper .el-button-group) {
  display: flex;
  gap: 4px;
}

:deep(.el-dialog) {
  border-radius: 8px;
}

:deep(.el-dialog__header) {
  padding: 20px;
  border-bottom: 1px solid #e8eef5;
}

.notification-dialog {
  max-height: 60vh;
  overflow-y: auto;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>

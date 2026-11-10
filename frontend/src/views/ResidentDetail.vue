<template>
  <div class="resident-detail-page">
    <div class="detail-header">
      <h3 class="page-title">
        <el-icon class="page-title-icon">
          <User />
        </el-icon>
        居民详细信息
      </h3>
      <div class="header-actions">
        <el-button type="text"
                   @click="goBack">
          <el-icon>
            <Back />
          </el-icon>
          <span>返回</span>
        </el-button>
      </div>
    </div>
    <div class="detail-content">
      <el-card class="info-card"
               v-if="resident">
        <div class="card-header">
          <h4 class="card-title">
            <el-icon>
              <Document />
            </el-icon>
            基本信息
          </h4>
        </div>
        <el-descriptions :column="2">
          <el-descriptions-item label="姓名">{{resident.name}}</el-descriptions-item>
          <el-descriptions-item label="性别">{{resident.gender}}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{resident.age}}</el-descriptions-item>
          <el-descriptions-item label="身份证">{{resident.idCard}}</el-descriptions-item>
          <el-descriptions-item label="电话">{{resident.phone}}</el-descriptions-item>
          <el-descriptions-item label="地址">{{resident.address}}</el-descriptions-item>
          <el-descriptions-item label="既往病史">{{resident.pastHistory || '无'}}</el-descriptions-item>
          <el-descriptions-item label="过敏史">{{resident.allergyHistory || '无'}}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(resident.status)">
              {{ getStatusText(resident.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态原因"
                                v-if="resident.statusReason">{{resident.statusReason}}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="info-card">
        <div class="card-header">
          <h4 class="card-title">
            <el-icon>
              <Notebook />
            </el-icon>
            健康报告
          </h4>
        </div>
        <el-table :data="reports"
                  style="width:100%">
          <el-table-column prop="title"
                           label="标题" />
          <el-table-column prop="reportType"
                           label="类型" />
          <el-table-column prop="generatedAt"
                           label="创建时间"
                           width="180">
            <template #default="scope">
              {{ formatDate(scope.row.generatedAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作"
                           width="120">
            <template #default="scope">
              <el-button size="small"
                         @click="viewReport(scope.row)">
                <el-icon>
                  <View />
                </el-icon>
                <span>查看</span>
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card class="info-card">
        <div class="card-header">
          <h4 class="card-title">
            <el-icon>
              <Clock />
            </el-icon>
            修改历史
          </h4>
        </div>
        <el-table :data="history"
                  style="width:100%">
          <el-table-column prop="changedAt"
                           label="时间"
                           width="180">
            <template #default="scope">
              {{ new Date(scope.row.changedAt).toLocaleString() }}
            </template>
          </el-table-column>
          <el-table-column prop="changedBy"
                           label="操作人"
                           width="140" />
          <el-table-column prop="changeSummary"
                           label="变更摘要" />
          <el-table-column prop="status"
                           label="状态"
                           width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.status === 'APPROVED'"
                      type="success"
                      size="small">已审核</el-tag>
              <el-tag v-else-if="scope.row.status === 'REJECTED'"
                      type="danger"
                      size="small">已拒绝</el-tag>
              <el-tag v-else
                      type="warning"
                      size="small">待审核</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作"
                           width="120">
            <template #default="scope">
              <el-button v-if="isAdmin && scope.row.status === 'PENDING'"
                         size="small"
                         type="success"
                         @click="approve(scope.row.id)">
                <el-icon>
                  <Check />
                </el-icon>
                <span>审核</span>
              </el-button>
              <span v-else-if="scope.row.status === 'APPROVED'"
                    class="status-text">已审核</span>
              <span v-else-if="scope.row.status === 'REJECTED'"
                    class="status-text">已拒绝</span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script>
import { residentAPI, healthReportAPI } from '@/services/api'
import http from '@/api/http'
import { User, Document, Notebook, Clock, Back, View, Check } from '@element-plus/icons-vue'

export default {
  name: 'ResidentDetail',
  components: {
    User,
    Document,
    Notebook,
    Clock,
    Back,
    View,
    Check
  },
  props: {
    residentId: {
      type: [String, Number],
      default: null
    }
  },
  data () {
    return {
      resident: null,
      history: [],
      reports: [],
      uploadUrl: `${http.defaults.baseURL}/resident/${this.residentId || this.$route.params.id}/upload-proof`
    }
  },
  computed: {
    isAdmin () {
      const role = localStorage.getItem('role')
      return role === 'ROLE_ADMIN' || role === 'ROLE_SUPER_ADMIN'
    },
    authHeaders () {
      return {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    }
  },
  async created () {
    try {
      await this.fetch()
    } catch (error) {
      console.error('加载居民详情失败:', error)
      this.$message.error('加载居民详情失败')
    }
  },
  methods: {
    async fetch () {
      const id = this.residentId || this.$route.params.id
      try {
        const res = await residentAPI.getResidentHistory(id)
        this.resident = res.data.resident
        this.history = res.data.history || []

        // 获取健康报告
        const reportsRes = await healthReportAPI.getResidentReports(id)
        this.reports = reportsRes.data || []
      } catch (e) {
        console.error('加载失败:', e)
        if (e.response) {
          const status = e.response.status
          if (status === 404) {
            this.$message.error('未找到该居民记录')
          } else if (status === 403) {
            this.$message.error('没有权限访问该居民数据')
          } else if (status === 401) {
            this.$message.error('登录已过期，请重新登录')
          } else {
            this.$message.error('加载失败: ' + (e.response.data || '未知错误'))
          }
        } else {
          this.$message.error('网络请求失败')
        }
      }
    },
    async approve (historyId) {
      try {
        await residentAPI.approveResidentHistory(historyId)
        this.$message.success('已审核')
        await this.fetch()
      } catch (e) {
        console.error('审核失败:', e)
        if (e.response) {
          if (e.response.status === 403) {
            this.$message.error('无访问权限')
          } else if (e.response.status === 400) {
            // 记录已经处理过
            this.$message.warning(e.response.data || '该记录已经处理过，无需重复审核')
            await this.fetch() // 刷新数据
          } else if (e.response.status === 404) {
            this.$message.error('记录不存在')
          } else {
            this.$message.error(e.response.data || '操作失败')
          }
        } else {
          this.$message.error('网络请求失败')
        }
      }
    },
    viewReport (report) {
      this.$alert(`<pre>${report.content}</pre>`, report.title, {
        dangerouslyUseHTMLString: true,
        customClass: 'report-dialog'
      })
    },
    onFileUploadSuccess (response, file, fileList) {
      this.$message.success('文件上传成功')
    },
    onFileUploadError (err, file, fileList) {
      this.$message.error('文件上传失败')
    },
    goBack () {
      this.$router.push({ name: 'Residents' })
    },
    getStatusText (status) {
      const statusMap = {
        'NORMAL': '正常',
        'ABNORMAL': '异常',
        'CRITICAL': '危重',
        'FROZEN': '冻结',
        'CANCELLED': '注销'
      }
      return statusMap[status] || status
    },
    getStatusTagType (status) {
      const typeMap = {
        'NORMAL': 'success',
        'ABNORMAL': 'warning',
        'CRITICAL': 'danger',
        'FROZEN': 'info',
        'CANCELLED': 'info'
      }
      return typeMap[status] || 'info'
    },
    formatDate (dateString) {
      if (!dateString) return ''
      try {
        let date = new Date(dateString)
        if (isNaN(date.getTime())) {
          const isoDate = dateString.replace(' ', 'T')
          date = new Date(isoDate)
        }
        if (isNaN(date.getTime())) {
          return dateString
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
    }
  }
}
</script>

<style scoped>
.resident-detail-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  width: 100%;
  padding: var(--spacing-lg);
  background: var(--color-bg-page);
  overflow-y: auto;
}

.detail-header {
  padding: var(--spacing-lg) var(--spacing-xl);
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-bg-card);
  border-radius: var(--radius-md);
  margin-bottom: var(--spacing-lg);
  box-shadow: var(--shadow-base);
  flex-shrink: 0;
}

.page-title {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-primary);
  margin: 0;
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.page-title-icon {
  font-size: 24px;
  color: var(--color-primary);
}

.header-actions {
  display: flex;
  gap: var(--spacing-sm);
}

:deep(.header-actions .el-button--text) {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--color-text-regular);
  padding: 0 var(--spacing-base);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  height: 40px;
  background: var(--color-bg-hover);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-sm);
  transition: all var(--transition-base);
}

:deep(.header-actions .el-button--text:hover) {
  color: var(--color-primary);
  background: var(--color-bg-card);
  border-color: var(--color-primary);
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.detail-content {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.info-card {
  border: none;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-base);
  transition: all var(--transition-base);
}

.info-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

:deep(.info-card .el-card__body) {
  padding: var(--spacing-xl);
}

.card-header {
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-base);
  border-bottom: 2px solid var(--color-border-extra-light);
}

.card-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-primary);
  margin: 0;
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.card-title .el-icon {
  font-size: 20px;
  color: var(--color-primary);
}

:deep(.el-descriptions) {
  background: linear-gradient(135deg, #fafbfc 0%, var(--color-bg-card) 100%);
  padding: var(--spacing-lg);
  border-radius: var(--radius-md);
  border: 1px solid var(--color-border-extra-light);
}

:deep(.el-descriptions-item__label) {
  color: var(--color-text-secondary);
  font-weight: var(--font-weight-semibold);
  min-width: 100px;
}

:deep(.el-descriptions-item__content) {
  color: var(--color-text-primary);
  font-weight: var(--font-weight-medium);
}

:deep(.el-table) {
  border-radius: var(--radius-md);
  overflow: hidden;
  border: 1px solid var(--color-border-extra-light);
}

:deep(.el-table__header th) {
  background-color: #fafbfc !important;
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-primary);
  border-bottom: 2px solid var(--color-border-light);
}

:deep(.el-table__body tr:hover > td) {
  background-color: var(--color-bg-hover) !important;
}

:deep(.el-table .el-button) {
  height: 32px !important;
  padding: 0 var(--spacing-sm) !important;
  font-size: var(--font-size-sm);
  border-radius: var(--radius-sm);
  display: inline-flex !important;
  align-items: center;
  justify-content: center;
  gap: 4px;
  line-height: 1;
  font-weight: var(--font-weight-medium);
}

:deep(.el-tag) {
  border-radius: var(--radius-sm);
  font-size: var(--font-size-xs);
  padding: 6px 12px;
  font-weight: var(--font-weight-medium);
}

.status-text {
  color: var(--color-text-secondary);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
}

.report-dialog {
  max-height: 60vh;
  overflow-y: auto;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .resident-detail-page {
    padding: var(--spacing-base);
  }

  .detail-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-sm);
  }

  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }

  :deep(.info-card .el-card__body) {
    padding: var(--spacing-base);
  }

  :deep(.el-descriptions) {
    padding: var(--spacing-base);
  }
}
</style>
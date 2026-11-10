<template>
  <div class="page-wrapper">
    <div class="page-header">
      <h2>📄 健康报告</h2>
      <!-- 管理员和普通用户都可以创建报告 -->
      <el-button type="primary"
                 @click="openCreateDialog">{{ isAdmin ? '生成报告' : '上传报告' }}</el-button>
    </div>
    <div class="table-card">
      <div class="table-header">
        <span class="table-title">📋 健康报告列表</span>
      </div>
      <el-table :data="reports"
                stripe
                class="health-reports-table">
        <el-table-column prop="id"
                         label="ID"
                         width="70"
                         align="center" />
        <el-table-column prop="title"
                         label="标题"
                         show-overflow-tooltip />
        <el-table-column prop="residentName"
                         label="居民姓名"
                         width="120"
                         show-overflow-tooltip />
        <el-table-column prop="reportType"
                         label="类型"
                         width="100"
                         align="center">
          <template #default="scope">
            <el-tag :type="getReportTypeTagType(scope.row.reportType)"
                    size="small">
              {{ getReportTypeText(scope.row.reportType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="generatedAt"
                         label="生成时间"
                         width="180">
          <template #default="scope">
            {{ formatDate(scope.row.generatedAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="archived"
                         label="归档状态"
                         width="100"
                         align="center">
          <template #default="scope">
            <el-tag :type="scope.row.archived ? 'info' : 'success'"
                    size="small">
              {{ scope.row.archived ? '已归档' : '未归档' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewed"
                         label="查看状态"
                         width="100"
                         align="center">
          <template #default="scope">
            <el-tag :type="scope.row.viewed ? 'success' : 'warning'"
                    size="small">
              {{ scope.row.viewed ? '已查看' : '未查看' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作"
                         width="220"
                         align="center">
          <template #default="scope">
            <el-button-group>
              <el-button size="small"
                         @click="viewReport(scope.row)">查看</el-button>
              <el-button size="small"
                         @click="markAsViewed(scope.row)"
                         v-if="!scope.row.viewed">标记已读</el-button>
              <el-button size="small"
                         type="primary"
                         @click="archiveReport(scope.row)"
                         v-if="!scope.row.archived">归档</el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container"
           v-if="total > 0">
        <el-pagination v-model:current-page="currentPage"
                       v-model:page-size="pageSize"
                       :page-sizes="[10, 20, 50, 100]"
                       layout="total, sizes, prev, pager, next, jumper"
                       :total="total"
                       @size-change="handleSizeChange"
                       @current-change="handleCurrentChange"
                       background />
      </div>
    </div>

    <!-- ... existing dialog ... -->

    <!-- 创建/上传报告对话框 -->
    <el-dialog v-model="showCreateDialog"
               :title="isAdmin ? '生成健康报告' : '上传健康报告'"
               width="600px">
      <el-form :model="createReportForm"
               label-width="100px">
        <!-- 管理员可以选择居民，普通用户不显示此选项 -->
        <el-form-item label="居民"
                      v-if="isAdmin">
          <el-select v-model="createReportForm.residentId"
                     filterable
                     placeholder="请选择居民"
                     style="width: 100%;">
            <el-option v-for="resident in residents"
                       :key="resident.id"
                       :label="`${resident.realName || resident.username} (${resident.idCard})`"
                       :value="resident.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="报告标题">
          <el-input v-model="createReportForm.title"
                    placeholder="请输入报告标题" />
        </el-form-item>
        <el-form-item label="报告内容">
          <el-input v-model="createReportForm.content"
                    type="textarea"
                    :rows="5"
                    placeholder="请输入报告内容" />
        </el-form-item>
        <el-form-item label="报告类型">
          <el-select v-model="createReportForm.reportType">
            <el-option label="常规"
                       value="GENERAL"></el-option>
            <el-option label="年度"
                       value="ANNUAL"></el-option>
            <el-option label="特殊"
                       value="SPECIAL"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary"
                   @click="createReport">{{ isAdmin ? '生成' : '上传' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { healthReportAPI, residentAPI } from '@/services/api'
export default {
  name: 'HealthReports',
  data () {
    return {
      reports: [],
      residents: [],
      showCreateDialog: false,
      createReportForm: {
        residentId: '',
        title: '',
        content: '',
        reportType: 'GENERAL'
      },
      // 存储当前用户关联的居民ID
      currentUserResidentId: null,
      currentPage: 1,
      pageSize: 10,
      total: 0
    }
  },
  computed: {
    isAdmin () {
      const role = localStorage.getItem('role')
      return role === 'ROLE_ADMIN' || role === 'ROLE_SUPER_ADMIN'
    }
  },
  async created () {
    await this.fetchResidents()
    await this.loadReports()
    // 如果是普通用户，获取关联的居民ID
    if (!this.isAdmin) {
      await this.loadCurrentUserResidentId()
    }
  },
  methods: {
    getReportTypeText (type) {
      const typeMap = {
        'GENERAL': '常规',
        'ANNUAL': '年度',
        'SPECIAL': '特殊',
        'MONTHLY': '月度'
      }
      return typeMap[type] || type
    },

    getReportTypeTagType (type) {
      const typeMap = {
        'GENERAL': 'info',
        'ANNUAL': 'warning',
        'SPECIAL': 'danger',
        'MONTHLY': 'primary'
      }
      return typeMap[type] || 'info'
    },

    formatDate (dateString) {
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

    async loadReports () {
      try {
        if (this.isAdmin) {
          // 管理员加载所有报告
          await this.loadAllReports()
        } else {
          // 普通用户只加载自己的报告
          await this.loadMyReports()
        }
      } catch (e) {
        this.$message.error('加载报告失败')
      }
    },

    async loadMyReports () {
      try {
        // 确保已获取居民ID
        if (!this.currentUserResidentId) {
          await this.loadCurrentUserResidentId()
        }

        if (!this.currentUserResidentId) {
          // 如果还是没有ID，说明获取失败或无关联
          this.reports = []
          this.total = 0
          return
        }

        try {
          const params = {
            page: this.currentPage,
            size: this.pageSize
          }
          const reportsRes = await healthReportAPI.getResidentReports(this.currentUserResidentId, params)
          const data = reportsRes.data
          // MyBatis-Plus Page object: { records: [], total: 0, ... }
          const reports = data.records || []
          this.total = data.total || 0

          // 获取当前用户信息用于显示姓名
          const residentRes = await residentAPI.getCurrentResident()
          const myResident = residentRes.data || {}

          reports.forEach(report => {
            report.residentName = myResident.name || myResident.realName || '我'
          })
          this.reports = reports
        } catch (e) {
          if (e.response && e.response.status === 403) {
            this.$message.error('无权访问该健康报告')
          } else {
            console.error(`获取报告失败`, e)
            this.$message.error('获取健康报告失败')
          }
          this.reports = []
          this.total = 0
        }
      } catch (e) {
        console.error('加载用户报告失败', e)
        this.$message.error('加载报告失败')
        this.reports = []
        this.total = 0
      }
    },

    async loadAllReports () {
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize
        }
        const res = await healthReportAPI.getAllReports(params)
        const data = res.data
        const reports = data.records || []
        this.total = data.total || 0

        // 对于管理员，我们需要获取居民信息来显示名字
        // 这是一个优化点：后端应该在DTO中包含居民姓名，而不是前端逐个查询或全量查询
        // 临时方案：如果列表中有 residentId，尝试从已加载的 residents 中查找，或者批量获取
        // 这里简单处理：如果没有 residentName，显示 residentId 或 "未知"
        // 为了更好的体验，我们应该预加载所有居民（如果数量不多）或者后端做 Join

        // 尝试匹配已加载的居民列表
        if (this.residents.length === 0) {
          await this.fetchResidents()
        }

        reports.forEach(report => {
          const resident = this.residents.find(r => r.id === report.residentId)
          if (resident) {
            report.residentName = resident.realName || resident.name || resident.username
          } else {
            report.residentName = `居民ID: ${report.residentId}`
          }
        })

        this.reports = reports
      } catch (e) {
        this.$message.error('加载报告失败')
        this.reports = []
        this.total = 0
      }
    },

    handleSizeChange (val) {
      this.pageSize = val
      this.loadReports()
    },

    handleCurrentChange (val) {
      this.currentPage = val
      this.loadReports()
    },
    async fetchResidents () {
      try {
        const res = await residentAPI.searchResident({})
        this.residents = res.data || []
      } catch (e) {
        this.$message.error('加载居民列表失败')
      }
    },
    async loadCurrentUserResidentId () {
      try {
        console.log('========== 获取当前用户居民ID ==========')
        // 使用专门的接口获取当前用户的居民信息
        const res = await residentAPI.getCurrentResident()
        if (res.data && res.data.id) {
          this.currentUserResidentId = res.data.id
          console.log('设置当前用户居民ID:', this.currentUserResidentId)
        } else {
          console.warn('未找到关联的居民数据')
          this.$message.warning('无法获取您的居民档案信息，请联系管理员')
        }
      } catch (e) {
        console.error('获取当前用户居民ID失败', e)
        this.$message.error('获取居民信息失败')
      }
    },

    openCreateDialog () {
      // 普通用户自动填充居民ID
      if (!this.isAdmin && this.currentUserResidentId) {
        this.createReportForm.residentId = this.currentUserResidentId
      }
      this.showCreateDialog = true
    },

    async createReport () {
      // 验证表单
      if (!this.createReportForm.title || !this.createReportForm.title.trim()) {
        this.$message.warning('请输入报告标题')
        return
      }
      if (!this.createReportForm.content || !this.createReportForm.content.trim()) {
        this.$message.warning('请输入报告内容')
        return
      }

      console.log('========== 创建健康报告 ==========')
      console.log('是否管理员:', this.isAdmin)
      console.log('当前用户居民ID:', this.currentUserResidentId)

      // 普通用户验证居民ID
      if (!this.isAdmin) {
        if (!this.currentUserResidentId) {
          this.$message.error('未找到关联的居民信息，无法上传报告')
          return
        }
        // 强制使用当前用户的居民ID，防止篡改
        this.createReportForm.residentId = this.currentUserResidentId
      } else {
        // 管理员验证是否选择了居民
        if (!this.createReportForm.residentId) {
          this.$message.warning('请选择居民')
          return
        }
      }

      console.log('即将发送的请求数据:', this.createReportForm)

      try {
        await healthReportAPI.generateReport(this.createReportForm)
        this.$message.success(this.isAdmin ? '报告生成成功' : '报告上传成功')
        this.showCreateDialog = false
        this.createReportForm = {
          residentId: '',
          title: '',
          content: '',
          reportType: 'GENERAL'
        }
        await this.loadReports()
      } catch (e) {
        if (e.response && e.response.status === 403) {
          this.$message.error('无权为该居民创建健康报告')
        } else if (e.response && e.response.status === 400) {
          this.$message.error(e.response.data || '请求参数错误')
        } else {
          this.$message.error(this.isAdmin ? '生成报告失败' : '上传报告失败')
        }
      }
    },
    viewReport (report) {
      this.$alert(`<pre>${report.content}</pre>`, report.title, {
        dangerouslyUseHTMLString: true,
        customClass: 'report-dialog'
      })
    },
    async markAsViewed (report) {
      try {
        await healthReportAPI.markReportViewed(report.id)
        this.$message.success('已标记为已读')
        await this.loadReports()
      } catch (e) {
        this.$message.error('标记失败')
      }
    },
    async archiveReport (report) {
      try {
        await healthReportAPI.archiveReport(report.id)
        this.$message.success('报告已归档，可在"数据归档"页面查看')
        await this.loadReports()
      } catch (e) {
        this.$message.error('归档失败')
      }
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

:deep(.health-reports-table) {
  border-radius: 4px;
  overflow: hidden;
}

:deep(.health-reports-table .el-table__header) {
  background-color: #f8f9fa;
}

:deep(.health-reports-table .el-table__header .el-table__cell) {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #333;
  border-bottom: 1px solid #ebeef5;
}

:deep(.health-reports-table .el-table__row) {
  transition: background-color 0.2s;
}

:deep(.health-reports-table .el-table__body-wrapper) {
  background: white;
}

:deep(.el-tag) {
  border-radius: 4px;
  font-size: 12px;
  padding: 4px 10px;
}

:deep(.health-reports-table .el-table__body-wrapper .el-button) {
  height: 32px;
  padding: 0 12px;
  line-height: 32px;
  font-size: 13px;
  margin: 2px 4px;
}

:deep(.health-reports-table .el-table__body-wrapper .el-button-group) {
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

.report-dialog {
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
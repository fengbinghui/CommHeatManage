<template>
  <el-container class="archive-container">
    <el-header>
      <div class="search-container">
        <el-input v-model="searchTitle"
                  placeholder="按报告标题搜索"
                  style="width: 200px; height: 40px;"
                  clearable
                  @keyup.enter="handleSearch" />
        <el-select v-model="searchReportType"
                   placeholder="报告类型"
                   style="width: 150px; height: 40px;"
                   clearable
                   @change="handleSearch">
          <el-option label="常规"
                     value="GENERAL" />
          <el-option label="年度"
                     value="ANNUAL" />
          <el-option label="特殊"
                     value="SPECIAL" />
          <el-option label="居民变更"
                     value="RESIDENT_HISTORY" />
        </el-select>
        <el-input v-model="searchGeneratedBy"
                  placeholder="按生成人搜索"
                  style="width: 150px; height: 40px;"
                  clearable
                  @keyup.enter="handleSearch" />
        <el-select v-model="searchStatus"
                   placeholder="操作状态"
                   style="width: 150px; height: 40px;"
                   clearable
                   @change="handleSearch">
          <el-option label="已归档"
                     value="ARCHIVE" />
          <el-option label="已拒绝"
                     value="REJECT" />
        </el-select>
        <el-button @click="handleSearch"
                   type="primary"
                   :icon="Search"
                   style="height: 40px; min-width: 80px;">搜索</el-button>
        <el-button @click="resetFilters"
                   style="height: 40px; min-width: 80px;">重置</el-button>
        <el-button @click="refreshData"
                   :icon="Refresh"
                   style="height: 40px; min-width: 80px;"
                   title="刷新数据">刷新</el-button>
      </div>
    </el-header>
    <el-main class="archive-main">
      <el-table :data="tableData"
                style="width:100%"
                stripe
                border
                class="business-focused-table">
        <!-- 报告标题 - 主要业务字段 -->
        <el-table-column label="报告标题"
                         width="280"
                         show-overflow-tooltip>
          <template #default="scope">
            <div class="title-cell">
              <span class="title-text">{{ getReportTitle(scope.row) }}</span>
            </div>
          </template>
        </el-table-column>

        <!-- 报告类型 - 业务分类 -->
        <el-table-column label="报告类型"
                         width="100">
          <template #default="scope">
            <el-tag :type="getReportTypeTag(scope.row)">
              {{ getReportType(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 生成人 - 业务相关人员 -->
        <el-table-column label="生成人"
                         width="100"
                         show-overflow-tooltip>
          <template #default="scope">
            {{ getGeneratedBy(scope.row) }}
          </template>
        </el-table-column>

        <!-- 内容摘要 - 业务内容概览 -->
        <el-table-column label="内容摘要"
                         width="220"
                         show-overflow-tooltip>
          <template #default="scope">
            <span class="summary-text">{{ getContentSummary(scope.row) }}</span>
          </template>
        </el-table-column>

        <!-- 操作状态 - 当前业务状态 -->
        <el-table-column label="状态"
                         width="100">
          <template #default="scope">
            <el-tag :type="getOperationTypeTag(scope.row.action)">
              {{ getStatusLabel(scope.row.action) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 操作时间 - 业务操作记录时间 -->
        <el-table-column label="操作时间"
                         width="160"
                         show-overflow-tooltip>
          <template #default="scope">
            {{ formatDateTime(scope.row.performedAt) }}
          </template>
        </el-table-column>

        <!-- 操作按钮 - 保证可见 -->
        <el-table-column label="操作"
                         width="220"
                         fixed="right">
          <template #default="scope">
            <el-button size="small"
                       type="primary"
                       link
                       @click="viewDetails(scope.row)">详情</el-button>
            <el-button size="small"
                       type="warning"
                       link
                       @click="confirmRestore(scope.row)">恢复</el-button>
            <el-popconfirm title="确定要永久删除该归档记录吗？此操作不可恢复！"
                           confirm-button-text="确定"
                           cancel-button-text="取消"
                           @confirm="deleteRecord(scope.row)">
              <template #reference>
                <el-button size="small"
                           type="danger"
                           link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container"
           v-if="total > 0">
        <el-pagination v-model:current-page="currentPage"
                       v-model:page-size="pageSize"
                       :page-sizes="[10, 20, 50, 100]"
                       :total="total"
                       layout="total, sizes, prev, pager, next, jumper"
                       @size-change="handleSizeChange"
                       @current-change="handleCurrentChange"
                       background />
      </div>
    </el-main>

    <!-- 报告详情对话框 - 业务信息展示 -->
    <el-dialog v-model="showDetailsDialog"
               title="报告详情"
               width="950px"
               :close-on-click-modal="false">
      <div class="details-container"
           v-if="selectedRecord">
        <!-- 业务信息概览 -->
        <div class="business-info-section">
          <h3 class="section-title">基本信息</h3>
          <el-descriptions :column="2"
                           border>
            <el-descriptions-item label="报告标题">
              <strong>{{ getReportTitle(selectedRecord) }}</strong>
            </el-descriptions-item>
            <el-descriptions-item label="报告类型">
              <el-tag :type="getReportTypeTag(selectedRecord)">
                {{ getReportType(selectedRecord) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="生成人">
              {{ getGeneratedBy(selectedRecord) }}
            </el-descriptions-item>
            <el-descriptions-item label="生成时间">
              {{ getGeneratedAt(selectedRecord) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 报告内容 -->
        <div class="report-content-section"
             v-if="selectedRecord.originalData">
          <h3 class="section-title">报告内容</h3>
          <div v-if="isJsonString(selectedRecord.originalData)"
               class="json-content">
            <el-descriptions :column="1"
                             border>
              <el-descriptions-item v-for="(value, key) in getDisplayableFields(selectedRecord.originalData)"
                                    :key="key"
                                    :label="formatFieldName(key)">
                <div class="field-value">{{ formatFieldValue(value) }}</div>
              </el-descriptions-item>
            </el-descriptions>
          </div>
          <div v-else
               class="text-content">
            <pre>{{ selectedRecord.originalData }}</pre>
          </div>
        </div>

        <!-- 操作信息 -->
        <div class="operation-info-section">
          <h3 class="section-title">操作记录</h3>
          <el-descriptions :column="2"
                           border>
            <el-descriptions-item label="操作状态">
              <el-tag :type="getOperationTypeTag(selectedRecord.action)">
                {{ getStatusLabel(selectedRecord.action) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="操作人">
              {{ selectedRecord.performedBy }}
            </el-descriptions-item>
            <el-descriptions-item label="操作时间"
                                  :span="2">
              {{ formatDateTime(selectedRecord.performedAt) }}
            </el-descriptions-item>
            <el-descriptions-item label="操作原因"
                                  :span="2">
              {{ selectedRecord.reason || '无' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      <!-- 技术详情 -->
      <div class="technical-info-section"
           style="margin-top: 20px;"
           v-if="selectedRecord">
        <h3 class="section-title">技术详情</h3>
        <el-descriptions :column="1"
                         border>
          <el-descriptions-item label="记录ID"
                                class="tech-field">
            {{ selectedRecord.id }}
          </el-descriptions-item>
          <el-descriptions-item label="原数据表"
                                class="tech-field">
            {{ selectedRecord.tableName }}
          </el-descriptions-item>
          <el-descriptions-item label="原记录ID"
                                class="tech-field">
            {{ selectedRecord.recordId }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="showDetailsDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script>
import { healthDataArchiveAPI } from '@/services/api'
import { Search, Refresh } from '@element-plus/icons-vue'
export default {
  name: 'Archive',
  components: {
    Search,
    Refresh,
  },
  data () {
    return {
      tableData: [],
      showDetailsDialog: false,
      selectedRecord: null,
      // 业务字段搜索
      searchTitle: '',
      searchReportType: '',
      searchGeneratedBy: '',
      searchStatus: '',
      // 分页相关
      currentPage: 1,
      pageSize: 10,
      total: 0,
      // 保存完整数据
      originalArchivedData: [],
      originalRejectedData: []
    }
  },
  computed: {
    isAdmin () {
      const role = localStorage.getItem('role')
      return role === 'ROLE_ADMIN' || role === 'ROLE_SUPER_ADMIN'
    }
  },
  async created () {
    if (!this.isAdmin) {
      this.$message.error('您没有访问此页面的权限')
      return
    }
    await this.fetchArchivedData()
  },
  methods: {
    async fetchArchivedData () {
      try {
        const archivedRes = await healthDataArchiveAPI.getArchivedData()
        const rejectedRes = await healthDataArchiveAPI.getRejectedData()

        this.originalArchivedData = Array.isArray(archivedRes.data) ? archivedRes.data : []
        this.originalRejectedData = Array.isArray(rejectedRes.data) ? rejectedRes.data : []

        this.activeTab = 'archived'

        // 重置分页
        this.currentPage = 1

        this.updateTableData()

        if (this.originalArchivedData.length === 0 && this.originalRejectedData.length === 0) {
          this.$message.info('还没有任何数据')
        }
      } catch (e) {
        console.error('加载数据失败:', e)
        if (e.response && e.response.status === 403) {
          this.$message.error('无访问此页面的权限')
        } else if (e.response && e.response.status === 401) {
          this.$message.error('会话已过期，请重新登录')
        } else {
          this.$message.error('加载数据失败: ' + e.message)
        }
      }
    },

    async archiveData () {
      try {
        await healthDataArchiveAPI.archiveHealthData(this.archiveForm)
        this.$message.success('数据归档成功')
        this.showArchiveDialog = false
        this.archiveForm = {
          tableName: '',
          recordId: '',
          reason: '',
          originalData: ''
        }
        await this.fetchArchivedData()
      } catch (e) {
        this.$message.error('归档失败')
      }
    },
    async rejectData () {
      try {
        await healthDataArchiveAPI.rejectHealthData(this.rejectForm)
        this.$message.success('数据拒绝成功')
        this.showRejectDialog = false
        this.rejectForm = {
          tableName: '',
          recordId: '',
          reason: '',
          originalData: ''
        }
        await this.fetchArchivedData()
      } catch (e) {
        this.$message.error('拒绝失败')
      }
    },
    viewDetails (record) {
      this.selectedRecord = record
      this.showDetailsDialog = true
    },
    async confirmRestore (record) {
      this.$confirm('\u786e\u5b9a\u8981\u6062\u590d\u8be5\u8bb0\u5f55\u5417\uff1f\u6062\u590d\u540e\u8be5\u8bb0\u5f55\u5c06\u4ece\u5f52\u6863\u5217\u8868\u4e2d\u79fb\u9664\u3002', '\u786e\u8ba4\u6062\u590d', {
        confirmButtonText: '\u786e\u5b9a',
        cancelButtonText: '\u53d6\u6d88',
        type: 'warning'
      }).then(async () => {
        await this.restoreRecord(record)
      }).catch(() => {
        // \u7528\u6237\u53d6\u6d88\u64cd\u4f5c
      })
    },
    async restoreRecord (record) {
      try {
        await healthDataArchiveAPI.restoreArchiveRecord(record.id)
        this.$message.success('恢复成功，该记录已从归档列表中移除')
        await this.fetchArchivedData()
      } catch (e) {
        console.error('恢复失败:', e)
        this.$message.error('恢复失败: ' + (e.response?.data?.message || e.message))
      }
    },
    async deleteRecord (record) {
      try {
        await healthDataArchiveAPI.permanentlyDeleteArchiveRecord(record.id)
        this.$message.success('删除成功')
        await this.fetchArchivedData()
      } catch (e) {
        console.error('删除失败:', e)
        this.$message.error('删除失败: ' + (e.response?.data?.message || e.message))
      }
    },
    parseOriginalData (jsonStr) {
      try {
        if (!jsonStr) return {}
        return JSON.parse(jsonStr)
      } catch (e) {
        console.error('Failed to parse original data:', e)
        return { '原始数据': jsonStr }
      }
    },
    formatFieldName (key) {
      const nameMap = {
        'id': '报告ID',
        'title': '标题',
        'content': '内容',
        'changeSummary': '变更摘要',
        'reportType': '报告类型',
        'residentId': '居民ID',
        'generatedBy': '生成人',
        'generatedAt': '生成时间',
        'viewed': '是否已查看',
        'archived': '是否已归档',
        'archivedBy': '归档人',
        'archivedAt': '归档时间',
        'reason': '拒绝原因',
        'pastHistory': '既往病史',
        'allergyHistory': '过敏史'
      }
      return nameMap[key] || key
    },
    getOperationTypeTag (action) {
      return action === 'ARCHIVE' ? 'success' : 'danger'
    },
    getReportTitle (record) {
      try {
        if (record.originalData && typeof record.originalData === 'string') {
          const data = JSON.parse(record.originalData)
          return data.title || '未命名'
        }
      } catch (e) {
        console.error('Failed to parse originalData for title:', e)
      }
      return '未命名'
    },
    getReportType (record) {
      try {
        if (record.originalData && typeof record.originalData === 'string') {
          const data = JSON.parse(record.originalData)
          const typeMap = { 'GENERAL': '常规', 'ANNUAL': '年度', 'SPECIAL': '特殊', 'RESIDENT_HISTORY': '居民变更' }
          return typeMap[data.reportType] || data.reportType || '未知'
        }
      } catch (e) {
        console.error('Failed to parse originalData for type:', e)
      }
      return '未知'
    },
    getReportTypeTag (record) {
      try {
        if (record.originalData && typeof record.originalData === 'string') {
          const data = JSON.parse(record.originalData)
          const tagMap = { 'GENERAL': 'info', 'ANNUAL': 'warning', 'SPECIAL': 'danger', 'RESIDENT_HISTORY': 'primary' }
          return tagMap[data.reportType] || 'info'
        }
      } catch (e) {
        console.error('Failed to parse originalData for type tag:', e)
      }
      return 'info'
    },
    getGeneratedBy (record) {
      try {
        if (record.originalData && typeof record.originalData === 'string') {
          const data = JSON.parse(record.originalData)
          return data.generatedBy || '未命名'
        }
      } catch (e) {
        console.error('Failed to parse originalData for generatedBy:', e)
      }
      return '未命名'
    },
    getGeneratedAt (record) {
      try {
        if (record.originalData && typeof record.originalData === 'string') {
          const data = JSON.parse(record.originalData)
          if (data.generatedAt) {
            return this.formatDateTime(data.generatedAt)
          }
        }
      } catch (e) {
        console.error('Failed to parse originalData for generatedAt:', e)
      }
      return '未知'
    },
    getContentSummary (record) {
      try {
        if (record.originalData && typeof record.originalData === 'string') {
          const data = JSON.parse(record.originalData)
          const content = data.content || data.summary || ''
          if (content && typeof content === 'string') {
            return content.substring(0, 60) + (content.length > 60 ? '...' : '')
          }
        }
      } catch (e) {
        console.error('Failed to parse originalData for summary:', e)
      }
      return '无内容'
    },
    getStatusLabel (action) {
      const statusMap = { 'ARCHIVE': '已归档', 'REJECT': '已拒绝' }
      return statusMap[action] || action
    },
    getDisplayableFields (jsonStr) {
      try {
        const data = JSON.parse(jsonStr)
        // 过滤出业务相关字段，隐藏技术字段
        const businessFields = ['id', 'title', 'content', 'reportType', 'residentId', 'generatedBy', 'generatedAt', 'pastHistory', 'allergyHistory', 'viewed', 'archived']
        const filtered = {}
        businessFields.forEach(key => {
          if (data.hasOwnProperty(key)) {
            filtered[key] = data[key]
          }
        })
        return filtered
      } catch (e) {
        console.error('Failed to parse original data:', e)
        return {}
      }
    },
    formatFieldValue (value) {
      if (value === null || value === undefined) {
        return '无'
      }
      if (typeof value === 'boolean') {
        return value ? '是' : '否'
      }
      if (typeof value === 'object') {
        return JSON.stringify(value, null, 2)
      }
      return String(value)
    },
    formatDateTime (dateStr) {
      if (!dateStr) return '未知'
      try {
        return new Date(dateStr).toLocaleString('zh-CN')
      } catch (e) {
        return dateStr
      }
    },
    isJsonString (str) {
      if (typeof str !== 'string') return false
      try {
        JSON.parse(str)
        return true
      } catch (e) {
        return false
      }
    },


    handleSearch () {
      // 重置到第一页
      this.currentPage = 1
      this.updateTableData()
    },
    resetFilters () {
      this.searchTitle = ''
      this.searchReportType = ''
      this.searchGeneratedBy = ''
      this.searchStatus = ''

      // 重置分页
      this.currentPage = 1

      // 重新加载数据
      this.updateTableData()
    },
    handleSizeChange (val) {
      this.pageSize = val
      this.currentPage = 1
      this.updateTableData()
    },
    handleCurrentChange (val) {
      this.currentPage = val
      this.updateTableData()
    },
    async refreshData () {
      await this.fetchArchivedData()
      this.$message.success('数据已刷新')
    },
    updateTableData () {
      // 计算当前页的数据
      const start = (this.currentPage - 1) * this.pageSize
      const end = start + this.pageSize

      // 合并归档和被拒绝数据
      let allData = []
      if (this.originalArchivedData) {
        allData = allData.concat(this.originalArchivedData)
      }
      if (this.originalRejectedData) {
        allData = allData.concat(this.originalRejectedData)
      }

      let filteredData = allData

      // 应用业务字段过滤条件
      if (this.searchTitle) {
        filteredData = filteredData.filter(item => {
          const title = this.getReportTitle(item).toLowerCase()
          return title.includes(this.searchTitle.toLowerCase())
        })
      }

      if (this.searchReportType) {
        filteredData = filteredData.filter(item => {
          try {
            if (item.originalData && typeof item.originalData === 'string') {
              const data = JSON.parse(item.originalData)
              return data.reportType === this.searchReportType
            }
          } catch (e) {
            console.error('Failed to parse originalData for filtering:', e)
          }
          return false
        })
      }

      if (this.searchGeneratedBy) {
        filteredData = filteredData.filter(item => {
          const generatedBy = this.getGeneratedBy(item).toLowerCase()
          return generatedBy.includes(this.searchGeneratedBy.toLowerCase())
        })
      }

      if (this.searchStatus) {
        filteredData = filteredData.filter(item =>
          item.action === this.searchStatus
        )
      }

      // 设置总数
      this.total = filteredData.length

      // 设置当前页数据
      this.tableData = filteredData.slice(start, end)
    },
  }
}
</script>

<style scoped>
/* 页面级样式 */
.archive-container {
  padding: 24px;
  background: #f5f7fa;
  min-height: 100vh;
}

.el-header {
  background: white;
  padding: 20px 24px;
  margin-bottom: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  height: auto;
}

.archive-main {
  background: white;
  border-radius: 8px;
  padding: 20px 24px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

/* 表格搜索容器 */
.search-container {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 0;
  background-color: transparent;
  border-radius: 0;
  box-shadow: none;
  flex-wrap: wrap;
}

.search-container :deep(.el-input) {
  height: 40px !important;
  flex-shrink: 0 !important;
}

.search-container :deep(.el-input__wrapper) {
  height: 40px !important;
  padding: 0 8px !important;
}

.search-container :deep(.el-input input) {
  height: 40px !important;
  line-height: 40px !important;
  font-size: 14px !important;
  padding: 0 !important;
  margin: 0 !important;
}

.search-container :deep(.el-select) {
  height: 40px !important;
  width: 150px !important;
  flex-shrink: 0 !important;
}

.search-container :deep(.el-select__wrapper) {
  height: 40px !important;
  padding: 0 8px !important;
}

.search-container :deep(.el-select__selection) {
  height: 40px !important;
  line-height: 40px !important;
}

.search-container :deep(.el-select__input) {
  height: 40px !important;
  line-height: 40px !important;
  font-size: 14px !important;
}

.search-container :deep(.el-button) {
  height: 40px !important;
  min-height: 40px !important;
  max-height: 40px !important;
  padding: 0 16px !important;
  line-height: 40px !important;
  font-size: 14px !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  flex-shrink: 0 !important;
  min-width: auto !important;
  margin: 0 !important;
  border-radius: 4px !important;
  vertical-align: middle !important;
}

.search-container :deep(.el-button .el-icon) {
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  margin: 0 !important;
}

.search-container :deep(.el-button span) {
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  line-height: 1 !important;
  height: auto !important;
}

/* 表格样式 */
:deep(.business-focused-table) {
  border-radius: 4px;
  overflow: hidden;
}

:deep(.business-focused-table .el-table__header) {
  background-color: #f8f9fa;
}

:deep(.business-focused-table .el-table__header .el-table__cell) {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #333;
  border-bottom: 1px solid #ebeef5;
}

:deep(.business-focused-table .el-table__row) {
  transition: background-color 0.2s;
}

:deep(.business-focused-table .el-table__body-wrapper) {
  background: white;
}

:deep(.el-tag) {
  border-radius: 4px;
  font-size: 12px;
  padding: 4px 10px;
}

:deep(.business-focused-table .el-table__body-wrapper .el-button) {
  height: 32px;
  padding: 0 12px;
  line-height: 32px;
  font-size: 13px;
  margin: 2px 4px;
}

/* 分页样式 */
/* 删除旧的 .el-pagination 样式，使用统一的 .pagination-container */

/* 对话框样式 */
:deep(.el-dialog) {
  border-radius: 8px;
}

:deep(.el-dialog__header) {
  padding: 20px;
  border-bottom: 1px solid #e8eef5;
}

:deep(.el-dialog__body) {
  padding: 20px;
}

:deep(.el-descriptions) {
  background-color: white;
}

:deep(.el-descriptions__label) {
  font-weight: 600;
  color: #333;
}

:deep(.el-descriptions__content) {
  color: #666;
}

.title-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.title-text {
  font-weight: 600;
  color: #333;
  word-break: break-word;
}

.summary-text {
  color: #666;
  font-size: 12px;
  line-height: 1.5;
}

/* 详情对话框容器 */
.details-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.business-info-section,
.report-content-section,
.operation-info-section,
.technical-info-section {
  background-color: #f8f9fa;
  padding: 16px;
  border-radius: 4px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.field-value {
  white-space: pre-wrap;
  word-break: break-word;
  color: #666;
}

:deep(.tech-field .el-descriptions__label) {
  color: #999;
  font-weight: 400;
}

:deep(.tech-field .el-descriptions__content) {
  color: #999;
  font-size: 12px;
  font-family: 'Courier New', monospace;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
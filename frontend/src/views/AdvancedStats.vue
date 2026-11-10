<template>
  <el-container class="advanced-stats-container">
    <el-header class="header-section">
      <div class="header-content">
        <h2 class="page-title">
          <el-icon class="page-title-icon"><DataAnalysis /></el-icon>
          高级健康统计
        </h2>
        <p class="page-description">多维度健康数据分析与统计</p>
      </div>
      <!-- 预加载进度条 -->
      <el-progress 
        v-if="isPreloading" 
        :percentage="preloadProgress" 
        :show-text="false"
        class="preload-progress"
        striped
      />
    </el-header>
    <el-main class="main-content">
      <el-card class="stats-card">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="custom-tabs" :disabled="isPreloading">
          <!-- 查询类统计 -->
          <el-tab-pane label="年龄组统计" name="ageGroup">
            <AgeGroupStats v-if="!isInitializing" />
          </el-tab-pane>
          <el-tab-pane label="问题类型统计" name="issueType">
            <IssueTypeStats v-if="!isInitializing" />
          </el-tab-pane>
          <el-tab-pane label="日期范围统计" name="dateRange">
            <DateRangeStats v-if="!isInitializing" />
          </el-tab-pane>
          
          <!-- 综合统计 -->
          <el-tab-pane label="健康归档统计" name="archive">
            <ArchiveStats v-if="!isInitializing" />
          </el-tab-pane>
          <el-tab-pane label="通知覆盖统计" name="notificationReach">
            <NotificationReachStats v-if="!isInitializing" />
          </el-tab-pane>
          <el-tab-pane label="既往病史分布" name="pastHistory">
            <PastHistoryDistribution v-if="!isInitializing" />
          </el-tab-pane>
          <el-tab-pane label="异常指标占比" name="abnormalIndicator">
            <AbnormalIndicatorStats v-if="!isInitializing" />
          </el-tab-pane>
          
          <!-- 分析报表 -->
          <el-tab-pane label="社区健康档案汇总" name="healthProfileSummary">
            <CommunityHealthProfileSummary v-if="!isInitializing" />
          </el-tab-pane>
          <el-tab-pane label="网格健康状况统计" name="gridHealthStatus">
            <GridHealthStatusStats v-if="!isInitializing" />
          </el-tab-pane>
          <el-tab-pane label="报告生成与查看" name="reportGenerationView">
            <ReportGenerationViewStats v-if="!isInitializing" />
          </el-tab-pane>
          <el-tab-pane label="重点健康问题分析" name="keyHealthIssue">
            <KeyHealthIssueAnalysis v-if="!isInitializing" />
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </el-main>
  </el-container>
</template>

<script>
import AgeGroupStats from './components/AgeGroupStats.vue'
import IssueTypeStats from './components/IssueTypeStats.vue'
import DateRangeStats from './components/DateRangeStats.vue'
import ArchiveStats from './components/ArchiveStats.vue'
import NotificationReachStats from './components/NotificationReachStats.vue'
import PastHistoryDistribution from './components/PastHistoryDistribution.vue'
import AbnormalIndicatorStats from './components/AbnormalIndicatorStats.vue'
import CommunityHealthProfileSummary from './components/CommunityHealthProfileSummary.vue'
import GridHealthStatusStats from './components/GridHealthStatusStats.vue'
import ReportGenerationViewStats from './components/ReportGenerationViewStats.vue'
import KeyHealthIssueAnalysis from './components/KeyHealthIssueAnalysis.vue'
import { advancedHealthStatsAPI } from '@/services/api'

export default {
  name: 'AdvancedStats',
  components: {
    AgeGroupStats,
    IssueTypeStats,
    DateRangeStats,
    ArchiveStats,
    NotificationReachStats,
    PastHistoryDistribution,
    AbnormalIndicatorStats,
    CommunityHealthProfileSummary,
    GridHealthStatusStats,
    ReportGenerationViewStats,
    KeyHealthIssueAnalysis
  },
  data() {
    return {
      activeTab: 'ageGroup',
      isPreloading: true,
      isInitializing: true,
      preloadProgress: 0
    }
  },
  async mounted() {
    // 在页面挂载时立即开始预加载所有数据
    // 同时，先设置isInitializing为false让子组件先挂载
    // 这样可以让子组件的mounted先执行（早期初始化）
    // 但由于v-if="!isInitializing"，组件暂时不会被渲染
    // 所以实际上我们需要等待预加载完成后再渲染
    this.isInitializing = true
    await this.preloadData()
    
    // 预加载完成后，等待一个事件循环确保所有状态更新完成
    await this.$nextTick()
    
    // 再等待下一个$nextTick确保DOM完全更新
    await this.$nextTick()
    
    this.isInitializing = false
  },
  methods: {
    /**
     * 预加载所有统计数据
     * 并行加载所有不需参数的API数据，确保切换标签页时数据立即可用
     */
    async preloadData() {
      try {
        this.isPreloading = true
        this.preloadProgress = 0
        
        // 显示进度条（模拟）
        const progressInterval = setInterval(() => {
          if (this.preloadProgress < 80) {
            this.preloadProgress += Math.random() * 30
          }
        }, 300)
        
        // 执行预加载
        await advancedHealthStatsAPI.preloadAllData()
        
        // 清除进度条更新
        clearInterval(progressInterval)
        this.preloadProgress = 100
      } catch (error) {
        console.error('预加载统计数据失败:', error)
        // 不中断页面加载，允许用户手动查询
      } finally {
        this.isPreloading = false
        // 延迟隐藏进度条，让100%显示一下
        setTimeout(() => {
          this.preloadProgress = 0
        }, 300)
      }
    },
    handleTabChange(tabName) {
      this.activeTab = tabName
    }
  }
}
</script>

<style scoped>
.advanced-stats-container {
  background-color: #f5f7fa;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header-section {
  background: white;
  color: #333;
  padding: 24px 32px !important;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  border-bottom: 1px solid #ebeef5;
  flex-shrink: 0;
}

.preload-progress {
  margin-top: 12px;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  text-align: left;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.page-title-icon {
  font-size: 28px;
  color: var(--color-primary);
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: var(--color-text-secondary);
  font-weight: 400;
}

.main-content {
  padding: 24px 0;
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.stats-card {
  width: 100%;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  border: none;
  overflow: hidden;
  flex: 1;
  display: flex;
  flex-direction: column;
}

:deep(.el-tabs) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

:deep(.el-tabs__header) {
  margin-bottom: 0;
  padding: 0 24px;
  border-bottom: 1px solid #ebeef5;
  background: white;
  flex-shrink: 0;
}

:deep(.custom-tabs .el-tabs__nav-wrap)::after {
  height: 1px;
  background-color: #ebeef5;
}

:deep(.el-tabs__item) {
  height: 48px;
  line-height: 48px;
  color: #606266;
  transition: all 0.3s cubic-bezier(0.645, 0.045, 0.355, 1);
  font-weight: 500;
  padding: 0 16px;
  border: 1px solid transparent;
  border-bottom: none;
}

:deep(.el-tabs__item:hover) {
  color: #409eff;
}

:deep(.el-tabs__item.is-active) {
  color: #409eff;
  font-weight: 600;
  background-color: #ecf5ff;
  border: 1px solid #b3d8ff;
  border-bottom: none;
  border-radius: 4px 4px 0 0;
  margin-bottom: -1px;
  position: relative;
  z-index: 1;
}

:deep(.el-tabs__active-bar) {
  background-color: #409eff;
  height: 2px;
}

:deep(.el-tabs__content) {
  flex: 1;
  overflow: hidden;
}

:deep(.el-tab-pane) {
  padding: 0;
  background: white;
  height: 100%;
  display: flex;
  flex-direction: column;
}

:deep(.el-card__body) {
  padding: 0;
}

:deep(.el-progress) {
  height: 3px;
}

:deep(.el-progress__bar) {
  background-color: #409eff;
}
</style>
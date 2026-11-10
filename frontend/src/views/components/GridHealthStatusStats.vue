<template>
  <div class="stats-component">
    <el-form :inline="true" class="query-form">
      <el-form-item>
        <el-button type="primary" @click="loadData">刷新数据</el-button>
      </el-form-item>
    </el-form>
    
    <div class="stats-summary">
      <div v-if="data" class="summary-cards">
        <el-statistic title="网格数量" :value="data.totalGrids || 0" class="stat-card" />
        <el-statistic title="总报告数" :value="getTotalReports()" class="stat-card" />
      </div>
    </div>
    
    <div ref="chart" class="chart-container"></div>
  </div>
</template>

<script>
import chartMixin from '@/mixins/chartMixin'
import { updateChart } from '@/utils/chartUtils'
import { advancedHealthStatsAPI, getCachedAdvancedStats } from '@/services/api'

export default {
  name: 'GridHealthStatusStats',
  mixins: [chartMixin],
  data() {
    return {
      autoLoad: true
    }
  },
  methods: {
    async loadData() {
      try {
        const res = await getCachedAdvancedStats(
          'getGridHealthStatusStats',
          advancedHealthStatsAPI.getGridHealthStatusStats
        )
        this.data = res.data || { xAxisData: [], seriesData: [] }
        this.updateChart()
      } catch (e) {
        console.error('获取网格健康状况统计失败:', e)
        this.$message.error('加载数据失败')
      }
    },
    getTotalReports() {
      if (!this.data?.seriesData) return 0
      return this.data.seriesData.reduce((sum, val) => sum + (val || 0), 0)
    },
    updateChart() {
      updateChart({
        chart: this.chart,
        data: this.data,
        title: '网格健康状况统计（按报告数）',
        chartType: 'bar',
        color: '#f56c6c'
      })
    }
  }
}
</script>

<style scoped>
@import '@/styles/stats-component.css';

.stats-summary {
  padding: var(--spacing-md) var(--spacing-xl);
  flex-shrink: 0;
  background: linear-gradient(180deg, #fafbfc 0%, var(--color-bg-card) 100%);
  border-bottom: 1px solid var(--color-border-extra-light);
}

.summary-cards {
  display: flex;
  gap: var(--spacing-lg);
  flex-wrap: wrap;
}

.stat-card {
  flex: 1;
  min-width: 200px;
  padding: var(--spacing-base);
  background: linear-gradient(135deg, var(--color-bg-card) 0%, #fafbfc 100%);
  border: 1px solid var(--color-border-extra-light);
  border-radius: var(--radius-md);
  transition: all var(--transition-base);
}

.stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}
</style>

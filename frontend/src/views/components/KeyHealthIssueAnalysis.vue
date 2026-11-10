<template>
  <div class="stats-component">
    <el-form :inline="true" class="query-form">
      <el-form-item>
        <el-button type="primary" @click="loadData">刷新数据</el-button>
      </el-form-item>
    </el-form>
    
    <div class="stats-summary">
      <div v-if="data" class="summary-cards">
        <el-statistic title="关键健康问题类型数" :value="(data.xAxisData || []).length" class="stat-card" />
        <div v-if="data.controlEffectiveness" class="stat-card">
          <div class="stat-label">高血压患者比率</div>
          <div class="stat-value">{{ data.controlEffectiveness['高血压患者比率'] || '-' }}</div>
        </div>
        <div v-if="data.controlEffectiveness" class="stat-card">
          <div class="stat-label">糖尿病患者比率</div>
          <div class="stat-value">{{ data.controlEffectiveness['糖尿病患者比率'] || '-' }}</div>
        </div>
        <div v-if="data.controlEffectiveness" class="stat-card">
          <div class="stat-label">总体健康管理率</div>
          <div class="stat-value">{{ data.controlEffectiveness['总体健康管理率'] || '-' }}</div>
        </div>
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
  name: 'KeyHealthIssueAnalysis',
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
          'getKeyHealthIssueAnalysis',
          advancedHealthStatsAPI.getKeyHealthIssueAnalysis
        )
        this.data = res.data || { xAxisData: [], seriesData: [] }
        this.updateChart()
      } catch (e) {
        console.error('获取重点健康问题分析失败:', e)
        this.$message.error('加载数据失败')
      }
    },
    updateChart() {
      updateChart({
        chart: this.chart,
        data: this.data,
        title: '重点健康问题分布与管控效果',
        chartType: 'bar',
        color: '#e6a23c'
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

.stat-label {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-xs);
  font-weight: var(--font-weight-medium);
}

.stat-value {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
  color: var(--color-text-primary);
}
</style>

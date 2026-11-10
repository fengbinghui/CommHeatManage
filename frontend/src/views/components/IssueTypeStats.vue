<template>
  <div class="stats-component">
    <el-form :inline="true" :model="form" class="query-form">
      <el-form-item label="报告类型">
        <el-select v-model="form.issueType" placeholder="选择报告类型" clearable>
          <el-option label="常规体检报告" value="GENERAL"></el-option>
          <el-option label="专项健康评估报告" value="SPECIAL"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmit">查询</el-button>
      </el-form-item>
    </el-form>
    
    <div ref="chart" class="chart-container"></div>
  </div>
</template>

<script>
import chartMixin from '@/mixins/chartMixin'
import { updateChart } from '@/utils/chartUtils'
import { advancedHealthStatsAPI, getCachedAdvancedStats } from '@/services/api'

export default {
  name: 'IssueTypeStats',
  mixins: [chartMixin],
  data() {
    return {
      form: {
        issueType: ''
      }
    }
  },
  methods: {
    async fetchData() {
      try {
        const params = this.form.issueType ? { issueType: this.form.issueType } : {}
        const res = await getCachedAdvancedStats(
          'getStatsByIssueType',
          () => advancedHealthStatsAPI.getStatsByIssueType(params),
          params
        )
        this.data = res.data || { xAxisData: [], seriesData: [] }
        this.updateChart()
      } catch (e) {
        console.error('获取问题类型统计失败:', e)
        this.$message.error('加载数据失败')
      }
    },
    onSubmit() {
      this.fetchData()
    },
    updateChart() {
      updateChart({
        chart: this.chart,
        data: this.data,
        title: '报告类型统计',
        chartType: 'bar',
        color: '#67c23a',
        emptyText: '请先查询数据'
      })
    }
  }
}
</script>

<style scoped>
@import '@/styles/stats-component.css';
</style>
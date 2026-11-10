<template>
  <div class="stats-component">
    <el-form :inline="true" :model="form" class="query-form">
      <el-form-item label="开始日期">
        <el-date-picker
          v-model="form.startDate"
          type="date"
          placeholder="选择开始日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="结束日期">
        <el-date-picker
          v-model="form.endDate"
          type="date"
          placeholder="选择结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD">
        </el-date-picker>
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
  name: 'DateRangeStats',
  mixins: [chartMixin],
  data() {
    return {
      form: {
        startDate: '',
        endDate: ''
      }
    }
  },
  methods: {
    async fetchData() {
      try {
        if (!this.form.startDate || !this.form.endDate) {
          this.data = { xAxisData: [], seriesData: [] }
          this.updateChart()
          return
        }
        
        const params = {
          startDate: this.form.startDate,
          endDate: this.form.endDate
        }
        const res = await getCachedAdvancedStats(
          'getStatsByDateRange',
          () => advancedHealthStatsAPI.getStatsByDateRange(params),
          params
        )
        this.data = res.data || { xAxisData: [], seriesData: [] }
        this.updateChart()
      } catch (e) {
        console.error('获取日期范围统计失败:', e)
        this.$message.error('加载数据失败')
      }
    },
    onSubmit() {
      if (!this.form.startDate || !this.form.endDate) {
        this.$message.warning('请选择完整的日期范围')
        return
      }
      this.fetchData()
    },
    updateChart() {
      updateChart({
        chart: this.chart,
        data: this.data,
        title: '日期范围健康统计',
        chartType: 'line',
        color: '#409eff',
        emptyText: '请先查询数据'
      })
    }
  }
}
</script>

<style scoped>
@import '@/styles/stats-component.css';
</style>
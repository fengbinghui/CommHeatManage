<template>
  <div class="stats-component">
    <el-form :inline="true" :model="form" class="query-form">
      <el-form-item label="年龄组">
        <el-select v-model="form.ageGroup" placeholder="选择年龄组">
          <el-option label="全部" value=""></el-option>
          <el-option label="儿童(0-14)" value="0-14"></el-option>
          <el-option label="青年(15-35)" value="15-35"></el-option>
          <el-option label="中年(36-60)" value="36-60"></el-option>
          <el-option label="老年(60+)" value="60+"></el-option>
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
  name: 'AgeGroupStats',
  mixins: [chartMixin],
  data() {
    return {
      form: {
        ageGroup: ''
      }
    }
  },
  methods: {
    async fetchData() {
      try {
        const params = this.form.ageGroup ? { ageGroup: this.form.ageGroup } : {}
        const res = await getCachedAdvancedStats(
          'getStatsByAgeGroup',
          () => advancedHealthStatsAPI.getStatsByAgeGroup(params),
          params
        )
        this.data = res.data || { xAxisData: [], seriesData: [] }
        this.updateChart()
      } catch (e) {
        console.error('获取年龄组统计失败:', e)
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
        title: '年龄组健康统计',
        chartType: 'bar',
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
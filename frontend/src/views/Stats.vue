<template>
  <el-container>
    <el-header>
      <h3>健康数据统计</h3>
    </el-header>
    <el-main>
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-item">
              <div class="stat-title">总居民数</div>
              <div class="stat-value">{{stats.totalResidents || 0}}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-item">
              <div class="stat-title">健康报告总数</div>
              <div class="stat-value">{{stats.totalReports || 0}}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-item">
              <div class="stat-title">已归档报告</div>
              <div class="stat-value">{{stats.archivedReports || 0}}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-item">
              <div class="stat-title">活跃用户</div>
              <div class="stat-value">{{stats.activeUsers || 0}}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card>
            <div slot="header">居民状态统计</div>
            <div ref="statusChart" style="height:360px;width:100%"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <div slot="header">报告类型统计</div>
            <div ref="typeChart" style="height:360px;width:100%"></div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
          <el-card>
            <div slot="header">居民年龄分布</div>
            <div ref="ageChart" style="height:360px;width:100%"></div>
          </el-card>
        </el-col>
      </el-row>
    </el-main>
  </el-container>
</template>

<script>
import * as echarts from 'echarts'
import { statsAPI } from '@/services/api'
export default {
  name: 'StatsView',
  data() {
    return {
      stats: {
        totalResidents: 0,
        totalReports: 0,
        archivedReports: 0,
        activeUsers: 0,
        ageGroups: {}
      },
      statusStats: {},
      typeStats: {},
      statusChart: null,
      typeChart: null,
      ageChart: null
    }
  },
  async mounted() {
    await this.fetch()
    this.$nextTick(() => {
      this.renderCharts()
    })
  },
  methods: {
    async fetch() {
      try {
        // 获取总体统计信息
        const statsRes = await statsAPI.getOverallStats()
        this.stats = statsRes.data || {}
        
        // 获取居民状态统计
        const statusRes = await statsAPI.getResidentStatusStats()
        this.statusStats = statusRes.data || {}
        
        // 获取报告类型统计
        const typeRes = await statsAPI.getReportTypeStats()
        this.typeStats = typeRes.data || {}
      } catch (e) {
        this.$message.error('加载统计数据失败')
      }
    },
    renderCharts() {
      this.renderStatusChart()
      this.renderTypeChart()
      this.renderAgeChart()
    },
    renderStatusChart() {
      const container = this.$refs.statusChart
      if (!container) return
      this.statusChart = echarts.init(container)
      
      const statusData = this.statusStats
      const categories = Object.keys(statusData)
      const values = categories.map(k => statusData[k] || 0)
      
      const option = {
        title: { text: '居民状态统计' },
        tooltip: {},
        xAxis: { type: 'category', data: categories },
        yAxis: { type: 'value' },
        series: [{ type: 'bar', data: values }]
      }
      this.statusChart.setOption(option)
    },
    renderTypeChart() {
      const container = this.$refs.typeChart
      if (!container) return
      this.typeChart = echarts.init(container)
      
      const typeData = this.typeStats
      const categories = Object.keys(typeData)
      const values = categories.map(k => typeData[k] || 0)
      
      const option = {
        title: { text: '报告类型统计' },
        tooltip: {},
        xAxis: { type: 'category', data: categories },
        yAxis: { type: 'value' },
        series: [{ type: 'bar', data: values }]
      }
      this.typeChart.setOption(option)
    },
    renderAgeChart() {
      const container = this.$refs.ageChart
      if (!container) return
      this.ageChart = echarts.init(container)
      
      const ageGroups = this.stats.ageGroups || {}
      const categories = Object.keys(ageGroups)
      const values = categories.map(k => ageGroups[k] || 0)
      
      const option = {
        title: { text: '居民年龄分布' },
        tooltip: {},
        xAxis: { type: 'category', data: categories },
        yAxis: { type: 'value' },
        series: [{ type: 'bar', data: values }]
      }
      this.ageChart.setOption(option)
    }
  },
  beforeUnmount() {
    if (this.statusChart) {
      this.statusChart.dispose()
    }
    if (this.typeChart) {
      this.typeChart.dispose()
    }
    if (this.ageChart) {
      this.ageChart.dispose()
    }
  }
}
</script>

<style scoped>
.stat-card {
  text-align: center;
  border-radius: 8px;
  overflow: hidden;
  background: #ffffff;
}

.stat-item {
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 120px;
}

.stat-title {
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: #5a7ba1;
  line-height: 1;
}

:deep(.el-header) {
  padding: 20px 24px;
}

:deep(.el-header) h3 {
  margin: 0;
  color: #333;
  font-size: 20px;
  font-weight: 600;
}

:deep(.el-card) {
  border-radius: 8px;
}

:deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom: 1px solid #e8eef5;
  color: #333;
  font-weight: 500;
}
</style>
import * as echarts from 'echarts'

/**
 * 图表组件通用混入
 * 提取所有ECharts组件的公共逻辑，减少代码重复
 */
export default {
  data() {
    return {
      chart: null,
      data: {}
    }
  },

  async mounted() {
    await this.$nextTick()
    await this.$nextTick()
    await this.waitForContainerReady()
    this.initChart()
    
    if (this.autoLoad) {
      await this.loadData()
    }
    
    window.addEventListener('resize', this.handleResize)
  },

  methods: {
    /**
     * 等待图表容器就绪（有实际尺寸）
     */
    async waitForContainerReady() {
      const container = this.$refs.chart
      if (!container) return
      
      return new Promise((resolve) => {
        const checkSize = () => {
          const rect = container.getBoundingClientRect()
          if (rect.width > 0 && rect.height > 0) {
            resolve()
          } else {
            setTimeout(checkSize, 50)
          }
        }
        checkSize()
      })
    },

    /**
     * 初始化图表实例
     */
    initChart() {
      const container = this.$refs.chart
      if (!container) return
      
      if (this.chart) {
        this.chart.dispose()
      }
      
      this.chart = echarts.init(container)
    },

    /**
     * 处理窗口大小改变
     */
    handleResize() {
      if (this.chart) {
        try {
          this.chart.resize()
        } catch (error) {
          console.warn('Chart resize error:', error)
          this.$nextTick(() => {
            this.updateChart()
          })
        }
      }
    },

    /**
     * 验证数据合法性
     */
    validateChartData(xAxisData, seriesData) {
      const validSeriesData = seriesData.filter(
        item => item !== null && item !== undefined && typeof item === 'number'
      )
      
      return {
        isValid: xAxisData?.length > 0 && validSeriesData.length > 0,
        validSeriesData
      }
    }
  },

  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize)
    if (this.chart) {
      this.chart.dispose()
    }
  }
}

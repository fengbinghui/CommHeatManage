/**
 * ECharts 图表配置工具函数
 * 统一生成图表配置，减少重复代码
 */

/**
 * 生成空状态图表配置
 */
export function createEmptyChartOption(title, emptyText = '暂无数据') {
  return {
    title: {
      text: title,
      left: 'center',
      textStyle: {
        fontSize: 16,
        fontWeight: 'bold'
      }
    },
    textStyle: {
      color: '#909399'
    },
    graphic: {
      elements: [{
        type: 'text',
        left: 'center',
        top: 'center',
        style: {
          text: emptyText,
          fontSize: 18,
          fontWeight: 'bold',
          fill: '#909399'
        }
      }]
    }
  }
}

/**
 * 生成基础图表配置
 */
export function createBaseChartOption({
  title,
  xAxisData,
  seriesData,
  chartType = 'bar',
  color = '#409eff',
  tooltipType = 'axis'
}) {
  const baseOption = {
    title: {
      text: title,
      left: 'center',
      top: '15px',
      textStyle: {
        fontSize: 16,
        fontWeight: 'bold',
        color: '#333'
      }
    },
    tooltip: {
      trigger: tooltipType,
      axisPointer: {
        type: chartType === 'line' ? 'line' : 'shadow'
      }
    },
    grid: {
      left: '8%',
      right: '5%',
      bottom: '3%',
      top: '45px',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: xAxisData
    },
    yAxis: {
      type: 'value'
    }
  }

  if (chartType === 'line') {
    baseOption.series = [{
      data: seriesData,
      type: 'line',
      smooth: true,
      lineStyle: { color },
      itemStyle: { color }
    }]
  } else if (chartType === 'bar') {
    baseOption.series = [{
      data: seriesData,
      type: 'bar',
      itemStyle: { color }
    }]
  }

  return baseOption
}

/**
 * 生成饼图配置
 */
export function createPieChartOption({
  title,
  xAxisData,
  seriesData
}) {
  return {
    title: {
      text: title,
      left: 'center',
      top: '15px',
      textStyle: {
        fontSize: 16,
        fontWeight: 'bold',
        color: '#333'
      }
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: '65%',
      top: 'center'
    },
    series: [{
      name: title,
      type: 'pie',
      radius: '50%',
      center: ['35%', 'center'],
      data: xAxisData.map((label, index) => ({
        value: seriesData[index],
        name: label
      })),
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }]
  }
}

/**
 * 通用的图表更新逻辑
 */
export function updateChart({
  chart,
  data,
  title,
  chartType = 'bar',
  color = '#409eff',
  emptyText = '暂无数据',
  isPieChart = false
}) {
  if (!chart) return

  const xAxisData = data.xAxisData || []
  const seriesData = data.seriesData || []
  const validSeriesData = seriesData.filter(
    item => item !== null && item !== undefined && typeof item === 'number'
  )

  if (xAxisData.length === 0 || validSeriesData.length === 0) {
    chart.setOption(createEmptyChartOption(title, emptyText))
    return
  }

  const option = isPieChart
    ? createPieChartOption({ title, xAxisData, seriesData: validSeriesData })
    : createBaseChartOption({ title, xAxisData, seriesData: validSeriesData, chartType, color })

  chart.setOption(option)
}

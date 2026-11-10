import http from '../api/http'
import { statsDataCache } from './cacheManager'

// 用户认证与管理相关API
export const authAPI = {
  // 用户注册
  register: (data) => http.post('/user/register', data),
  
  // 发送验证码
  sendVerificationCode: (phone) => http.post('/user/send-verification-code', { phone }),
  
  // 验证验证码
  verifyCode: (phone, code) => http.post('/user/verify-code', { phone, code }),
  
  // 重置密码
  resetPassword: (data) => http.post('/user/reset-password', data),
  
  // 用户登录
  login: (data) => http.post('/user/login', data),
  
  // 获取当前用户信息
  getUserProfile: () => http.get('/user/profile'),
  
  // 管理员审批用户
  approveUser: (id) => http.post(`/user/approve/${id}`),
  
  // 管理员停用用户
  deactivateUser: (id) => http.post(`/user/deactivate/${id}`),
  
  // 获取所有用户
  getAllUsers: () => http.get('/user/users'),
  
  // 创建管理员
  createAdmin: (data) => http.post('/user/create-admin', data),
  
  // 管理员创建用户
  createAdminUser: (data) => http.post('/admin/create', data),
  
  // 禁用用户
  disableUser: (id) => http.post(`/admin/${id}/disable`),
  
  // 启用用户
  enableUser: (id) => http.post(`/admin/${id}/enable`),
  
  // 更新用户角色
  updateUserRole: (id, data) => http.put(`/admin/${id}/role`, data),
  
  // 获取当前用户信息(旧接口兼容)
  getCurrentUser: () => http.get('/admin/whoami'),
  
  // 更新个人资料
  updateProfile: (data) => http.put('/admin/profile', data)
}

// 居民信息管理相关API
export const residentAPI = {
  // 添加居民
  addResident: (data) => http.post('/resident/add', data),
  
  // 搜索居民
  searchResident: (params) => http.get('/resident/search', { params }),
  
  // 更新居民信息
  updateResident: (id, data) => http.put(`/resident/${id}/update`, data),
  
  // 获取居民历史记录
  getResidentHistory: (id) => http.get(`/resident/${id}/history`),
  
  // 上传证明文件
  uploadProof: (id, file) => {
    const formData = new FormData()
    formData.append('file', file)
    return http.post(`/resident/${id}/upload-proof`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  
  // 审批居民历史记录
  approveResidentHistory: (historyId) => http.post(`/resident/history/${historyId}/approve`),
  
  // 更新居民状态
  updateResidentStatus: (id, data) => http.put(`/resident/${id}/status`, data),
  
  // 按状态搜索居民
  searchResidentByStatus: (params) => http.get('/admin/health/residents', { params }),
  
  // 冻结居民档案
  freezeResident: (id, reason) => http.put(`/admin/health/resident/${id}/freeze`, { reason }),
  
  // 注销居民档案
  cancelResident: (id, reason) => http.put(`/admin/health/resident/${id}/cancel`, { reason }),
  
  // 激活居民档案
  activateResident: (id, reason) => http.put(`/admin/health/resident/${id}/activate`, { reason }),
  
  // 获取居民详情
  getResidentDetail: (id) => http.get(`/resident/${id}`),

  // 获取当前登录用户的居民信息
  getCurrentResident: () => http.get('/resident/me')
}

// 健康报告相关API
export const healthReportAPI = {
  // 生成健康报告
  generateReport: (data) => http.post('/health-report/generate', data),
  
  // 获取健康报告
  getReport: (id) => http.get(`/health-report/${id}`),
  
  // 归档健康报告
  archiveReport: (id) => http.post(`/health-report/${id}/archive`),
  
  // 标记报告已查看
  markReportViewed: (id) => http.post(`/health-report/${id}/mark-viewed`),
  
  // 获取居民的健康报告
  getResidentReports: (residentId, params) => http.get(`/health-report/resident/${residentId}`, { params }),
  
  // 按类型获取居民的健康报告
  getResidentReportsByType: (residentId, reportType, params) => http.get(`/health-report/resident/${residentId}/type/${reportType}`, { params }),
  
  // 获取所有健康报告（管理员）
  getAllReports: (params) => http.get('/health-report/all', { params })
}

// 健康通知相关API
export const healthNotificationAPI = {
  // 创建健康通知
  createNotification: (data) => http.post('/health-notification/create', data),
  
  // 获取健康通知
  getNotification: (id) => http.get(`/health-notification/${id}`),
  
  // 更新健康通知
  updateNotification: (id, data) => http.put(`/health-notification/${id}`, data),
  
  // 撤销健康通知
  revokeNotification: (id) => http.post(`/health-notification/${id}/revoke`),
  
  // 置顶/取消置顶健康通知
  toggleTopNotification: (id, isTop) => http.post(`/health-notification/${id}/toggle-top`, { isTop }),
  
  // 获取所有健康通知
  getAllNotifications: (params) => http.get('/health-notification/all', { params }),
  
  // 获取有效健康通知
  getActiveNotifications: (params) => http.get('/health-notification/active', { params }),
  
  // 获取置顶健康通知
  getTopNotifications: (params) => http.get('/health-notification/top', { params })
}

// 统计功能相关API
export const statsAPI = {
  // 获取总体统计信息
  getOverallStats: () => http.get('/health-data/statistics'),
  
  // 获取居民状态统计
  getResidentStatusStats: () => http.get('/health-data/resident-status'),
  
  // 获取报告类型统计
  getReportTypeStats: () => http.get('/health-data/report-type')
}

// 高级健康统计相关API
export const advancedHealthStatsAPI = {
  // 按年龄组获取健康统计
  getStatsByAgeGroup: (params = {}) => http.get('/advanced-health-stats/stats-by-age-group', { params }),
  
  // 按问题类型获取健康统计
  getStatsByIssueType: (params = {}) => http.get('/advanced-health-stats/stats-by-issue-type', { params }),
  
  // 按日期范围获取健康统计
  getStatsByDateRange: (params = {}) => http.get('/advanced-health-stats/stats-by-date-range', { params }),
  
  // 获取健康归档统计
  getArchiveStats: () => http.get('/advanced-health-stats/archive-stats'),
  
  // 获取健康通知覆盖统计
  getNotificationReachStats: () => http.get('/advanced-health-stats/notification-reach-stats'),
  
  // 获取既往病史分布统计
  getPastHistoryDistribution: () => http.get('/advanced-health-stats/past-history-distribution'),
  
  // 获取异常指标占比统计
  getAbnormalIndicatorStats: () => http.get('/advanced-health-stats/abnormal-indicator-stats'),
  
  // 生成社区健康档案建立汇总表
  getCommunityHealthProfileSummary: () => http.get('/advanced-health-stats/community-health-profile-summary'),
  
  // 生成各网格居民健康状况统计表
  getGridHealthStatusStats: () => http.get('/advanced-health-stats/grid-health-status-stats'),
  
  // 生成健康报告生成与查看情况统计表
  getReportGenerationViewStats: () => http.get('/advanced-health-stats/report-generation-view-stats'),
  
  // 生成重点健康问题分布与管控效果对比分析表
  getKeyHealthIssueAnalysis: () => http.get('/advanced-health-stats/key-health-issue-analysis'),
  
  // 获取居民健康报告列表
  getResidentHealthReports: (residentId) => http.get(`/advanced-health-stats/resident/${residentId}/health-reports`),
  
  // 获取居民历史健康信息
  getResidentHistoricalInfo: (residentId) => http.get(`/advanced-health-stats/resident/${residentId}/historical-info`),
  
  // 获取居民疫苗接种记录
  getResidentVaccinationRecords: (residentId) => http.get(`/advanced-health-stats/resident/${residentId}/vaccination-records`),
  
  /**
   * 预加载所有统计数据
   * 在进入高级统计页面时调用，并行加载所有不需参数的统计数据
   */
  preloadAllData: async () => {
    const apiCalls = [
      {
        apiName: 'getArchiveStats',
        apiFunc: advancedHealthStatsAPI.getArchiveStats,
        params: {}
      },
      {
        apiName: 'getNotificationReachStats',
        apiFunc: advancedHealthStatsAPI.getNotificationReachStats,
        params: {}
      },
      {
        apiName: 'getPastHistoryDistribution',
        apiFunc: advancedHealthStatsAPI.getPastHistoryDistribution,
        params: {}
      },
      {
        apiName: 'getAbnormalIndicatorStats',
        apiFunc: advancedHealthStatsAPI.getAbnormalIndicatorStats,
        params: {}
      },
      {
        apiName: 'getCommunityHealthProfileSummary',
        apiFunc: advancedHealthStatsAPI.getCommunityHealthProfileSummary,
        params: {}
      },
      {
        apiName: 'getGridHealthStatusStats',
        apiFunc: advancedHealthStatsAPI.getGridHealthStatusStats,
        params: {}
      },
      {
        apiName: 'getReportGenerationViewStats',
        apiFunc: advancedHealthStatsAPI.getReportGenerationViewStats,
        params: {}
      },
      {
        apiName: 'getKeyHealthIssueAnalysis',
        apiFunc: advancedHealthStatsAPI.getKeyHealthIssueAnalysis,
        params: {}
      }
    ]
    
    return statsDataCache.preloadMultiple(apiCalls)
  }
}

/**
 * 获取带缓存的高级统计数据
 * 优先返回缓存数据，如果缓存不存在则调用API
 */
export const getCachedAdvancedStats = async (apiName, apiFunc, params = {}) => {
  return statsDataCache.fetchWithCache(apiName, apiFunc, params)
}

/**
 * 清除高级统计缓存
 */
export const clearAdvancedStatsCache = (apiName, params = {}) => {
  if (apiName) {
    statsDataCache.clear(apiName, params)
  } else {
    statsDataCache.clearAll()
  }
}

// 健康数据归档相关API
export const healthDataArchiveAPI = {
  // 归档健康数据
  archiveHealthData: (data) => http.post('/health-data-archive/archive', data),
  
  // 拒绝健康数据
  rejectHealthData: (data) => http.post('/health-data-archive/reject', data),
  
  // 获取所有归档数据
  getArchivedData: () => http.get('/health-data-archive/archived'),
  
  // 按表名获取归档数据
  getArchivedByTable: (tableName) => http.get(`/health-data-archive/by-table/${tableName}`),
  
  // 获取被拒绝的数据
  getRejectedData: () => http.get('/health-data-archive/rejected'),
  
  // 按日期范围获取归档数据
  getArchivedByDateRange: (params) => http.get('/health-data-archive/by-date-range', { params }),
  
  // 获取归档记录详情
  getArchiveDetail: (id) => http.get(`/health-data-archive/${id}`),
  
  // 恢复（删除）归档记录
  restoreArchiveRecord: (id) => http.delete(`/health-data-archive/${id}`),
  
  // 永久删除归档记录
  permanentlyDeleteArchiveRecord: (id) => http.delete(`/health-data-archive/permanent/${id}`)
}
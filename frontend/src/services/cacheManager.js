/**
 * 高级统计数据缓存管理器
 * 用于实现缓存策略、预加载和数据共享
 */

class StatsDataCache {
  constructor() {
    // 缓存存储
    this.cache = new Map()
    // 缓存时间（毫秒）
    this.cacheTime = 5 * 60 * 1000 // 5分钟
    // 加载中的Promise
    this.loadingPromises = new Map()
    // 预加载队列
    this.preloadQueue = []
  }

  /**
   * 生成缓存键
   */
  getCacheKey(apiName, params = {}) {
    const paramStr = JSON.stringify(params)
    return `${apiName}:${paramStr}`
  }

  /**
   * 设置缓存
   */
  set(apiName, data, params = {}) {
    const key = this.getCacheKey(apiName, params)
    this.cache.set(key, {
      data,
      timestamp: Date.now()
    })
  }

  /**
   * 获取缓存
   */
  get(apiName, params = {}) {
    const key = this.getCacheKey(apiName, params)
    const cached = this.cache.get(key)
    
    if (!cached) return null
    
    // 检查缓存是否过期
    if (Date.now() - cached.timestamp > this.cacheTime) {
      this.cache.delete(key)
      return null
    }
    
    return cached.data
  }

  /**
   * 检查缓存是否存在且未过期
   */
  has(apiName, params = {}) {
    return this.get(apiName, params) !== null
  }

  /**
   * 清除指定的缓存
   */
  clear(apiName, params = {}) {
    const key = this.getCacheKey(apiName, params)
    this.cache.delete(key)
  }

  /**
   * 清除所有缓存
   */
  clearAll() {
    this.cache.clear()
  }

  /**
   * 带缓存的API调用
   */
  async fetchWithCache(apiName, apiFunc, params = {}) {
    // 如果缓存存在，直接返回
    const cached = this.get(apiName, params)
    if (cached) {
      return Promise.resolve(cached)
    }

    // 如果已在加载中，返回正在进行的Promise
    const key = this.getCacheKey(apiName, params)
    if (this.loadingPromises.has(key)) {
      return this.loadingPromises.get(key)
    }

    // 执行API调用
    const promise = apiFunc(params)
      .then(response => {
        this.set(apiName, response, params)
        this.loadingPromises.delete(key)
        return response
      })
      .catch(error => {
        this.loadingPromises.delete(key)
        throw error
      })

    this.loadingPromises.set(key, promise)
    return promise
  }

  /**
   * 预加载多个API数据
   */
  async preloadMultiple(apiCalls) {
    // 过滤掉已有缓存的请求
    const toFetch = apiCalls.filter(
      ({ apiName, params = {} }) => !this.has(apiName, params)
    )

    if (toFetch.length === 0) {
      return Promise.resolve()
    }

    // 并行执行所有预加载请求
    return Promise.allSettled(
      toFetch.map(({ apiName, apiFunc, params = {} }) =>
        this.fetchWithCache(apiName, apiFunc, params).catch(error => {
          console.warn(`预加载 ${apiName} 失败:`, error)
          // 不抛出异常，允许其他预加载继续
        })
      )
    )
  }

  /**
   * 获取缓存统计信息
   */
  getStats() {
    return {
      cacheSize: this.cache.size,
      loadingCount: this.loadingPromises.size,
      cacheKeys: Array.from(this.cache.keys())
    }
  }
}

// 单例导出
export const statsDataCache = new StatsDataCache()

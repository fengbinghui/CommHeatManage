// 权限管理工具
export const permissionManager = {
  // 角色层级定义（数字越大，权限越高）
  roleHierarchy: {
    'ROLE_RESIDENT': 1,
    'ROLE_ADMIN': 2,
    'ROLE_SUPER_ADMIN': 3
  },

  // 获取角色等级
  getRoleLevel(role) {
    if (!role) return 0
    const normalizedRole = role.toString().toUpperCase()
    return this.roleHierarchy[normalizedRole] || 0
  },

  // 检查用户是否有指定权限（支持权限继承）
  hasPermission(userRole, requiredRoles) {
    if (!userRole || !requiredRoles) return false

    const userLevel = this.getRoleLevel(userRole)
    const normalizedRequired = Array.isArray(requiredRoles) 
      ? requiredRoles.map(r => r.toString().toUpperCase())
      : [requiredRoles.toString().toUpperCase()]

    // 检查用户角色等级是否满足任何一个需求角色的等级
    return normalizedRequired.some(reqRole => {
      const reqLevel = this.getRoleLevel(reqRole)
      return userLevel >= reqLevel
    })
  },

  // 检查管理员权限（自动继承普通管理员权限）
  hasAdminPermission(role) {
    if (!role) return false
    return this.getRoleLevel(role) >= this.roleHierarchy['ROLE_ADMIN']
  },

  // 检查超级管理员权限
  hasSuperAdminPermission(role) {
    if (!role) return false
    return this.getRoleLevel(role) >= this.roleHierarchy['ROLE_SUPER_ADMIN']
  },

  // 检查居民权限
  hasResidentPermission(role) {
    if (!role) return false
    return this.getRoleLevel(role) >= this.roleHierarchy['ROLE_RESIDENT']
  },

  // 获取用户角色描述
  getRoleDescription(role) {
    const roleMap = {
      'ROLE_RESIDENT': '居民用户',
      'ROLE_ADMIN': '普通管理员',
      'ROLE_SUPER_ADMIN': '超级管理员'
    }
    return roleMap[role] || '未知角色'
  }
}

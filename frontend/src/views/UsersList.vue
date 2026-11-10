<template>
  <div class="page-wrapper">
    <div class="page-header">
      <h2>👤 用户管理</h2>
      <div class="header-buttons">
        <el-button v-if="isSuperAdmin" type="primary" @click="showCreateAdminDialog = true">创建管理员</el-button>
        <el-button v-if="isAdmin" type="primary" @click="showCreateUserDialog = true">创建用户</el-button>
      </div>
    </div>
    <div class="table-card">
      <div class="table-header">
        <span class="table-title">📋 用户列表</span>
      </div>
      <el-table :data="users" stripe class="users-table">
        <el-table-column prop="id" label="ID" width="70" align="center"/>
        <el-table-column prop="username" label="用户名" show-overflow-tooltip/>
        <el-table-column prop="phone" label="手机号" width="120" show-overflow-tooltip/>
        <el-table-column prop="idCard" label="身份证号" width="140" show-overflow-tooltip/>
        <el-table-column prop="role" label="角色" width="120" align="center">
          <template #default="scope">
            <el-tag :type="getRoleTagType(scope.row.role)" size="small">
              {{ getRoleText(scope.row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button v-if="isAdmin && scope.row.role !== 'ROLE_SUPER_ADMIN'" 
                        size="small" 
                        @click="toggleUserStatus(scope.row)"
                        :type="scope.row.status === 'ACTIVE' ? 'warning' : 'success'">
                {{ scope.row.status === 'ACTIVE' ? '禁用' : '启用' }}
              </el-button>
              <el-button v-if="isSuperAdmin && scope.row.role !== 'ROLE_SUPER_ADMIN'" 
                        size="small" 
                        @click="updateUserRole(scope.row)"
                        type="primary">
                更新角色
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 创建管理员对话框 -->
    <el-dialog v-model="showCreateAdminDialog" title="创建管理员" width="500px" class="custom-dialog">
      <el-form :model="adminForm" label-width="100px" class="dialog-form">
        <el-form-item label="用户名">
          <el-input v-model="adminForm.username"/>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="adminForm.password" type="password"/>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="adminForm.role">
            <el-option label="管理员" value="ROLE_ADMIN"></el-option>
            <el-option label="超级管理员" value="ROLE_SUPER_ADMIN"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="adminForm.phone"/>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="adminForm.idCard"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showCreateAdminDialog = false">取消</el-button>
          <el-button type="primary" @click="createAdmin">创建</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 创建用户对话框 -->
    <el-dialog v-model="showCreateUserDialog" title="创建用户" width="500px" class="custom-dialog">
      <el-form :model="userForm" label-width="100px" class="dialog-form">
        <el-form-item label="用户名">
          <el-input v-model="userForm.username"/>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="userForm.password" type="password"/>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone"/>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="userForm.idCard"/>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="userForm.role">
            <el-option label="居民" value="ROLE_USER"></el-option>
            <el-option label="管理员" value="ROLE_ADMIN"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showCreateUserDialog = false">取消</el-button>
          <el-button type="primary" @click="createUser">创建</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 更新角色对话框 -->
    <el-dialog v-model="showUpdateRoleDialog" title="更新用户角色" width="400px" class="custom-dialog">
      <el-form :model="updateRoleForm" label-width="100px" class="dialog-form">
        <el-form-item label="新角色">
          <el-select v-model="updateRoleForm.role">
            <el-option label="居民" value="ROLE_USER"></el-option>
            <el-option label="管理员" value="ROLE_ADMIN"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showUpdateRoleDialog = false">取消</el-button>
          <el-button type="primary" @click="confirmUpdateRole">确认</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { authAPI } from '@/services/api'
export default {
  name: 'UsersList',
  data() {
    return {
      users: [],
      showCreateAdminDialog: false,
      showCreateUserDialog: false,
      showUpdateRoleDialog: false,
      adminForm: {
        username: '',
        password: '',
        role: 'ROLE_ADMIN',
        phone: '',
        idCard: ''
      },
      userForm: {
        username: '',
        password: '',
        phone: '',
        idCard: '',
        role: 'ROLE_USER'
      },
      updateRoleForm: {
        userId: null,
        role: ''
      }
    }
  },
  computed: {
    isAdmin() {
      const role = localStorage.getItem('role')
      return role === 'ROLE_ADMIN' || role === 'ROLE_SUPER_ADMIN'
    },
    isSuperAdmin() {
      return localStorage.getItem('role') === 'ROLE_SUPER_ADMIN'
    }
  },
  async created() {
    await this.fetchUsers()
  },
  methods: {
    getStatusText(status) {
      const statusMap = {
        'ACTIVE': '启用',
        'INACTIVE': '禁用'
      }
      return statusMap[status] || status
    },
    
    getStatusTagType(status) {
      const typeMap = {
        'ACTIVE': 'success',
        'INACTIVE': 'danger'
      }
      return typeMap[status] || 'info'
    },
    
    getRoleText(role) {
      const roleMap = {
        'ROLE_USER': '居民',
        'ROLE_ADMIN': '管理员',
        'ROLE_SUPER_ADMIN': '超级管理员'
      }
      return roleMap[role] || role
    },
    
    getRoleTagType(role) {
      const typeMap = {
        'ROLE_USER': 'info',
        'ROLE_ADMIN': 'warning',
        'ROLE_SUPER_ADMIN': 'danger'
      }
      return typeMap[role] || 'info'
    },
    
    async fetchUsers() {
      try {
        const res = await authAPI.getAllUsers()
        // 映射后端的 active 字段到前端的 status 字段
        this.users = (res.data || []).map(user => ({
          ...user,
          status: user.active ? 'ACTIVE' : 'INACTIVE'
        }))
      } catch (e) {
        this.$message.error('加载用户列表失败')
      }
    },
    async createAdmin() {
      try {
        await authAPI.createAdmin(this.adminForm)
        this.$message.success('管理员创建成功')
        this.showCreateAdminDialog = false
        this.adminForm = {
          username: '',
          password: '',
          role: 'ROLE_ADMIN',
          phone: '',
          idCard: ''
        }
        await this.fetchUsers()
      } catch (e) {
        this.$message.error('创建管理员失败')
      }
    },
    async createUser() {
      try {
        await authAPI.createAdminUser(this.userForm)
        this.$message.success('用户创建成功')
        this.showCreateUserDialog = false
        this.userForm = {
          username: '',
          password: '',
          phone: '',
          idCard: '',
          role: 'ROLE_USER'
        }
        await this.fetchUsers()
      } catch (e) {
        this.$message.error('创建用户失败')
      }
    },
    async toggleUserStatus(user) {
      try {
        if (user.status === 'ACTIVE') {
          await authAPI.disableUser(user.id)
          this.$message.success('用户已禁用')
        } else {
          await authAPI.enableUser(user.id)
          this.$message.success('用户已启用')
        }
        await this.fetchUsers()
      } catch (e) {
        // 处理服务器返回的模式配错信息
        const errorMsg = e.response?.data || '操作失败'
        if (typeof errorMsg === 'string' && errorMsg.includes('already')) {
          if (errorMsg.includes('disabled')) {
            this.$message.warning('用户已禁用，不需要重复禁用')
          } else if (errorMsg.includes('enabled')) {
            this.$message.warning('用户已启用，不需要重复启用')
          }
        } else {
          this.$message.error(errorMsg)
        }
      }
    },
    updateUserRole(user) {
      this.updateRoleForm.userId = user.id
      this.updateRoleForm.role = user.role
      this.showUpdateRoleDialog = true
    },
    async confirmUpdateRole() {
      try {
        await authAPI.updateUserRole(this.updateRoleForm.userId, {
          role: this.updateRoleForm.role
        })
        this.$message.success('角色更新成功')
        this.showUpdateRoleDialog = false
        await this.fetchUsers()
      } catch (e) {
        this.$message.error('更新角色失败')
      }
    }
  }
}
</script>

<style scoped>
.page-wrapper {
  padding: 24px;
  background: #f5f7fa;
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  background: white;
  padding: 20px 24px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.page-header h2 {
  margin: 0;
  color: #333;
  font-size: 22px;
  font-weight: 600;
}

.header-buttons {
  display: flex;
  gap: 12px;
}

/* 表格卡片 */
.table-card {
  background: white;
  border-radius: 8px;
  padding: 20px 24px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.table-header {
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

:deep(.users-table) {
  border-radius: 4px;
  overflow: hidden;
}

:deep(.users-table .el-table__header) {
  background-color: #f8f9fa;
}

:deep(.users-table .el-table__header .el-table__cell) {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #333;
  border-bottom: 1px solid #ebeef5;
}

:deep(.users-table .el-table__row) {
  transition: background-color 0.2s;
}

:deep(.users-table .el-table__body-wrapper) {
  background: white;
}

:deep(.el-tag) {
  border-radius: 4px;
  font-size: 12px;
  padding: 4px 10px;
}

:deep(.users-table .el-table__body-wrapper .el-button) {
  height: 32px;
  padding: 0 12px;
  line-height: 32px;
  font-size: 13px;
  margin: 2px 4px;
}

:deep(.users-table .el-table__body-wrapper .el-button-group) {
  display: flex;
  gap: 4px;
}

:deep(.custom-dialog) {
  border-radius: 8px;
}

:deep(.custom-dialog .el-dialog__header) {
  padding: 20px;
  border-bottom: 1px solid #e8eef5;
}

:deep(.custom-dialog .el-dialog__body) {
  padding: 20px;
}

.dialog-form {
  padding: 8px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 10px;
}

:deep(.dialog-footer .el-button) {
  height: 36px;
  padding: 0 16px;
  line-height: 36px;
  font-size: 14px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
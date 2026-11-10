<template>
  <el-container>
    <el-header>
      <el-button type="text" @click="$router.go(-1)">返回</el-button>
      <el-button type="primary" @click="editMode = !editMode">{{ editMode ? '取消编辑' : '编辑' }}</el-button>
    </el-header>
    <el-main>
      <el-card style="max-width: 900px; margin: 20px auto" v-loading="loading">
        <template #header>
          <div class="card-header">
            <span>个人资料</span>
          </div>
        </template>
        
        <div v-if="!editMode">
          <!-- 显示模式 -->
          <el-descriptions :column="2" v-if="user">
            <el-descriptions-item label="用户名">{{ user.username }}</el-descriptions-item>
            <el-descriptions-item label="真实姓名">{{ user.realName || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ user.phone || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="身份证号">{{ user.idCard || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="地址">{{ user.address || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="角色">{{ getRoleText(user.role) }}</el-descriptions-item>
            <el-descriptions-item label="账户状态">
              <el-tag :type="user.active ? 'success' : 'danger'">
                {{ user.active ? '激活' : '禁用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="邮箱验证">
              <el-tag :type="user.emailVerified ? 'success' : 'info'">
                {{ user.emailVerified ? '已验证' : '未验证' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间" v-if="user.createdAt">
              {{ formatDateTime(user.createdAt) }}
            </el-descriptions-item>
            <el-descriptions-item label="最后登录" v-if="user.lastLoginAt">
              {{ formatDateTime(user.lastLoginAt) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div v-else>
          <!-- 编辑模式 -->
          <el-form :model="editForm" label-width="100px">
            <el-form-item label="真实姓名">
              <el-input v-model="editForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="editForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="身份证号">
              <el-input v-model="editForm.idCard" placeholder="请输入身份证号" />
            </el-form-item>
            <el-form-item label="地址">
              <el-input v-model="editForm.address" placeholder="请输入地址" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveProfile" :loading="saving">保存</el-button>
              <el-button @click="editMode = false">取消</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-card>
    </el-main>
  </el-container>
</template>

<script>
import { authAPI } from '@/services/api'

export default {
  name: 'UserProfile',
  data() {
    return {
      user: null,
      editForm: {
        realName: '',
        phone: '',
        idCard: '',
        address: ''
      },
      editMode: false,
      loading: false,
      saving: false
    }
  },
  async created() {
    await this.loadUserProfile()
  },
  methods: {
    async loadUserProfile() {
      this.loading = true
      try {
        const res = await authAPI.getCurrentUser()
        this.user = res.data
        // 初始化编辑表单
        this.editForm = {
          realName: this.user.realName || '',
          phone: this.user.phone || '',
          idCard: this.user.idCard || '',
          address: this.user.address || ''
        }
      } catch (err) {
        this.$message.error('加载用户信息失败')
        console.error(err)
      } finally {
        this.loading = false
      }
    },
    async saveProfile() {
      this.saving = true
      try {
        // 调用更新用户信息的API
        const res = await authAPI.updateProfile(this.editForm)
        this.$message.success('保存成功')
        this.editMode = false
        // 更新本地数据
        if (res.data) {
          this.user = res.data
        }
      } catch (err) {
        console.error('保存个人资料失败', err)
        if (err.response?.status === 401) {
          this.$message.error('未授权，请重新登录')
        } else if (err.response?.status === 403) {
          this.$message.error('权限不足')
        } else {
          this.$message.error(err.response?.data || '保存失败')
        }
      } finally {
        this.saving = false
      }
    },
    getRoleText(role) {
      const roleMap = {
        'ROLE_SUPER_ADMIN': '超级管理员',
        'ROLE_ADMIN': '管理员',
        'ROLE_USER': '用户'
      }
      return roleMap[role] || role
    },
    formatDateTime(dateTime) {
      if (!dateTime) return ''
      return new Date(dateTime).toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
.el-container {
  height: 100vh;
}

.el-header {
  padding: 20px 24px;
  display: flex;
  gap: 10px;
  align-items: center;
}

:deep(.el-card) {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-card__header) {
  padding: 20px;
  border-bottom: 1px solid #e8eef5;
}

:deep(.el-card__body) {
  padding: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #333;
  font-size: 16px;
}

:deep(.el-descriptions) {
  background: #f8f9fb;
  padding: 16px;
  border-radius: 6px;
}

:deep(.el-descriptions-item__label) {
  color: #606266;
  font-weight: 500;
}

:deep(.el-descriptions-item__content) {
  color: #333;
}

:deep(.el-form-item__label) {
  color: #606266;
  font-weight: 500;
}

:deep(.el-tag) {
  border-radius: 3px;
  font-size: 12px;
  padding: 4px 8px;
}

:deep(.el-button--text) {
  color: #5a7ba1;
  padding: 0;
  margin-right: 10px;
}
</style>

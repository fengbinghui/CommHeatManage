<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <div class="logo-wrapper">
          <el-icon class="logo-icon">
            <Document />
          </el-icon>
        </div>
        <h1>社区健康管理</h1>
        <p>Community Health Management System</p>
      </div>

      <el-form :model="form"
               class="login-form"
               label-width="auto">
        <el-form-item label="用户名"
                      class="form-item-with-label">
          <el-input v-model="form.username"
                    placeholder="请输入用户名">
            <template #prefix>
              <el-icon>
                <User />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="密码"
                      class="form-item-with-label">
          <el-input v-model="form.password"
                    :type="showPassword ? 'text' : 'password'"
                    placeholder="请输入密码"
                    @keyup.enter="submit">
            <template #prefix>
              <el-icon>
                <Lock />
              </el-icon>
            </template>
            <template #suffix>
              <el-icon class="password-toggle"
                       @click="togglePassword">
                <View v-if="showPassword" />
                <Hide v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item class="button-group">
          <el-button type="primary"
                     class="submit-btn"
                     @click="submit"
                     :loading="loading">登 录</el-button>
        </el-form-item>

        <div class="login-footer">
          <el-button type="text"
                     class="link-btn"
                     @click="$router.push({ name: 'Register' })">新用户注册</el-button>
          <el-divider direction="vertical"></el-divider>
          <el-button type="text"
                     class="link-btn"
                     @click="handleForgotPassword">忘记密码</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { authAPI } from '@/services/api'
import { User, Lock, View, Hide, Document } from '@element-plus/icons-vue'

export default {
  name: 'LoginView',
  components: {
    User,
    Lock,
    View,
    Hide,
    Document
  },

  data () {
    return {
      form: {
        username: '',
        password: ''
      },
      loading: false,
      showPassword: false
    }
  },
  methods: {
    togglePassword () {
      this.showPassword = !this.showPassword
    },
    handleForgotPassword () {
      this.$router.push({ name: 'ForgotPassword' })
    },
    async submit () {
      // 验证输入
      if (!this.form.username || !this.form.password) {
        this.$message.warning('请输入用户名和密码')
        return
      }

      // 登录前清除旧token，防止路由守卫干扰
      localStorage.removeItem('token')
      localStorage.removeItem('role')

      this.loading = true
      try {
        const res = await authAPI.login(this.form)
        const data = res.data

        // 处理响应数据
        let token, role
        if (data && typeof data === 'object' && data.token) {
          // 标准响应格式：{token: '...', role: '...'}
          token = data.token
          role = data.role || 'ROLE_USER'
        } else {
          // 备用格式
          token = data
          role = 'ROLE_USER'
        }

        if (!token) {
          this.$message.error('登录失败：无效的响应')
          return
        }

        // 保存token和role
        localStorage.setItem('token', token)
        localStorage.setItem('role', role)

        // 显示成功消息并跳转
        this.$message.success('登录成功')
        console.log('登录成功，角色:', role)

        // 跳转到主页
        this.$router.push({ name: 'DashboardHome' })
      } catch (err) {
        console.error('登录错误:', err)

        // 更好的错误处理
        if (err.response) {
          const status = err.response.status
          const message = err.response.data

          if (status === 401) {
            if (message === 'invalid credentials') {
              this.$message.error('用户名或密码错误')
            } else {
              this.$message.error('认证失败，请检查登录信息')
            }
          } else if (status === 403) {
            if (message === 'account_not_active') {
              this.$message.error('账户未激活，请联系管理员')
            } else {
              this.$message.error('没有访问权限')
            }
          } else {
            this.$message.error(typeof message === 'string' ? message : '登录失败')
          }
        } else if (err.request) {
          this.$message.error('网络连接失败，请检查网络')
        } else {
          this.$message.error('登录失败，请稍后重试')
        }
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100vh;
  background: linear-gradient(135deg, #ecf0f3 0%, #d8e0e8 50%, #c5d1db 100%);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto,
    'Helvetica Neue', Arial, sans-serif;
  position: relative;
  overflow: hidden;
}

.login-container::before {
  content: '';
  position: absolute;
  width: 500px;
  height: 500px;
  background: rgba(91, 159, 210, 0.03);
  border-radius: 50%;
  top: -100px;
  right: -100px;
  pointer-events: none;
  z-index: 0;
}

.login-container::after {
  content: '';
  position: absolute;
  width: 400px;
  height: 400px;
  background: rgba(91, 159, 210, 0.02);
  border-radius: 50%;
  bottom: -50px;
  left: -100px;
  pointer-events: none;
  z-index: 0;
}

.login-box {
  width: 380px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  padding: 45px 40px;
  animation: slideIn 0.5s ease-out;
  position: relative;
  z-index: 10;
  border: 1px solid rgba(255, 255, 255, 0.5);
  pointer-events: auto;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 35px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.logo-wrapper {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  background: linear-gradient(
    135deg,
    rgba(90, 123, 161, 0.1) 0%,
    rgba(90, 123, 161, 0.05) 100%
  );
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(90, 123, 161, 0.15);
}

.logo-icon {
  font-size: 32px;
  color: #5a7ba1;
}

.login-header h1 {
  margin: 0 0 8px 0;
  font-size: 28px;
  font-weight: 600;
  color: #2c3e50;
  letter-spacing: 0.5px;
  background: linear-gradient(135deg, #2c3e50 0%, #5b9fd2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.login-header p {
  margin: 0;
  font-size: 12px;
  color: #a0a8b8;
  letter-spacing: 0.3px;
  font-weight: 400;
}

.login-form {
  margin: 0;
}

.form-item-with-label :deep(.el-form-item__label) {
  color: #2c3e50;
  font-weight: 500;
  font-size: 13px;
  padding: 0 !important;
  line-height: 40px !important;
  height: 40px !important;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  text-align: left;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 24px;
  display: flex;
  align-items: center;
}

.login-form :deep(.el-form-item__label) {
  margin-right: 12px;
}

.login-form :deep(.el-form-item__content) {
  line-height: 40px;
  flex: 1;
}

.login-form :deep(.el-input__inner) {
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  font-size: 14px;
  padding: 8px 12px !important;
  transition: all 0.3s ease;
  background-color: #fafbfc;
  height: 40px !important;
  line-height: 24px !important;
  box-sizing: border-box;
}

.login-form :deep(.el-input__inner)::placeholder {
  color: #bbb;
}

.login-form :deep(.el-input__inner):focus {
  border-color: #5b9fd2;
  background-color: #fff;
  box-shadow: 0 0 0 2px rgba(91, 159, 210, 0.1);
}

.login-form :deep(.el-input) {
  width: 100%;
}

.login-form :deep(.el-input__wrapper) {
  padding: 0 !important;
  background-color: transparent !important;
}

.login-form :deep(.el-input__prefix) {
  color: #aaa;
  font-size: 14px;
  left: 12px;
  display: flex;
  align-items: center;
}

.login-form :deep(.el-input__suffix) {
  right: 12px;
  display: flex;
  align-items: center;
}

.login-form :deep(.el-input__clearBtn) {
  display: none !important;
}

.login-form :deep(.el-input__clearBtn):hover {
  color: #5b9fd2;
}

.password-toggle {
  color: #7a8a9a;
  cursor: pointer;
  transition: color 0.3s ease;
  user-select: none;
  font-size: 14px;
  display: flex;
  align-items: center;
}

.password-toggle:hover {
  color: #5b9fd2;
}

.password-toggle :deep(svg) {
  width: 1em;
  height: 1em;
}

.button-group {
  margin-bottom: 20px;
  margin-top: 30px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 500;
  border: none;
  border-radius: 6px;
  background-color: #5b9fd2 !important;
  color: white;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  letter-spacing: 0.8px;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(91, 159, 210, 0.25);
  pointer-events: auto;
}

.submit-btn:hover {
  background-color: #4a8bc2 !important;
  box-shadow: 0 6px 16px rgba(91, 159, 210, 0.4);
  transform: translateY(-2px);
}

.submit-btn:active {
  background-color: #3d6fa3 !important;
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(91, 159, 210, 0.25);
}

.login-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  text-align: center;
  margin-top: 20px;
  gap: 0;
}

.link-btn {
  color: #7a8a9a;
  font-size: 13px;
  padding: 6px 10px;
  transition: all 0.3s ease;
  text-decoration: none;
  background: none !important;
  border: none !important;
  cursor: pointer;
  font-weight: 500;
  pointer-events: auto;
}

.link-btn:hover {
  color: #5b9fd2;
}

.link-btn:focus {
  outline: none;
}

.login-footer :deep(.el-divider--vertical) {
  background-color: #e8e8e8;
  margin: 0 2px;
  height: 16px;
}
</style>
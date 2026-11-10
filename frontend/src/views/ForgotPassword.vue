<template>
  <div class="forgot-password-container">
    <div class="forgot-password-box">
      <div class="forgot-password-header">
        <div class="logo-wrapper">
          <el-icon class="logo-icon"><Lock /></el-icon>
        </div>
        <h1>重置密码</h1>
        <p>请填写您的账户信息以重置密码</p>
      </div>
      
      <el-form :model="form" class="forgot-password-form" label-width="auto">
        <el-form-item label="用户名" class="form-item-with-label">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="手机号" class="form-item-with-label">
          <el-input 
            v-model="form.phone" 
            placeholder="请输入手机号"
          >
            <template #prefix>
              <el-icon><Phone /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="身份证号" class="form-item-with-label">
          <el-input 
            v-model="form.idCard" 
            placeholder="请输入身份证号"
          >
            <template #prefix>
              <el-icon><Postcard /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="新密码" class="form-item-with-label">
          <el-input 
            v-model="form.newPassword" 
            :type="showPassword ? 'text' : 'password'"
            placeholder="请输入新密码"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
            <template #suffix>
              <el-icon class="password-toggle" @click="togglePassword">
                <View v-if="showPassword" />
                <Hide v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item class="button-group">
          <el-button type="primary" class="submit-btn" @click="submit" :loading="loading">重置密码</el-button>
        </el-form-item>
        
        <div class="forgot-password-footer">
          <span class="footer-text">想起密码了？</span>
          <el-button type="text" class="link-btn" @click="$router.push({ name: 'Login' })">返回登录</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { authAPI } from '@/services/api'
import { User, Lock, Phone, Postcard, View, Hide } from '@element-plus/icons-vue'

export default {
  name: 'ForgotPasswordView',
  components: {
    User,
    Lock,
    Phone,
    Postcard,
    View,
    Hide
  },
  data() {
    return {
      form: {
        username: '',
        phone: '',
        idCard: '',
        newPassword: ''
      },
      loading: false,
      showPassword: false
    }
  },
  methods: {
    togglePassword() {
      this.showPassword = !this.showPassword
    },
    async submit() {
      // 验证输入
      if (!this.form.username || !this.form.phone || !this.form.idCard || !this.form.newPassword) {
        this.$message.warning('请填写完整信息')
        return
      }

      // 验证手机号格式
      const phoneRegex = /^1[3-9]\d{9}$/
      if (!phoneRegex.test(this.form.phone)) {
        this.$message.error('手机号格式不正确')
        return
      }

      // 验证身份证号格式（简单验证）
      const idCardRegex = /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/
      if (!idCardRegex.test(this.form.idCard)) {
        this.$message.error('身份证号格式不正确')
        return
      }

      // 验证密码强度
      if (this.form.newPassword.length < 6) {
        this.$message.error('密码长度不能少于6位')
        return
      }

      this.loading = true
      try {
        await authAPI.resetPassword(this.form)
        this.$message.success('密码重置成功，请使用新密码登录')
        this.$router.push({ name: 'Login' })
      } catch (err) {
        const msg = err && err.response && err.response.data ? err.response.data : '密码重置失败'
        this.$message.error(msg)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.forgot-password-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100vh;
  background: linear-gradient(135deg, #ecf0f3 0%, #d8e0e8 50%, #c5d1db 100%);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  position: relative;
  overflow: hidden;
}

.forgot-password-container::before {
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

.forgot-password-container::after {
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

.forgot-password-box {
  width: 420px;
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

.forgot-password-header {
  text-align: center;
  margin-bottom: 35px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.logo-wrapper {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, rgba(90, 123, 161, 0.1) 0%, rgba(90, 123, 161, 0.05) 100%);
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

.forgot-password-header h1 {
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

.forgot-password-header p {
  margin: 0;
  font-size: 12px;
  color: #a0a8b8;
  letter-spacing: 0.3px;
  font-weight: 400;
}

.forgot-password-form {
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

.forgot-password-form :deep(.el-form-item) {
  margin-bottom: 24px;
  display: flex;
  align-items: center;
}

.forgot-password-form :deep(.el-form-item__label) {
  margin-right: 12px;
}

.forgot-password-form :deep(.el-form-item__content) {
  line-height: 40px;
  flex: 1;
}

.forgot-password-form :deep(.el-input__inner) {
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

.forgot-password-form :deep(.el-input__inner)::placeholder {
  color: #bbb;
}

.forgot-password-form :deep(.el-input__inner):focus {
  border-color: #5b9fd2;
  background-color: #fff;
  box-shadow: 0 0 0 2px rgba(91, 159, 210, 0.1);
}

.forgot-password-form :deep(.el-input) {
  width: 100%;
}

.forgot-password-form :deep(.el-input__wrapper) {
  padding: 0 !important;
  background-color: transparent !important;
}

.forgot-password-form :deep(.el-input__prefix) {
  color: #aaa;
  font-size: 14px;
  left: 12px;
  display: flex;
  align-items: center;
}

.forgot-password-form :deep(.el-input__suffix) {
  right: 12px;
  display: flex;
  align-items: center;
}

.password-toggle {
  cursor: pointer;
  color: #aaa;
  transition: color 0.3s;
}

.password-toggle:hover {
  color: #5b9fd2;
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

.forgot-password-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  text-align: center;
  margin-top: 20px;
  gap: 8px;
}

.footer-text {
  color: #7a8a9a;
  font-size: 13px;
}

.link-btn {
  color: #5b9fd2;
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
  color: #4a8bc2;
}

.link-btn:focus {
  outline: none;
}
</style>

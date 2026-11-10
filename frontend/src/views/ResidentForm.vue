<template>
  <div class="form-page">
    <!-- 页面顶部 -->
    <div class="form-header">
      <h2>{{ isEdit ? '📝 编辑居民信息' : '➕ 新增居民' }}</h2>
      <p>{{ isEdit ? '修改和更新居民的基本信息' : '填写居民的基本信息，创建新的居民档案' }}</p>
    </div>

    <!-- 表单卡片 -->
    <el-card class="form-card">
      <el-form :model="form"
               ref="formRef"
               label-width="100px"
               class="resident-form">
        <!-- 基本信息区域 -->
        <div class="form-section">
          <div class="section-title">👤 基本信息</div>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="姓名"
                            prop="name">
                <el-input v-model="form.name"
                          placeholder="请输入姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="性别"
                            prop="gender">
                <el-select v-model="form.gender"
                           placeholder="请选择性别"
                           style="width: 100%;">
                  <el-option label="男"
                             value="男"></el-option>
                  <el-option label="女"
                             value="女"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="年龄"
                            prop="age">
                <el-input v-model="form.age"
                          type="number"
                          placeholder="请输入年龄" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="电话"
                            prop="phone">
                <el-input v-model="form.phone"
                          placeholder="请输入联系电话" />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 身份证明区域 -->
        <div class="form-section">
          <div class="section-title">🆔 身份证明</div>
          <el-form-item label="身份证号"
                        prop="idCard">
            <el-input v-model="form.idCard"
                      placeholder="请输入身份证号" />
          </el-form-item>
          <el-form-item label="地址"
                        prop="address">
            <el-input v-model="form.address"
                      placeholder="请输入居住地址" />
          </el-form-item>
        </div>

        <!-- 健康信息区域 -->
        <div class="form-section">
          <div class="section-title">🏥 健康信息</div>
          <el-form-item label="既往病史"
                        prop="pastHistory">
            <el-input v-model="form.pastHistory"
                      type="textarea"
                      :rows="3"
                      placeholder="请输入既往病史，如无则留空" />
          </el-form-item>
          <el-form-item label="过敏史"
                        prop="allergyHistory">
            <el-input v-model="form.allergyHistory"
                      type="textarea"
                      :rows="3"
                      placeholder="请输入过敏史，如无则留空" />
          </el-form-item>
        </div>

        <!-- 按钮区域 -->
        <div class="form-actions">
          <el-button type="primary"
                     size="large"
                     @click="onSubmit">
            {{ isEdit ? '💾 保存修改' : '✨ 新增居民' }}
          </el-button>
          <el-button size="large"
                     @click="goBack">← 返回</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { residentAPI } from '@/services/api'
export default {
  name: 'ResidentForm',
  props: {
    residentId: {
      type: [String, Number],
      default: null
    }
  },
  data () {
    return {
      form: {
        name: '',
        gender: '',
        age: null,
        idCard: '',
        phone: '',
        address: '',
        pastHistory: '',
        allergyHistory: ''
      },
      isEdit: false
    }
  },
  async created () {
    try {
      // 优先使用 props 中的 residentId，其次使用路由参数
      const id = this.residentId || this.$route.params.id
      if (id) {
        this.isEdit = true
        await this.loadResident(id)
      }
    } catch (error) {
      console.error('加载居民信息失败:', error)
      this.$message.error('加载居民信息失败')
    }
  },
  methods: {
    async loadResident (id) {
      try {
        const res = await residentAPI.getResidentHistory(id)
        const resident = res.data.resident
        this.form = {
          name: resident.name,
          gender: resident.gender,
          age: resident.age,
          idCard: resident.idCard,
          phone: resident.phone,
          address: resident.address,
          pastHistory: resident.pastHistory,
          allergyHistory: resident.allergyHistory
        }
      } catch (e) {
        this.$message.error('加载居民信息失败')
      }
    },
    async onSubmit () {
      try {
        console.log('开始提交居民数据, isEdit:', this.isEdit)
        console.log('提交的数据:', this.form)
        if (this.isEdit) {
          const id = this.residentId || this.$route.params.id
          console.log('更新居民，ID:', id)
          await residentAPI.updateResident(id, this.form)
          this.$message.success('已提交变更，等待管理员审批')
          this.goBack()
        } else {
          console.log('新增居民')
          const res = await residentAPI.addResident(this.form)
          console.log('新增居民响应:', res)
          this.$message.success('新增成功')
          this.goBack()
        }
      } catch (e) {
        console.error('保存失败，错误详情:', e)
        const errorMsg = e.response?.data || e.message || '保存失败'
        this.$message.error('保存失败: ' + errorMsg)
      }
    },
    goBack () {
      // 优先谎试发送 emit，其次才是使用 $router.go(-1)
      if (this.$emit && this.$parent && this.$parent.$options.name === 'Dashboard') {
        // This condition is tricky to get right with nested routes.
        // In the new architecture, we should primarily rely on router.
        this.$router.push({ name: 'Residents' })
      } else {
        this.$router.push({ name: 'Residents' })
      }
    }
  }
}
</script>

<style scoped>
.form-page {
  padding: 24px;
  background: #f5f7fa;
  min-height: 100vh;
}

/* 页面顶部 */
.form-header {
  margin-bottom: 24px;
  background: white;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.form-header h2 {
  margin: 0 0 8px 0;
  color: #2c3e50;
  font-size: 24px;
  font-weight: 600;
}

.form-header p {
  margin: 0;
  color: #7a8a9a;
  font-size: 14px;
}

/* 表单卡片 */
.form-card {
  max-width: 800px;
  margin: 0 auto;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

:deep(.form-card .el-card__body) {
  padding: 32px;
}

.resident-form {
  width: 100%;
}

/* 表单分区 */
.form-section {
  margin-bottom: 28px;
  padding-bottom: 24px;
  border-bottom: 1px solid #ebeef5;
}

.form-section:last-child {
  border-bottom: none;
  margin-bottom: 24px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

/* 表单项 */
:deep(.resident-form .el-form-item) {
  margin-bottom: 16px;
}

:deep(.resident-form .el-form-item__label) {
  color: #606266;
  font-weight: 500;
  font-size: 14px;
}

:deep(.resident-form .el-input__wrapper) {
  border-color: #dcdfe6;
}

:deep(.resident-form .el-input__wrapper:hover) {
  border-color: #b1b3b9;
}

:deep(.resident-form .el-input__inner) {
  font-size: 14px;
}

:deep(.resident-form .el-textarea__inner) {
  font-size: 14px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto,
    'Helvetica Neue', Arial, sans-serif;
}

/* 按钮区域 */
.form-actions {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 12px;
  justify-content: center;
}

:deep(.form-actions .el-button) {
  min-width: 140px;
  font-weight: 500;
  border-radius: 4px;
  transition: all 0.3s ease;
}

:deep(.form-actions .el-button--primary) {
  background-color: #5b9fd2;
  border-color: #5b9fd2;
}

:deep(.form-actions .el-button--primary:hover) {
  background-color: #4a8bc2;
  border-color: #4a8bc2;
  box-shadow: 0 2px 12px rgba(91, 159, 210, 0.3);
}

:deep(.form-actions .el-button:not(.el-button--primary)) {
  color: #606266;
  border-color: #dcdfe6;
}

:deep(.form-actions .el-button:not(.el-button--primary):hover) {
  color: #5b9fd2;
  border-color: #5b9fd2;
  background-color: #f5f7fa;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .form-page {
    padding: 12px;
  }

  .form-header {
    padding: 16px;
    margin-bottom: 16px;
  }

  .form-header h2 {
    font-size: 20px;
  }

  :deep(.form-card .el-card__body) {
    padding: 16px;
  }

  .form-actions {
    flex-direction: column;
  }

  :deep(.form-actions .el-button) {
    min-width: auto;
    width: 100%;
  }

  :deep(.resident-form .el-col) {
    margin-bottom: 16px;
  }
}
</style>
<template>
  <div class="form-page">
    <!-- 页面顶部 -->
    <div class="form-header">
      <h2 class="page-title">
        <el-icon class="page-title-icon">{{ isEdit ? '<Edit />' : '<Plus />' }}</el-icon>
        {{ isEdit ? '编辑居民信息' : '新增居民' }}
      </h2>
      <p class="page-description">{{ isEdit ? '修改和更新居民的基本信息' : '填写居民的基本信息，创建新的居民档案' }}</p>
    </div>

    <!-- 表单卡片 -->
    <el-card class="form-card">
      <el-form :model="form"
               ref="formRef"
               label-width="100px"
               class="resident-form">
        <!-- 基本信息区域 -->
        <div class="form-section">
          <div class="section-title">
            <el-icon class="section-icon">
              <User />
            </el-icon>
            基本信息
          </div>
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
          <div class="section-title">
            <el-icon class="section-icon">
              <Postcard />
            </el-icon>
            身份证明
          </div>
          <el-form-item label="身份证号"
                        prop="idCard">
            <el-input v-model="form.idCard"
                      placeholder="请输入身份证号"
                      :disabled="true" />
          </el-form-item>
          <el-form-item label="地址"
                        prop="address">
            <el-input v-model="form.address"
                      placeholder="请输入居住地址" />
          </el-form-item>
        </div>

        <!-- 健康信息区域 -->
        <div class="form-section">
          <div class="section-title">
            <el-icon class="section-icon">
              <FirstAidKit />
            </el-icon>
            健康信息
          </div>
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
            <el-icon>
              <Check />
            </el-icon>
            <span>{{ isEdit ? '保存修改' : '新增居民' }}</span>
          </el-button>
          <el-button size="large"
                     @click="goBack">
            <el-icon>
              <Back />
            </el-icon>
            <span>返回</span>
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { residentAPI } from '@/services/api'
import { User, Postcard, FirstAidKit, Edit, Plus, Check, Back } from '@element-plus/icons-vue'

export default {
  name: 'ResidentEdit',
  components: {
    User,
    Postcard,
    FirstAidKit,
    Edit,
    Plus,
    Check,
    Back
  },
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
      }
    }
  },
  async created () {
    const id = this.residentId || this.$route.params.id
    await this.loadResident(id)
  },
  methods: {
    async loadResident (id) {
      try {
        // 获取居民历史记录，从中获取当前居民信息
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
        const id = this.residentId || this.$route.params.id
        const res = await residentAPI.updateResident(id, this.form)
        this.$message.success('已提交变更，等待管理员审批')
        this.$router.push({ name: 'ResidentDetail', params: { id } })
      } catch (e) {
        this.$message.error('保存失败')
      }
    },
    goBack () {
      const id = this.residentId || this.$route.params.id
      this.$router.push({ name: 'ResidentDetail', params: { id } })
    }
  }
}
</script>

<style scoped>
.form-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  width: 100%;
  padding: var(--spacing-lg);
  background: var(--color-bg-page);
  overflow-y: auto;
}

/* 页面顶部 */
.form-header {
  margin-bottom: var(--spacing-lg);
  background: var(--color-bg-card);
  padding: var(--spacing-xl);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-base);
  flex-shrink: 0;
}

.page-title {
  margin: 0 0 var(--spacing-xs) 0;
  color: var(--color-text-primary);
  font-size: var(--font-size-xxl);
  font-weight: var(--font-weight-semibold);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.page-title-icon {
  font-size: 28px;
  color: var(--color-primary);
}

.page-description {
  margin: 0;
  color: var(--color-text-secondary);
  font-size: var(--font-size-base);
}

/* 表单卡片 */
.form-card {
  max-width: 900px;
  margin: 0 auto;
  border-radius: var(--radius-md);
  overflow: hidden;
  box-shadow: var(--shadow-base);
  flex: 1;
  overflow-y: auto;
  transition: all var(--transition-base);
}

.form-card:hover {
  box-shadow: var(--shadow-md);
}

:deep(.form-card .el-card__body) {
  padding: var(--spacing-xl);
}

.resident-form {
  width: 100%;
}

/* 表单分区 */
.form-section {
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-lg);
  border-bottom: 1px solid var(--color-border-lighter);
}

.form-section:last-child {
  border-bottom: none;
  margin-bottom: var(--spacing-lg);
}

.section-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-base);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.section-icon {
  font-size: 20px;
  color: var(--color-primary);
}

/* 表单项 */
:deep(.resident-form .el-form-item) {
  margin-bottom: var(--spacing-base);
}

:deep(.resident-form .el-form-item__label) {
  color: var(--color-text-regular);
  font-weight: var(--font-weight-medium);
  font-size: var(--font-size-base);
}

:deep(.resident-form .el-input__wrapper) {
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  transition: all var(--transition-base);
}

:deep(.resident-form .el-input__wrapper:hover) {
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

:deep(.resident-form .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(90, 123, 161, 0.1);
}

:deep(.resident-form .el-input__inner) {
  font-size: var(--font-size-base);
}

:deep(.resident-form .el-textarea__inner) {
  font-size: var(--font-size-base);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto,
    'Helvetica Neue', Arial, sans-serif;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  transition: all var(--transition-base);
}

:deep(.resident-form .el-textarea__inner:hover) {
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

:deep(.resident-form .el-textarea__inner:focus) {
  box-shadow: 0 0 0 2px rgba(90, 123, 161, 0.1);
}

/* 按钮区域 */
.form-actions {
  margin-top: var(--spacing-xl);
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--color-border-lighter);
  display: flex;
  gap: var(--spacing-base);
  justify-content: center;
}

:deep(.form-actions .el-button) {
  min-width: 140px;
  font-weight: var(--font-weight-medium);
  border-radius: var(--radius-sm);
  transition: all var(--transition-base);
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

:deep(.form-actions .el-button--primary) {
  background-color: var(--color-primary);
  border-color: var(--color-primary);
  box-shadow: 0 2px 6px rgba(90, 123, 161, 0.3);
}

:deep(.form-actions .el-button--primary:hover) {
  background-color: var(--color-primary-dark);
  border-color: var(--color-primary-dark);
  box-shadow: 0 4px 12px rgba(90, 123, 161, 0.4);
  transform: translateY(-1px);
}

:deep(.form-actions .el-button:not(.el-button--primary)) {
  color: var(--color-text-regular);
  border-color: var(--color-border-base);
}

:deep(.form-actions .el-button:not(.el-button--primary):hover) {
  color: var(--color-primary);
  border-color: var(--color-primary);
  background-color: var(--color-bg-hover);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .form-page {
    padding: var(--spacing-base);
  }

  .form-header {
    padding: var(--spacing-base);
    margin-bottom: var(--spacing-base);
  }

  .page-title {
    font-size: var(--font-size-xl);
  }

  :deep(.form-card .el-card__body) {
    padding: var(--spacing-base);
  }

  .form-actions {
    flex-direction: column;
  }

  :deep(.form-actions .el-button) {
    min-width: auto;
    width: 100%;
  }

  :deep(.resident-form .el-col) {
    margin-bottom: var(--spacing-base);
  }
}
</style>
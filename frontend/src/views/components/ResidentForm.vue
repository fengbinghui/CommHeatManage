<template>
  <div class="resident-form">
    <el-form :model="form" label-width="120px">
      <el-form-item label="姓名">
        <el-input v-model="form.name" placeholder="请输入姓名"></el-input>
      </el-form-item>
      <el-form-item label="身份证号">
        <el-input v-model="form.idCard" placeholder="请输入身份证号"></el-input>
      </el-form-item>
      <el-form-item label="性别">
        <el-select v-model="form.gender" placeholder="请选择性别">
          <el-option label="男" value="M"></el-option>
          <el-option label="女" value="F"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="年龄">
        <el-input v-model.number="form.age" type="number" placeholder="请输入年龄"></el-input>
      </el-form-item>
      <el-form-item label="电话">
        <el-input v-model="form.phone" placeholder="请输入电话"></el-input>
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="form.address" placeholder="请输入地址"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="save">保存</el-button>
        <el-button @click="$emit('close')">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import { residentAPI } from '@/services/api'

export default {
  name: 'ResidentForm',
  props: {
    resident: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      form: {
        id: null,
        name: '',
        idCard: '',
        gender: '',
        age: '',
        phone: '',
        address: ''
      }
    }
  },
  created() {
    if (this.resident && this.resident.id) {
      this.form = { ...this.resident }
    }
  },
  methods: {
    async save() {
      try {
        if (this.form.id) {
          await residentAPI.updateResident(this.form.id, this.form)
          this.$message.success('居民信息更新成功')
        } else {
          await residentAPI.addResident(this.form)
          this.$message.success('居民信息添加成功')
        }
        this.$emit('save')
      } catch (e) {
        this.$message.error('保存失败')
      }
    }
  }
}
</script>

<style scoped>
.resident-form {
  padding: 20px 0;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}
</style>

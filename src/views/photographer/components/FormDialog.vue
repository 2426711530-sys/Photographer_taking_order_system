<template>
  <el-dialog :title="formTitle" v-model="visible">
    <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="formData.name" placeholder="请输入摄影师姓名" />
      </el-form-item>
      
      <el-form-item label="联系电话" prop="phone">
        <el-input v-model="formData.phone" placeholder="请输入联系电话" />
      </el-form-item>

      <el-form-item label="认证状态" prop="certificationStatus">
        <el-select v-model="formData.certificationStatus" placeholder="请选择">
          <el-option label="未认证" :value="0" />
          <el-option label="已认证" :value="1" />
        </el-select>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="submitForm">确认</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from 'vue'

const emit = defineEmits(['submit'])
const formRef = ref(null)
const visible = ref(false)
const formTitle = ref('')

const formData = reactive({
  id: null,
  name: '',
  phone: '',
  certificationStatus: 0
})

const rules = {
  name: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
  phone: [
    { required: true, message: '联系电话不能为空', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

const open = (data) => {
  Object.assign(formData, data || {
    id: null,
    name: '',
    phone: '',
    certificationStatus: 0
  })
  formTitle.value = data?.id ? '编辑摄影师' : '新增摄影师'
  visible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  emit('submit', formData)
  visible.value = false
}

defineExpose({ open })
</script>
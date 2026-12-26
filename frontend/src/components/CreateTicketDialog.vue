<template>
  <el-dialog
    :model-value="visible"
    title="新建工单"
    width="540px"
    destroy-on-close
    @update:model-value="(val) => emit('update:visible', val)"
    @close="resetForm"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="92px"
      status-icon
    >
      <el-form-item label="工单标题" prop="title">
        <el-input
          v-model="form.title"
          placeholder="请输入 2~50 字工单标题，例如：研发部 VPN 无法连接"
          maxlength="50"
          show-word-limit
          clearable
        />
      </el-form-item>

      <el-form-item label="工单分类" prop="category">
        <el-select
          v-model="form.category"
          placeholder="请选择或输入分类"
          filterable
          allow-create
          default-first-option
          style="width: 100%"
        >
          <el-option
            v-for="item in CATEGORY_OPTIONS"
            :key="item"
            :label="item"
            :value="item"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="创建人 ID" prop="creatorId">
        <el-input-number
          v-model="form.creatorId"
          :min="1"
          :step="1"
          controls-position="right"
          style="width: 180px"
        />
        <div class="form-hint">
          需为 MySQL <code>users</code> 表中已存在的用户 ID（例如 1、2），否则列表的
          <code>INNER JOIN users</code> 将过滤掉该工单。
        </div>
      </el-form-item>

      <el-form-item label="故障内容" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="4"
          placeholder="请详细描述故障现象、发生时间、影响范围等..."
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        提交工单
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createTicket } from '../api/ticket'
import { CATEGORY_OPTIONS } from '../constants/ticket'

defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:visible', 'created'])

const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  title: '',
  category: '设备故障',
  creatorId: 1,
  content: ''
})

const rules = {
  title: [
    { required: true, message: '工单标题不能为空', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度需在 2~50 字之间', trigger: 'blur' }
  ],
  category: [{ required: true, message: '请选择或输入工单分类', trigger: 'change' }],
  creatorId: [
    { required: true, message: '创建人 ID 不能为空', trigger: 'change' },
    {
      type: 'number',
      min: 1,
      message: '创建人 ID 必须大于 0',
      trigger: 'change'
    }
  ],
  content: [{ required: true, message: '故障内容不能为空', trigger: 'blur' }]
}

function resetForm() {
  form.title = ''
  form.category = '设备故障'
  form.creatorId = 1
  form.content = ''
  formRef.value?.clearValidate()
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const created = await createTicket({
      title: form.title.trim(),
      category: form.category.trim(),
      creatorId: form.creatorId,
      content: form.content.trim()
    })
    ElMessage.success(`工单创建成功：${created?.ticketNum || ''}`)
    emit('update:visible', false)
    emit('created', created)
  } finally {
    submitting.value = false
  }
}
</script>

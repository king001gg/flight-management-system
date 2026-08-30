<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '修改航班' : '添加航班'"
    width="560px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="110px"
      label-position="right"
    >
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="航班编号" prop="flightNumber">
            <el-input v-model="form.flightNumber" placeholder="例: CA1234" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="起飞时间" prop="departureTime">
            <el-input v-model="form.departureTime" placeholder="例: 2026-08-06 08:30" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="飞行时长(分)" prop="duration">
            <el-input-number
              v-model="form.duration"
              :min="1"
              :max="1440"
              placeholder="例: 150"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="飞机型号" prop="aircraftModel">
            <el-input v-model="form.aircraftModel" placeholder="例: 波音737-800" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="出发城市" prop="departureCity">
            <el-input v-model="form.departureCity" placeholder="例: 北京" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="到达城市" prop="arrivalCity">
            <el-input v-model="form.arrivalCity" placeholder="例: 上海" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="票价(元)" prop="price">
            <el-input-number
              v-model="form.price"
              :min="0.01"
              :precision="2"
              placeholder="例: 1280.00"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="准点率(%)" prop="punctualityRate">
            <el-input-number
              v-model="form.punctualityRate"
              :min="0"
              :max="100"
              :precision="1"
              placeholder="例: 95.5"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="航空公司" prop="airline">
        <el-input v-model="form.airline" placeholder="例: 中国国际航空" />
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleConfirm" :loading="submitting">
          {{ isEdit ? '保存修改' : '确认添加' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  flight: {
    type: Object,
    default: null
  },
  isEdit: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'confirm'])

const visible = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  flightNumber: '',
  departureTime: '',
  duration: null,
  departureCity: '',
  arrivalCity: '',
  aircraftModel: '',
  price: null,
  punctualityRate: null,
  airline: ''
})

const rules = {
  flightNumber:     [{ required: true, message: '请输入航班编号', trigger: 'blur' }],
  departureTime:    [{ required: true, message: '请输入起飞时间', trigger: 'blur' }],
  duration:         [{ required: true, message: '请输入飞行时长', trigger: 'blur' }],
  departureCity:    [{ required: true, message: '请输入出发城市', trigger: 'blur' }],
  arrivalCity:      [{ required: true, message: '请输入到达城市', trigger: 'blur' }],
  aircraftModel:    [{ required: true, message: '请输入飞机型号', trigger: 'blur' }],
  price:            [{ required: true, message: '请输入票价', trigger: 'blur' }],
  punctualityRate:  [{ required: true, message: '请输入准点率', trigger: 'blur' }],
  airline:          [{ required: true, message: '请输入航空公司', trigger: 'blur' }]
}

// 监听 modelValue 控制弹窗显隐
watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val && props.flight) {
    Object.assign(form, {
      flightNumber: props.flight.flightNumber || '',
      departureTime: props.flight.departureTime || '',
      duration: props.flight.duration,
      departureCity: props.flight.departureCity || '',
      arrivalCity: props.flight.arrivalCity || '',
      aircraftModel: props.flight.aircraftModel || '',
      price: props.flight.price,
      punctualityRate: props.flight.punctualityRate,
      airline: props.flight.airline || ''
    })
  } else if (val && !props.flight) {
    // 新增模式，清空表单
    Object.keys(form).forEach(k => form[k] = k === 'duration' || k === 'price' || k === 'punctualityRate' ? null : '')
    formRef.value?.resetFields()
  }
})

watch(visible, (val) => {
  if (!val) emit('update:modelValue', false)
})

function handleClose() {
  visible.value = false
}

async function handleConfirm() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
    submitting.value = true
    emit('confirm', { ...form })
  } catch {
    // 验证失败，不做任何操作
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>

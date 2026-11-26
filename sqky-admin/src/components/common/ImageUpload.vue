<script setup>
import { computed, ref, watch } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { uploadFileApi } from '@/api/modules/file'
import { showError, showSuccess } from '@/utils/modal'

const props = defineProps({
  modelValue: { type: String, default: '' },
  /** 多图时逗号分隔 */
  multiple: { type: Boolean, default: false },
  limit: { type: Number, default: 1 },
  tip: { type: String, default: '支持 jpg/png，单张不超过 5MB' },
})

const emit = defineEmits(['update:modelValue'])

const uploading = ref(false)

const fileList = computed(() => {
  const urls = String(props.modelValue || '')
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
  return urls.map((url, index) => ({ name: `image-${index}`, url }))
})

function emitUrls(urls) {
  emit('update:modelValue', urls.filter(Boolean).join(','))
}

async function handleUpload(options) {
  uploading.value = true
  try {
    const res = await uploadFileApi(options.file)
    const url = res?.path || res?.relativePath || ''
    if (!url) {
      showError('上传失败：未返回文件地址')
      options.onError?.(new Error('empty path'))
      return
    }
    if (props.multiple) {
      const current = String(props.modelValue || '')
        .split(',')
        .map((item) => item.trim())
        .filter(Boolean)
      current.push(url)
      emitUrls(current)
    } else {
      emit('update:modelValue', url)
    }
    showSuccess('上传成功')
    options.onSuccess?.(res)
  } catch (error) {
    showError(error?.msg || error?.message || '上传失败')
    options.onError?.(error)
  } finally {
    uploading.value = false
  }
}

function handleRemove(file) {
  if (props.multiple) {
    const urls = fileList.value
      .map((item) => item.url)
      .filter((url) => url !== file.url)
    emitUrls(urls)
  } else {
    emit('update:modelValue', '')
  }
}

function beforeUpload(file) {
  const isImage = /^image\//.test(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    showError('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    showError('图片大小不能超过 5MB')
    return false
  }
  return true
}

watch(
  () => props.modelValue,
  () => {},
  { immediate: true },
)
</script>

<template>
  <el-upload
    list-type="picture-card"
    :file-list="fileList"
    :limit="limit"
    :multiple="multiple"
    :http-request="handleUpload"
    :before-upload="beforeUpload"
    :disabled="uploading"
    :on-remove="handleRemove"
  >
    <el-icon><Plus /></el-icon>
    <template #tip>
      <div class="upload-tip">{{ tip }}</div>
    </template>
  </el-upload>
</template>

<style scoped>
.upload-tip {
  color: var(--el-text-color-secondary);
  font-size: 12px;
  line-height: 1.4;
}
</style>

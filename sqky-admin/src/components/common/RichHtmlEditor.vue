<script setup>
import { ref, watch } from 'vue'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'

const props = defineProps({
  modelValue: { type: String, default: '' },
  placeholder: { type: String, default: '请输入正文，可直接排版，无需手写 HTML' },
  minHeight: { type: Number, default: 220 },
})

const emit = defineEmits(['update:modelValue'])

const content = ref(props.modelValue || '')
const toolbar = [
  [{ header: [1, 2, 3, false] }],
  ['bold', 'italic', 'underline'],
  [{ list: 'ordered' }, { list: 'bullet' }],
  [{ align: [] }],
  ['link'],
  ['clean'],
]

watch(
  () => props.modelValue,
  (val) => {
    const next = val || ''
    if (next !== content.value) content.value = next
  },
)

function onUpdate(html) {
  const next = html == null ? '' : String(html)
  content.value = next
  emit('update:modelValue', next)
}
</script>

<template>
  <div class="rich-html-editor" :style="{ '--editor-min-height': `${minHeight}px` }">
    <QuillEditor
      theme="snow"
      content-type="html"
      :content="content"
      :placeholder="placeholder"
      :toolbar="toolbar"
      @update:content="onUpdate"
    />
  </div>
</template>

<style scoped>
.rich-html-editor {
  width: 100%;
  border: 1px solid var(--el-border-color);
  border-radius: 6px;
  overflow: hidden;
  background: #fff;
}

.rich-html-editor :deep(.ql-toolbar.ql-snow) {
  border: none;
  border-bottom: 1px solid var(--el-border-color);
  background: #fafafa;
}

.rich-html-editor :deep(.ql-container.ql-snow) {
  border: none;
  font-size: 14px;
}

.rich-html-editor :deep(.ql-editor) {
  min-height: var(--editor-min-height);
  line-height: 1.7;
}

.rich-html-editor :deep(.ql-editor.ql-blank::before) {
  font-style: normal;
  color: var(--el-text-color-placeholder);
}
</style>

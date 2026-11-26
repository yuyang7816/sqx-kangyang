<script setup>
import { ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableImage from '@/components/common/TableImage.vue'
import { useCrudPage } from '@/composables/useCrudPage'
import { enumLabel } from '@/constants/labels'
import { validateForm } from '@/utils/form'

const props = defineProps({
  title: { type: String, required: true },
  api: { type: Object, required: true },
  columns: { type: Array, required: true },
  idKey: { type: String, default: 'id' },
  createDefaults: { type: Object, default: () => ({}) },
  defaultQuery: { type: Object, default: () => ({}) },
  showCreate: { type: Boolean, default: true },
  /** 含富文本等较长表单时可加宽弹窗 */
  dialogWidth: { type: String, default: '620px' },
})

const formRef = ref()
const {
  loading,
  dialogVisible,
  dialogLoading,
  tableData,
  total,
  pageNum,
  pageSize,
  editingId,
  form,
  loadData,
  openCreate,
  openEdit,
  submitForm,
  removeRow,
} = useCrudPage(props.api, { idKey: props.idKey, defaultQuery: props.defaultQuery })

function handleCreate() {
  openCreate({ ...props.createDefaults })
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  await submitForm()
}

function columnBind(column = {}) {
  const { type, imageSize, round, options, formatter, ...rest } = column
  return rest
}

function formatCell(column, row) {
  const value = row?.[column.prop]
  if (typeof column.formatter === 'function') {
    return column.formatter(value, row)
  }
  if (column.type === 'enum' || column.options) {
    return enumLabel(column.options, value)
  }
  return value ?? '-'
}

defineExpose({ loadData })
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>{{ title }}</strong>
        <el-button v-if="showCreate" type="primary" @click="handleCreate">新增</el-button>
      </div>
    </template>
    <slot name="toolbar" :load-data="loadData" />
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column
        v-for="column in columns"
        :key="column.prop || column.label"
        v-bind="columnBind(column)"
      >
        <template v-if="column.type === 'image'" #default="{ row }">
          <TableImage
            :src="row[column.prop]"
            :size="column.imageSize || 40"
            :round="Boolean(column.round)"
          />
        </template>
        <template v-else-if="column.type === 'enum' || column.options || column.formatter" #default="{ row }">
          {{ formatCell(column, row) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="150" fixed="right">
        <template #default="{ row }">
          <el-space>
            <slot name="actions" :row="row" :open-edit="() => openEdit(row)" :remove-row="() => removeRow(row)" />
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="removeRow(row)">删除</el-button>
          </el-space>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />
    <AppDialog
      v-model="dialogVisible"
      :title="editingId ? `编辑${title}` : `新增${title}`"
      :width="dialogWidth"
      :loading="dialogLoading"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" label-width="110px">
        <slot name="form" :form="form" :editing-id="editingId" />
      </el-form>
    </AppDialog>
  </el-card>
</template>

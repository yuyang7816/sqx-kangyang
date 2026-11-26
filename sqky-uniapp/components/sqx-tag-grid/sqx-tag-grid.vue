<template>
  <view class="sqx-tag-grid">
    <view
      v-for="item in tags"
      :key="itemKey(item)"
      class="sqx-tag-grid__chip"
      :class="{ 'sqx-tag-grid__chip--active': isSelected(item) }"
      @click="onTap(item)"
    >
      <text>{{ itemLabel(item) }}</text>
    </view>
  </view>
</template>

<script setup>
const props = defineProps({
  /** [{ id, name }] 或 string[] */
  tags: { type: Array, default: () => [] },
  /** 已选 id/name 列表；不传则为单选模式 */
  selected: { type: Array, default: null },
  /** 多选模式 */
  multiple: { type: Boolean, default: false },
  /** 字段名：对象项的展示字段 */
  labelKey: { type: String, default: 'name' },
  valueKey: { type: String, default: 'id' },
})

const emit = defineEmits(['select', 'toggle'])

const itemKey = (item) => (typeof item === 'object' ? item[props.valueKey] ?? item[props.labelKey] : item)
const itemLabel = (item) => (typeof item === 'object' ? item[props.labelKey] : item)
const itemValue = (item) => itemKey(item)

const isSelected = (item) => {
  const val = itemValue(item)
  if (props.selected) return props.selected.includes(val)
  return false
}

const onTap = (item) => {
  const val = itemValue(item)
  const label = itemLabel(item)
  if (props.multiple) {
    emit('toggle', { value: val, label, item })
  } else {
    emit('select', { value: val, label, item })
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-tag-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.sqx-tag-grid__chip {
  padding: 12rpx 28rpx;
  border-radius: $sqx-radius-pill;
  background: $sqx-brand-light;
  color: $sqx-brand;
  font-size: 26rpx;

  &--active {
    background: $sqx-brand;
    color: #fff;
  }

  &:active {
    opacity: 0.85;
  }
}
</style>

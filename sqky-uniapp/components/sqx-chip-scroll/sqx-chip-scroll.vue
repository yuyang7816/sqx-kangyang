<template>
  <scroll-view scroll-x class="sqx-chip-scroll" :show-scrollbar="false">
    <view class="sqx-chip-scroll__list">
      <view
        v-for="(item, idx) in items"
        :key="itemKey(item, idx)"
        class="sqx-chip-scroll__chip"
        :class="{ 'sqx-chip-scroll__chip--active': isActive(item, idx) }"
        @click="onSelect(item, idx)"
      >
        <text>{{ itemLabel(item) }}</text>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
const props = defineProps({
  items: { type: Array, default: () => [] },
  activeIndex: { type: Number, default: 0 },
  /** 对象项时用于匹配 active 的字段值 */
  activeKey: { type: [String, Number], default: '' },
  labelKey: { type: String, default: 'name' },
  valueKey: { type: String, default: 'id' },
})

const emit = defineEmits(['change'])

const itemKey = (item, idx) => (typeof item === 'object' ? item[props.valueKey] ?? idx : item)
const itemLabel = (item) => (typeof item === 'object' ? item[props.labelKey] : item)
const itemValue = (item) => (typeof item === 'object' ? item[props.valueKey] : item)

const isActive = (item, idx) => {
  if (props.activeKey !== '' && props.activeKey != null) {
    return itemValue(item) === props.activeKey
  }
  return idx === props.activeIndex
}

const onSelect = (item, idx) => {
  emit('change', {
    index: idx,
    value: itemValue(item),
    label: itemLabel(item),
    item,
  })
}
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.sqx-chip-scroll {
  white-space: nowrap;
  width: 100%;
}

.sqx-chip-scroll__list {
  display: inline-flex;
  gap: 16rpx;
  padding: 0 $sqx-gap-page;
}

.sqx-chip-scroll__chip {
  display: inline-flex;
  padding: 12rpx 28rpx;
  border-radius: $sqx-radius-pill;
  background: $sqx-bg-page;
  color: $sqx-text-body;
  font-size: 26rpx;

  &--active {
    background: $sqx-brand-light;
    color: $sqx-brand;
    font-weight: bold;
  }
}
</style>

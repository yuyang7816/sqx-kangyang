<template>
  <view class="page-container chat-page">
  <sqx-nav-bar title="AI健康助手" />

    <!-- block: messages · chat-bubbles -->
    <scroll-view
      scroll-y
      class="block-messages chat-scroll"
      :scroll-into-view="scrollInto"
      scroll-with-animation
    >
      <view
        v-for="msg in messages"
        :key="msg.id"
        :id="'msg-' + msg.id"
        :class="['msg-row', msg.role]"
      >
        <view v-if="msg.role === 'ai'" class="avatar avatar--ai">
          <u-icon name="server-fill" color="#fff" size="36" />
        </view>
        <view class="bubble">{{ msg.content }}</view>
        <view v-if="msg.role === 'user'" class="avatar avatar--user">
          <text class="avatar-text">我</text>
        </view>
      </view>

      <view v-if="thinking" class="msg-row ai">
        <view class="avatar avatar--ai">
          <u-icon name="server-fill" color="#fff" size="36" />
        </view>
        <view class="bubble bubble--typing">
          <u-loading-icon size="24" color="var(--sqx-text-secondary)" />
          <text class="typing-text">正在思考...</text>
        </view>
      </view>

      <view class="scroll-bottom-spacer" />
    </scroll-view>

    <!-- block: quick-tags + input-bar · bottom-dock -->
    <view class="bottom-dock">
      <view v-if="symptomTags.length" class="block-quick-tags">
        <sqx-chip-scroll
          :items="symptomTags"
          label-key="name"
          value-key="id"
          @change="onTagSelect"
        />
      </view>

      <view class="block-input-bar input-bar">
        <input
          v-model="inputText"
          class="chat-input"
          placeholder="描述您的症状..."
          placeholder-class="chat-input__placeholder"
          confirm-type="send"
          :disabled="sending"
          @confirm="sendMessage"
        />
        <view
          :class="['send-btn', (!inputText.trim() || sending) && 'send-btn--disabled']"
          @click="sendMessage"
        >
          发送
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { apiSymptomTags, apiConsultationChat, apiConsultationAiBootstrap } from '@/api/index.js'
import { checkLogin } from '@/utils/index.js'
import { showApiError } from '@/common/mock.js'
import SqxChipScroll from '@/components/sqx-chip-scroll/sqx-chip-scroll.vue'

const DEFAULT_GREETING = '您好，我是AI健康助手。请描述您的症状，我会为您提供初步健康建议。'

const messages = ref([
  {
    id: 1,
    role: 'ai',
    content: DEFAULT_GREETING,
  },
])
const symptomTags = ref([])
const inputText = ref('')
const sending = ref(false)
const thinking = ref(false)
const scrollInto = ref('')
let msgId = 2
let greetingText = DEFAULT_GREETING

const scrollBottom = () => {
  nextTick(() => {
    scrollInto.value = 'msg-' + (msgId - 1)
  })
}

const consultId = ref(null)

const isGreetingMessage = (content) => {
  const text = String(content || '')
  return text === greetingText || text.includes('我是AI健康助手')
}

const sendMessage = async () => {
  const text = inputText.value.trim()
  if (!text || sending.value) return
  if (!checkLogin()) return

  messages.value.push({ id: msgId++, role: 'user', content: text })
  inputText.value = ''
  scrollBottom()

  sending.value = true
  thinking.value = true
  try {
    const res = await apiConsultationChat({
      message: text,
      consultId: consultId.value || undefined,
      history: messages.value
        .slice(0, -1)
        .filter((m) => !(m.role === 'ai' && isGreetingMessage(m.content)))
        .slice(-4)
        .map((m) => ({ role: m.role, content: m.content })),
    })
    if (res.code === 0 && res.data?.reply) {
      messages.value.push({ id: msgId++, role: 'ai', content: res.data.reply })
      if (res.data.consultId) {
        consultId.value = res.data.consultId
      }
    } else {
      showApiError(res.msg || 'AI 回复失败')
    }
  } catch (e) {
    showApiError('AI 对话请求失败')
  } finally {
    thinking.value = false
    sending.value = false
    scrollBottom()
  }
}

const quickSend = (name) => {
  inputText.value = name
  sendMessage()
}

const onTagSelect = ({ label }) => {
  quickSend(label)
}

onMounted(async () => {
  if (!checkLogin()) return
  try {
    const boot = await apiConsultationAiBootstrap()
    if (boot.code === 0 && boot.data?.greeting) {
      greetingText = String(boot.data.greeting).trim() || DEFAULT_GREETING
      if (messages.value[0]?.role === 'ai') {
        messages.value[0].content = greetingText
      }
    }
  } catch (e) {
    // 问候语失败时沿用默认文案
  }
  try {
    const res = await apiSymptomTags()
    if (res.code === 0) symptomTags.value = res.data || []
  } catch (e) {
    /* 标签加载失败不阻断对话 */
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container.chat-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: $sqx-bg-page;
  box-sizing: border-box;
}

/* block: messages */
.block-messages.chat-scroll {
  flex: 1;
  height: 0;
  min-height: 0;
  box-sizing: border-box;
  padding: $sqx-gap-page;
}

.scroll-bottom-spacer {
  height: $sqx-gap-section;
}

.msg-row {
  display: flex;
  align-items: flex-start;
  gap: $sqx-gap-section;
  margin-bottom: $sqx-gap-page;

  &:last-child {
    margin-bottom: 0;
  }
}

.msg-row.user {
  flex-direction: row-reverse;
}

.avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  &--ai {
    background: $sqx-brand;
    box-shadow: 0 4rpx 12rpx rgba(29, 185, 84, 0.22);
  }

  &--user {
    background: $sqx-blue;
    box-shadow: 0 4rpx 12rpx rgba(41, 121, 255, 0.18);
  }
}

.avatar-text {
  font-size: 26rpx;
  font-weight: bold;
  color: #fff;
}

.bubble {
  max-width: calc(100% - 80rpx);
  padding: 20rpx 24rpx;
  border-radius: $sqx-radius-lg;
  font-size: 28rpx;
  line-height: 1.65;
  color: $sqx-text-body;
  background: $sqx-bg-card;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.msg-row.user .bubble {
  background: $sqx-brand;
  color: #fff;
  box-shadow: 0 2rpx 12rpx rgba(29, 185, 84, 0.28);
}

.bubble--typing {
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: $sqx-bg-page;
  box-shadow: none;
  color: $sqx-text-secondary;
}

.typing-text {
  font-size: 28rpx;
  color: $sqx-text-secondary;
}

/* bottom-dock · 对齐 consultation/index footer-bar + neighbor/chat input-bar */
.bottom-dock {
  flex-shrink: 0;
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  box-shadow: $sqx-shadow-footer;
}

/* block: quick-tags · 对齐 consultation/index symptom-chip */
.block-quick-tags {
  padding: 16rpx 0 8rpx;

  :deep(.sqx-chip-scroll__chip) {
    background: $sqx-brand-light;
    color: $sqx-brand;
    font-size: 26rpx;
    border: 1rpx solid rgba(29, 185, 84, 0.3);
    transition: background 0.2s, color 0.2s;

    &:active {
      background: $sqx-brand;
      color: #fff;
      border-color: $sqx-brand;
    }
  }
}

/* block: input-bar */
.block-input-bar.input-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 32rpx calc(16rpx + constant(safe-area-inset-bottom));
  padding: 16rpx 32rpx calc(16rpx + env(safe-area-inset-bottom));
}

.chat-input {
  flex: 1;
  min-width: 0;
  height: 72rpx;
  background: $sqx-bg-page;
  border-radius: 36rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: $sqx-text-body;
  box-sizing: border-box;
}

.chat-input__placeholder {
  color: $sqx-text-placeholder;
  font-size: 28rpx;
}

.send-btn {
  min-width: 112rpx;
  min-height: 72rpx;
  padding: 0 28rpx;
  background: $sqx-brand;
  color: #fff;
  border-radius: 36rpx;
  font-size: 28rpx;
  font-weight: bold;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;

  &--disabled {
    opacity: 0.6;
  }
}
</style>

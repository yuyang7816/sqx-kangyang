<template>
  <view class="page-container chat-page">
    <sqx-nav-bar :title="navTitle" />

    <scroll-view
      scroll-y
      :class="['block-messages chat-scroll', listReady && 'chat-scroll--ready']"
      :scroll-top="scrollTop"
      :scroll-with-animation="scrollAnimated"
      :enable-flex="true"
    >
      <view class="chat-list-inner">
        <sqx-empty
          v-if="!loading && !messages.length"
          icon="chat"
          :use-uicon="true"
          :icon-size="80"
          text="暂无消息，发送第一条吧"
          compact
        />

        <view
          v-for="msg in displayMessages"
          :key="msg.id"
          :id="'msg-' + msg.id"
          :class="['msg-row', msg.isMine ? 'mine' : 'other']"
        >
          <view v-if="!msg.isMine" class="avatar avatar--other">
            <image
              class="avatar-img"
              :src="msg.senderAvatar || defaultAvatar"
              mode="aspectFill"
            />
          </view>
          <view class="bubble-wrap">
            <!-- 文本 -->
            <view v-if="msg.messageType === 1" class="bubble">{{ msg.content }}</view>
            <!-- 图片 -->
            <view
              v-else-if="msg.messageType === 2"
              class="bubble bubble--media"
              @click="previewImages(msg.mediaUrl)"
            >
              <image
                class="bubble-image"
                :src="msg.mediaUrl"
                mode="widthFix"
                @load="onMediaLayout"
              />
            </view>
            <!-- 语音 -->
            <view
              v-else-if="msg.messageType === 3"
              :class="['bubble', 'bubble--voice', playingId === msg.id && 'bubble--voice-playing']"
              @click="playVoice(msg)"
            >
              <u-icon
                :name="playingId === msg.id ? 'pause-circle-fill' : 'play-circle-fill'"
                :color="msg.isMine ? '#fff' : 'var(--sqx-brand)'"
                size="36"
              />
              <view class="voice-wave">
                <view class="voice-bar" />
                <view class="voice-bar" />
                <view class="voice-bar" />
              </view>
              <text class="voice-duration">{{ formatDuration(msg.duration) }}</text>
            </view>
            <!-- 视频 -->
            <view v-else-if="msg.messageType === 4" class="bubble bubble--media bubble--video">
              <video
                class="bubble-video"
                :src="msg.mediaUrl"
                :poster="msg.poster"
                controls
                object-fit="contain"
                :show-center-play-btn="true"
                @loadedmetadata="onMediaLayout"
              />
            </view>
            <view v-else class="bubble">{{ msg.content }}</view>
            <text v-if="msg.showTime" class="time">{{ msg.time }}</text>
          </view>
          <view v-if="msg.isMine" class="avatar avatar--mine">
            <image
              class="avatar-img"
              :src="msg.senderAvatar || defaultAvatar"
              mode="aspectFill"
            />
          </view>
        </view>
      </view>
    </scroll-view>

    <view class="bottom-dock">
      <view v-if="!canCommunicate" class="closed-banner">
        {{ communicateTip || '沟通已结束，无法继续发送消息' }}
      </view>
      <view v-else class="block-input-bar input-bar">
        <view class="tool-btn" @click="toggleVoiceMode">
          <u-icon :name="voiceMode ? 'edit-pen' : 'mic'" color="#666" size="40" />
        </view>

        <view v-if="voiceMode" class="voice-hold-wrap">
          <view
            :class="['voice-hold', recording && 'voice-hold--active']"
            @touchstart.prevent="onRecordStart"
            @touchend.prevent="onRecordEnd"
            @touchcancel.prevent="onRecordCancel"
            @mousedown.prevent="onRecordStart"
            @mouseup.prevent="onRecordEnd"
            @mouseleave="onRecordCancel"
          >
            {{ recording ? '松开 发送' : '按住 说话' }}
          </view>
        </view>
        <template v-else>
          <view v-if="draftMedia" class="draft-inline">
            <image
              v-if="draftMedia.fileType === 'image'"
              class="draft-inline__img"
              :src="draftMedia.path"
              mode="aspectFill"
              @click="previewImages(draftMedia.path)"
            />
            <view v-else class="draft-inline__video">
              <image
                v-if="draftMedia.thumb"
                class="draft-inline__img"
                :src="draftMedia.thumb"
                mode="aspectFill"
              />
              <view v-else class="draft-inline__video-fallback" />
              <view class="draft-inline__play">
                <u-icon name="play-circle-fill" color="#fff" size="28" />
              </view>
            </view>
            <view class="draft-inline__close" @click.stop="clearDraftMedia">
              <u-icon name="close" color="#fff" size="18" />
            </view>
          </view>
          <input
            v-model="inputText"
            class="chat-input"
            placeholder="输入消息..."
            placeholder-class="chat-input__placeholder"
            confirm-type="send"
            :disabled="sending"
            @confirm="sendComposer"
          />
        </template>

        <view v-if="!voiceMode" class="tool-btn" @click="pickAlbum">
          <u-icon name="photo" color="#666" size="40" />
        </view>

        <view
          v-if="!voiceMode"
          :class="['send-btn', (!canSend || sending) && 'send-btn--disabled']"
          @click="sendComposer"
        >
          发送
        </view>
      </view>
      <view v-if="canCommunicate && recording" class="record-tip">正在录音...</view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, nextTick, onUnmounted } from 'vue'
import { onLoad, onShow, onHide } from '@dcloudio/uni-app'
import { apiConsultChatList, apiConsultChatRead, apiConsultChatSend } from '@/api/index.js'
import {
  checkLogin,
  showToast,
  chooseFromAlbum,
  uploadFileToServer,
  previewImages,
} from '@/utils/index.js'
import { subscribeConsultChat } from '@/utils/consultChatSocket.js'
import { withChatTimeVisibility } from '@/utils/communityLife.js'
import { useDefaultAvatar } from '@/composables/useDefaultAvatar.js'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const MSG_TEXT = 1
const MSG_IMAGE = 2
const MSG_VOICE = 3
const MSG_VIDEO = 4
const MIN_VOICE_MS = 800
const MAX_VOICE_MS = 60000
const MAX_VIDEO_SEC = 60

const defaultAvatar = useDefaultAvatar()
const consultId = ref(null)
const peerName = ref('')
const messages = ref([])
const displayMessages = computed(() => withChatTimeVisibility(messages.value))
const inputText = ref('')
const sending = ref(false)
const loading = ref(false)
const scrollTop = ref(0)
const scrollAnimated = ref(false)
const listReady = ref(false)
const initialLoaded = ref(false)
const voiceMode = ref(false)
const recording = ref(false)
const playingId = ref('')
const canCommunicate = ref(true)
const communicateTip = ref('')
/** @type {import('vue').Ref<null | { path: string, fileType: 'image'|'video', duration: number, thumb: string }>} */
const draftMedia = ref(null)

const canSend = computed(() => !!(inputText.value.trim() || draftMedia.value))
const navTitle = computed(() => {
  const name = (peerName.value || '').trim()
  return name && name !== '对方' ? name : '医患沟通'
})

let recorder = null
let audioPlayer = null
let recordStartedAt = 0
let recordCancelled = false
/** @type {(() => void) | null} */
let unsubscribeSocket = null
let mediaLayoutTimer = null
let scrollSeq = 0
let skipNextShowRefresh = false

const formatDuration = (sec) => {
  const n = Math.max(1, Math.round(Number(sec) || 1))
  return `${n}″`
}

const parseMediaPayload = (raw) => {
  if (!raw) return { url: '', duration: 1, poster: '' }
  try {
    const obj = typeof raw === 'string' && raw.trim().startsWith('{') ? JSON.parse(raw) : null
    if (obj && (obj.url || obj.path)) {
      return {
        url: obj.url || obj.path,
        duration: Number(obj.duration) || 1,
        poster: obj.poster || obj.thumb || '',
      }
    }
  } catch (e) {}
  return { url: String(raw), duration: 1, poster: '' }
}

const normalizeList = (data) => {
  const list = data?.list || (Array.isArray(data) ? data : [])
  return list.map((m, idx) => {
    const type = Number(m.messageType || MSG_TEXT)
    const raw = m.content || ''
    let content = raw
    let mediaUrl = ''
    let duration = 1
    let poster = ''
    if (type === MSG_IMAGE) {
      mediaUrl = raw
      content = '[图片]'
    } else if (type === MSG_VOICE) {
      const voice = parseMediaPayload(raw)
      mediaUrl = voice.url
      duration = voice.duration
      content = '[语音]'
    } else if (type === MSG_VIDEO) {
      const video = parseMediaPayload(raw)
      mediaUrl = video.url
      duration = video.duration
      poster = video.poster
      content = '[视频]'
    }
    return {
      id: m.chatCode || m.id || String(idx),
      content,
      mediaUrl,
      poster,
      duration,
      messageType: type,
      senderName: m.senderName || '',
      senderAvatar: m.senderAvatar || '',
      isMine: !!(m.isSelf ?? m.isMine),
      time: m.createTime ? String(m.createTime).slice(11, 16) : '',
      createTime: m.createTime || '',
    }
  })
}

const appendIncomingMessage = (payload) => {
  const [normalized] = normalizeList({ list: [payload] })
  if (!normalized) return
  if (messages.value.some((m) => m.id === normalized.id)) return
  messages.value.push(normalized)
  scrollBottom(true)
  apiConsultChatRead(consultId.value).catch(() => {})
}

const bindRealtime = () => {
  if (unsubscribeSocket) return
  unsubscribeSocket = subscribeConsultChat((msg) => {
    if (msg?.biz !== 'consult_chat') return
    if (Number(msg.consultId) !== Number(consultId.value)) return
    appendIncomingMessage(msg.payload)
  })
}

const unbindRealtime = () => {
  if (unsubscribeSocket) {
    unsubscribeSocket()
    unsubscribeSocket = null
  }
}

const scrollBottom = (animated = false) => {
  scrollAnimated.value = !!animated
  // 交替大值，强制滚到内容底部
  scrollSeq += 1
  scrollTop.value = scrollSeq % 2 === 0 ? 999999 : 999998
}

const revealList = () => {
  if (listReady.value) return
  listReady.value = true
}

const settleToBottom = (animated = false) => {
  return new Promise((resolve) => {
    nextTick(() => {
      scrollBottom(animated)
      // 等 scroll-view 吃到 scroll-top 后再露出来，避免“先顶后底”闪一下
      setTimeout(() => {
        revealList()
        resolve()
      }, 32)
    })
  })
}

const onMediaLayout = () => {
  // 首屏未露出前不二次滚动，避免闪动
  if (!listReady.value) return
  if (mediaLayoutTimer) clearTimeout(mediaLayoutTimer)
  mediaLayoutTimer = setTimeout(() => {
    scrollBottom(false)
  }, 50)
}

const loadMessages = async (silent = false) => {
  if (!consultId.value) return
  if (!silent) {
    loading.value = true
    listReady.value = false
  }
  const prevLen = messages.value.length
  const prevLastId = messages.value[prevLen - 1]?.id
  let shouldScroll = !silent
  let scrollWithAnim = false
  try {
    const res = await apiConsultChatList(consultId.value)
    if (res.code === 0) {
      canCommunicate.value = res.data?.canCommunicate !== false
      communicateTip.value = res.data?.communicateTip || ''
      const next = normalizeList(res.data)
      messages.value = next
      const nextLastId = next[next.length - 1]?.id
      if (silent) {
        shouldScroll = next.length !== prevLen || nextLastId !== prevLastId
        scrollWithAnim = shouldScroll
      }
    } else if (!silent) {
      messages.value = []
      showToast(res.msg || '加载消息失败')
    }
  } catch (e) {
    if (!silent) {
      messages.value = []
      showToast('加载消息失败')
    }
  } finally {
    if (!silent) loading.value = false
    if (shouldScroll) {
      if (silent) {
        scrollBottom(scrollWithAnim)
      } else {
        await settleToBottom(false)
      }
    } else if (!silent) {
      revealList()
    }
  }
}

const postMessage = async ({ content, messageType }) => {
  if (!canCommunicate.value) {
    showToast(communicateTip.value || '沟通已结束，无法继续发送消息')
    return false
  }
  if (sending.value) return false
  if (!checkLogin()) return false
  sending.value = true
  try {
    const res = await apiConsultChatSend({
      consultId: consultId.value,
      content,
      messageType,
    })
    if (res.code === 0) {
      await loadMessages(true)
      return true
    }
    showToast(res.msg || '发送失败')
    return false
  } catch (e) {
    showToast('发送失败，请重试')
    return false
  } finally {
    sending.value = false
  }
}

const sendText = async () => {
  const text = inputText.value.trim()
  if (!text) return
  const ok = await postMessage({ content: text, messageType: MSG_TEXT })
  if (ok) inputText.value = ''
}

const clearDraftMedia = () => {
  draftMedia.value = null
}

const pickAlbum = async () => {
  if (!canCommunicate.value) {
    showToast(communicateTip.value || '沟通已结束，无法继续发送消息')
    return
  }
  if (sending.value) return
  if (!checkLogin()) return
  try {
    const files = await chooseFromAlbum(1, MAX_VIDEO_SEC)
    const file = files?.[0]
    if (!file?.path) return
    draftMedia.value = {
      path: file.path,
      fileType: file.fileType === 'video' ? 'video' : 'image',
      duration: file.duration || 1,
      thumb: file.thumb || '',
    }
    voiceMode.value = false
  } catch (e) {
    if (e?.errMsg && /cancel/i.test(e.errMsg)) return
  }
}

const sendDraftMedia = async () => {
  const draft = draftMedia.value
  if (!draft?.path) return
  try {
    uni.showLoading({ title: '上传中...', mask: true })
    const url = await uploadFileToServer(draft.path)
    let ok = false
    if (draft.fileType === 'video') {
      let poster = ''
      if (draft.thumb) {
        try {
          poster = await uploadFileToServer(draft.thumb)
        } catch (e) {}
      }
      ok = await postMessage({
        content: JSON.stringify({
          url,
          poster,
          duration: draft.duration || 1,
        }),
        messageType: MSG_VIDEO,
      })
    } else {
      ok = await postMessage({ content: url, messageType: MSG_IMAGE })
    }
    if (ok) draftMedia.value = null
  } catch (e) {
    showToast(e?.message || '上传失败')
  } finally {
    uni.hideLoading()
  }
}

const sendComposer = async () => {
  if (!canCommunicate.value) {
    showToast(communicateTip.value || '沟通已结束，无法继续发送消息')
    return
  }
  if (sending.value) return
  if (draftMedia.value) {
    await sendDraftMedia()
  }
  if (inputText.value.trim()) {
    await sendText()
  }
}

const ensureRecorder = () => {
  if (recorder) return recorder
  recorder = uni.getRecorderManager()
  recorder.onStop(async (res) => {
    recording.value = false
    if (recordCancelled) {
      recordCancelled = false
      return
    }
    const elapsed = Date.now() - recordStartedAt
    if (elapsed < MIN_VOICE_MS) {
      showToast('说话时间太短')
      return
    }
    const tempPath = res.tempFilePath
    if (!tempPath) {
      showToast('录音失败')
      return
    }
    const durationSec = Math.max(
      1,
      Math.round((res.duration || elapsed) / 1000)
    )
    try {
      uni.showLoading({ title: '发送中...', mask: true })
      const url = await uploadFileToServer(tempPath)
      await postMessage({
        content: JSON.stringify({ url, duration: durationSec }),
        messageType: MSG_VOICE,
      })
    } catch (e) {
      showToast(e?.message || '语音发送失败')
    } finally {
      uni.hideLoading()
    }
  })
  recorder.onError(() => {
    recording.value = false
    showToast('录音失败，请检查麦克风权限')
  })
  return recorder
}

const onRecordStart = () => {
  if (!canCommunicate.value) {
    showToast(communicateTip.value || '沟通已结束，无法继续发送消息')
    return
  }
  if (sending.value) return
  if (!checkLogin()) return
  recordCancelled = false
  recordStartedAt = Date.now()
  recording.value = true
  try {
    ensureRecorder().start({
      duration: MAX_VOICE_MS,
      sampleRate: 16000,
      numberOfChannels: 1,
      encodeBitRate: 48000,
      format: 'mp3',
    })
  } catch (e) {
    recording.value = false
    showToast('当前环境不支持录音')
  }
}

const onRecordEnd = () => {
  if (!recording.value) return
  try {
    ensureRecorder().stop()
  } catch (e) {
    recording.value = false
  }
}

const onRecordCancel = () => {
  if (!recording.value) return
  recordCancelled = true
  try {
    ensureRecorder().stop()
  } catch (e) {
    recording.value = false
  }
}

const toggleVoiceMode = () => {
  if (!canCommunicate.value) {
    showToast(communicateTip.value || '沟通已结束，无法继续发送消息')
    return
  }
  if (recording.value) onRecordCancel()
  voiceMode.value = !voiceMode.value
  if (voiceMode.value) clearDraftMedia()
}

const stopAudio = () => {
  if (audioPlayer) {
    try {
      audioPlayer.stop()
      audioPlayer.destroy()
    } catch (e) {}
    audioPlayer = null
  }
  playingId.value = ''
}

const playVoice = (msg) => {
  if (!msg?.mediaUrl) {
    showToast('语音不可用')
    return
  }
  if (playingId.value === msg.id) {
    stopAudio()
    return
  }
  stopAudio()
  playingId.value = msg.id
  audioPlayer = uni.createInnerAudioContext()
  audioPlayer.src = msg.mediaUrl
  audioPlayer.onEnded(() => {
    playingId.value = ''
  })
  audioPlayer.onError(() => {
    playingId.value = ''
    showToast('播放失败')
  })
  audioPlayer.play()
}

onLoad(async (opts) => {
  consultId.value = Number(opts.consultId || opts.id || 0) || null
  peerName.value = decodeURIComponent(opts.name || '对方')
  if (!checkLogin()) return
  if (!consultId.value) {
    showToast('问诊参数缺失')
    return
  }
  // 标记：紧随其后的 onShow 不要再静默刷新，避免进页二次滚动
  skipNextShowRefresh = true
  await loadMessages()
  initialLoaded.value = true
})

onShow(() => {
  if (!consultId.value || !checkLogin(false)) return
  if (skipNextShowRefresh) {
    skipNextShowRefresh = false
  } else if (initialLoaded.value) {
    loadMessages(true)
  }
  bindRealtime()
})

onHide(() => {
  unbindRealtime()
})

onUnmounted(() => {
  unbindRealtime()
  stopAudio()
  if (recording.value) onRecordCancel()
  if (mediaLayoutTimer) clearTimeout(mediaLayoutTimer)
})
</script>

<style lang="scss" scoped>
@import '@/styles/shell-tokens.scss';

.page-container.chat-page {
  height: 100vh;
  max-height: 100vh;
  display: flex;
  flex-direction: column;
  background: $sqx-bg-page;
  box-sizing: border-box;
  /* 覆盖全局 page-container 的 padding-bottom，避免整页可滚导致“卷一下” */
  padding-bottom: 0;
  overflow: hidden;
}

.block-messages.chat-scroll {
  flex: 1;
  height: 0;
  min-height: 0;
  box-sizing: border-box;
  padding: 0 $sqx-gap-page;
  opacity: 0;
}

.block-messages.chat-scroll--ready {
  opacity: 1;
}

.chat-list-inner {
  min-height: 100%;
  box-sizing: border-box;
  padding-bottom: $sqx-gap-page;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}

.msg-row {
  display: flex;
  align-items: flex-start;
  gap: $sqx-gap-section;
  margin-bottom: $sqx-gap-page;
}

.msg-row.mine {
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
  overflow: hidden;

  &--other {
    background: $sqx-brand-light;
    border: 1rpx solid rgba(29, 185, 84, 0.28);
  }

  &--mine {
    background: $sqx-blue;
  }
}

.avatar-img {
  width: 100%;
  height: 100%;
  display: block;
}

.avatar-text {
  font-size: 26rpx;
  font-weight: bold;
  color: $sqx-brand;
}

.avatar--mine .avatar-text {
  color: #fff;
}

.bubble-wrap {
  max-width: calc(100% - 80rpx);
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.msg-row.mine .bubble-wrap {
  align-items: flex-end;
}

.bubble {
  padding: 20rpx 24rpx;
  border-radius: $sqx-radius-lg;
  font-size: 28rpx;
  line-height: 1.65;
  color: $sqx-text-body;
  background: $sqx-bg-card;
  box-shadow: $sqx-shadow-card;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.msg-row.mine .bubble {
  background: $sqx-brand;
  color: #fff;
}

.bubble--media {
  padding: 8rpx;
  background: $sqx-bg-card;
  overflow: hidden;
}

.msg-row.mine .bubble--media {
  background: $sqx-bg-card;
}

.bubble-image {
  display: block;
  max-width: 360rpx;
  min-width: 160rpx;
  border-radius: 12rpx;
}

.bubble--video {
  padding: 0;
  overflow: hidden;
}

.bubble-video {
  display: block;
  width: 360rpx;
  height: 480rpx;
  border-radius: 12rpx;
  background: #000;
}

.bubble--voice {
  display: flex;
  align-items: center;
  gap: 12rpx;
  min-width: 180rpx;
  max-width: 360rpx;
}

.voice-wave {
  display: flex;
  align-items: flex-end;
  gap: 6rpx;
  height: 28rpx;
  flex: 1;
}

.voice-bar {
  width: 6rpx;
  border-radius: 4rpx;
  background: currentColor;
  opacity: 0.55;
  height: 12rpx;

  &:nth-child(2) {
    height: 22rpx;
  }
  &:nth-child(3) {
    height: 16rpx;
  }
}

.bubble--voice-playing .voice-bar {
  animation: voice-pulse 0.8s ease-in-out infinite;
  &:nth-child(2) {
    animation-delay: 0.15s;
  }
  &:nth-child(3) {
    animation-delay: 0.3s;
  }
}

@keyframes voice-pulse {
  0%,
  100% {
    opacity: 0.35;
    transform: scaleY(0.7);
  }
  50% {
    opacity: 1;
    transform: scaleY(1);
  }
}

.voice-duration {
  font-size: 24rpx;
  opacity: 0.9;
  flex-shrink: 0;
}

.time {
  font-size: 20rpx;
  color: $sqx-text-placeholder;
}

.bottom-dock {
  flex-shrink: 0;
  background: $sqx-bg-card;
  border-top: 1rpx solid $sqx-border;
  padding-bottom: env(safe-area-inset-bottom);
}

.closed-banner {
  padding: 28rpx 32rpx;
  text-align: center;
  font-size: 26rpx;
  color: $sqx-text-secondary;
  line-height: 1.5;
}

.draft-inline {
  position: relative;
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  overflow: visible;
  flex-shrink: 0;
}

.draft-inline__img {
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  background: $sqx-bg-page;
  display: block;
}

.draft-inline__video {
  position: relative;
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  overflow: hidden;
}

.draft-inline__video-fallback {
  width: 64rpx;
  height: 64rpx;
  background: #333;
}

.draft-inline__play {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.25);
}

.draft-inline__close {
  position: absolute;
  top: -10rpx;
  right: -10rpx;
  width: 28rpx;
  height: 28rpx;
  border-radius: 14rpx;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
}

.block-input-bar.input-bar {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx 24rpx;
}

.tool-btn {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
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
}

.chat-input__placeholder {
  color: $sqx-text-placeholder;
  font-size: 28rpx;
}

.voice-hold-wrap {
  flex: 1;
  min-width: 0;
}

.voice-hold {
  height: 72rpx;
  border-radius: 36rpx;
  background: $sqx-bg-page;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: $sqx-text-body;
  font-weight: 600;
  user-select: none;

  &--active {
    background: rgba($sqx-brand, 0.15);
    color: $sqx-brand;
  }
}

.record-tip {
  text-align: center;
  font-size: 24rpx;
  color: $sqx-brand;
  padding-bottom: 12rpx;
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

  &--disabled {
    opacity: 0.6;
  }
}
</style>

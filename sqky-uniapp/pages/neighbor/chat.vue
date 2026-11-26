<template>
  <view class="page-container chat-page">
    <sqx-nav-bar title="邻里咨询" />

    <view class="block-post-brief">
      <sqx-card padding="md" :shadow="true">
        <view class="info-bar">
          <view class="info-bar__main">
            <text class="info-bar__title">{{ postTitle || '邻里信息' }}</text>
            <text v-if="targetName" class="info-bar__peer">与 {{ targetName }} 咨询中</text>
          </view>
          <text v-if="showPrice" class="info-bar__price">¥{{ postPrice }}</text>
        </view>
      </sqx-card>
    </view>

    <scroll-view
      scroll-y
      class="block-messages chat-scroll"
      :scroll-into-view="scrollInto"
      scroll-with-animation
      :enable-flex="true"
    >
      <view class="chat-list-inner">
        <view v-if="loading && !messages.length" class="chat-loading">
          <u-loading-icon size="28" color="var(--sqx-brand)" />
          <text class="chat-loading__text">加载消息中...</text>
        </view>

        <sqx-empty
          v-else-if="!messages.length"
          icon="chat"
          :use-uicon="true"
          :icon-size="80"
          text="暂无消息，发送第一条留言吧"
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
              v-if="msg.senderAvatar"
              class="avatar-img"
              :src="msg.senderAvatar"
              mode="aspectFill"
            />
            <text v-else class="avatar-text">{{ avatarLabel(msg.senderName) }}</text>
          </view>
          <view class="bubble-wrap">
            <view
              v-if="msg.messageType === 1"
              :class="['bubble', isEmojiOnly(msg.content) && 'bubble--emoji']"
            >{{ msg.content }}</view>
            <view
              v-else-if="msg.messageType === 2"
              class="bubble bubble--media"
              @click="previewImages(msg.mediaUrl)"
            >
              <image class="bubble-image" :src="msg.mediaUrl" mode="widthFix" />
            </view>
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
            <view v-else-if="msg.messageType === 4" class="bubble bubble--media bubble--video">
              <video
                class="bubble-video"
                :src="msg.mediaUrl"
                :poster="msg.poster"
                controls
                object-fit="contain"
                :show-center-play-btn="true"
              />
            </view>
            <view v-else class="bubble">{{ msg.content }}</view>
            <text v-if="msg.showTime" class="time">{{ msg.time }}</text>
          </view>
          <view v-if="msg.isMine" class="avatar avatar--mine">
            <image
              v-if="msg.senderAvatar || myAvatar"
              class="avatar-img"
              :src="msg.senderAvatar || myAvatar"
              mode="aspectFill"
            />
            <text v-else class="avatar-text">我</text>
          </view>
        </view>
        <view class="scroll-bottom-spacer" />
      </view>
    </scroll-view>

    <view class="bottom-dock">
      <view class="composer">
        <view
          class="composer__icon"
          hover-class="composer__icon--pressed"
          @click="toggleVoiceMode"
        >
          <u-icon :name="voiceMode ? 'edit-pen' : 'mic'" color="#2f3542" :size="22" />
        </view>

        <view v-if="voiceMode" class="composer__voice">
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

        <view v-else class="composer__field">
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
              <u-icon name="close" color="#fff" size="16" />
            </view>
          </view>
          <input
            v-model="inputText"
            class="composer__input"
            placeholder="说点什么…"
            placeholder-class="composer__placeholder"
            confirm-type="send"
            :disabled="sending"
            :adjust-position="true"
            @focus="onInputFocus"
            @confirm="sendComposer"
          />
          <view
            class="composer__emoji-trigger"
            hover-class="composer__icon--pressed"
            @click.stop="toggleEmojiPanel"
          >
            <text v-if="emojiPanel" class="composer__emoji-aa">Aa</text>
            <text v-else class="composer__emoji-glyph">😊</text>
          </view>
        </view>

        <view
          v-if="canSend && !voiceMode"
          class="composer__send"
          hover-class="composer__send--pressed"
          @click="sendComposer"
        >
          发送
        </view>
        <view
          v-else-if="!voiceMode"
          class="composer__icon"
          hover-class="composer__icon--pressed"
          @click="toggleMorePanel"
        >
          <u-icon :name="morePanel ? 'close' : 'plus'" color="#2f3542" :size="24" />
        </view>
      </view>

      <view v-if="recording" class="record-tip">松开发送 · 上滑可取消录音</view>

      <!-- 表情面板 -->
      <view v-if="emojiPanel && !voiceMode" class="panel panel--emoji">
        <scroll-view scroll-y class="emoji-scroll">
          <view class="emoji-grid">
            <view
              v-for="(em, idx) in emojiList"
              :key="idx"
              class="emoji-cell"
              hover-class="emoji-cell--pressed"
              @click="insertEmoji(em)"
            >
              <text class="emoji-cell__text">{{ em }}</text>
            </view>
          </view>
        </scroll-view>
        <view class="emoji-toolbar">
          <view class="emoji-toolbar__hint">点选插入 · 可连发</view>
          <view
            :class="['emoji-toolbar__send', !inputText.trim() && 'emoji-toolbar__send--disabled']"
            @click="sendComposer"
          >
            发送
          </view>
        </view>
      </view>

      <!-- 更多：相册媒体 -->
      <view v-if="morePanel && !voiceMode" class="panel panel--more">
        <view class="more-grid">
          <view class="more-item" hover-class="more-item--pressed" @click="pickAlbum">
            <view class="more-item__icon more-item__icon--album">
              <u-icon name="photo" color="#1db954" :size="28" />
            </view>
            <text class="more-item__label">相册</text>
          </view>
          <view class="more-item" hover-class="more-item--pressed" @click="pickCamera">
            <view class="more-item__icon more-item__icon--camera">
              <u-icon name="camera" color="#2979ff" :size="28" />
            </view>
            <text class="more-item__label">拍摄</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, nextTick, onUnmounted } from 'vue'
import { onLoad, onShow, onHide, onUnload } from '@dcloudio/uni-app'
import {
  apiNeighborChatList,
  apiNeighborSendMessage,
  apiNeighborDetail,
  apiNeighborChatRead,
} from '@/api/index.js'
import {
  checkLogin,
  showToast,
  chooseFromAlbum,
  uploadFileToServer,
  previewImages,
  captureByCamera,
} from '@/utils/index.js'
import {
  normalizeChatList,
  normalizeChatMessage,
  normalizeNeighborPost,
  resolvePostCode,
  withChatTimeVisibility,
} from '@/utils/communityLife.js'
import { subscribeNeighborChat } from '@/utils/consultChatSocket.js'
import { useStore } from '@/store/index.js'
import SqxCard from '@/components/sqx-card/sqx-card.vue'
import SqxEmpty from '@/components/sqx-empty/sqx-empty.vue'

const store = useStore()
const myAvatar = computed(() => store.userInfo?.avatar || '')

const MSG_TEXT = 1
const MSG_IMAGE = 2
const MSG_VOICE = 3
const MSG_VIDEO = 4
const MIN_VOICE_MS = 800
const MAX_VOICE_MS = 60000
const MAX_VIDEO_SEC = 60

/** 常用表情（Unicode，两端兼容，无需资源包） */
const EMOJI_LIST = [
  '😀', '😁', '😂', '🤣', '😊', '😍', '😘', '😜', '🤗', '🤔',
  '😅', '😆', '😉', '😋', '😎', '🥰', '😇', '🙃', '😏', '😌',
  '😔', '😢', '😭', '😤', '😠', '🤯', '😱', '😳', '🥵', '🥶',
  '😴', '🤤', '😷', '🤒', '🤕', '🤢', '🤮', '🥴', '😵', '🤠',
  '👍', '👎', '👏', '🙏', '💪', '✌️', '🤝', '👋', '👌', '❤️',
  '💛', '💚', '💙', '💜', '🖤', '💔', '💕', '💖', '💗', '💘',
  '🔥', '⭐', '🌟', '✨', '🎉', '🎊', '🎁', '🎈', '🌹', '🌸',
  '☀️', '🌙', '⛅', '🌧️', '❄️', '🌈', '☕', '🍵', '🍺', '🍰',
  '✅', '❌', '❗', '❓', '💯', '📌', '🏠', '🚗', '⏰', '💰',
]

const postCode = ref('')
const peerUserId = ref(null)
const targetName = ref('')
const postTitle = ref('')
const postPrice = ref(null)
const postType = ref('')
const messages = ref([])
const displayMessages = computed(() => withChatTimeVisibility(messages.value))
const inputText = ref('')
const sending = ref(false)
const loading = ref(false)
const scrollInto = ref('')
const voiceMode = ref(false)
const recording = ref(false)
const playingId = ref('')
const emojiPanel = ref(false)
const morePanel = ref(false)
const emojiList = EMOJI_LIST
/** @type {import('vue').Ref<null | { path: string, fileType: 'image'|'video', duration: number, thumb: string }>} */
const draftMedia = ref(null)

const showPrice = computed(() => postType.value !== 'help' && postPrice.value != null)
const canSend = computed(() => !!(inputText.value.trim() || draftMedia.value))

const isEmojiOnly = (text) => {
  const s = String(text || '').trim()
  if (!s) return false
  // 去掉常见空白后，若几乎全是 emoji/符号则放大展示
  const stripped = s.replace(/\s/g, '')
  return stripped.length > 0 && stripped.length <= 8 && !/[\u4e00-\u9fffA-Za-z0-9]/.test(stripped)
}

let recorder = null
let audioPlayer = null
let recordStartedAt = 0
let recordCancelled = false
/** @type {(() => void) | null} */
let unsubscribeSocket = null
let fetching = false
let skipNextShowRefresh = false

const avatarLabel = (name) => {
  const n = (name || '邻').trim()
  return n.slice(0, 1)
}

const formatDuration = (sec) => {
  const n = Math.max(1, Math.round(Number(sec) || 1))
  return `${n}″`
}

const scrollBottom = () => {
  nextTick(() => {
    if (messages.value.length) {
      scrollInto.value = ''
      nextTick(() => {
        scrollInto.value = 'msg-' + messages.value[messages.value.length - 1].id
      })
    }
  })
}

const appendOrReplace = (msg) => {
  if (!msg?.id) return
  const idx = messages.value.findIndex((m) => m.id === msg.id)
  if (idx >= 0) {
    messages.value.splice(idx, 1, msg)
  } else {
    messages.value.push(msg)
  }
  scrollBottom()
}

const markRead = async () => {
  if (!postCode.value || peerUserId.value == null) return
  try {
    await apiNeighborChatRead(postCode.value, peerUserId.value)
  } catch (e) {}
}

const loadPostBrief = async () => {
  if (!postCode.value) return
  try {
    const res = await apiNeighborDetail(postCode.value)
    if (res.code === 0 && res.data) {
      const post = normalizeNeighborPost(res.data)
      postTitle.value = post.title || postTitle.value
      postPrice.value = post.price
      postType.value = post.type
      postCode.value = post.postCode || postCode.value
      if (peerUserId.value == null && post.userId != null) {
        peerUserId.value = Number(post.userId)
      }
      if (!targetName.value && post.userName) {
        targetName.value = post.userName
      }
    }
  } catch (e) {}
}

const loadMessages = async (silent = false) => {
  if (!postCode.value || fetching) return
  fetching = true
  if (!silent) loading.value = true
  try {
    const res = await apiNeighborChatList(postCode.value, peerUserId.value)
    if (res.code === 0) {
      messages.value = normalizeChatList(res.data)
      const other = messages.value.find((m) => !m.isMine)
      if (other?.senderName) targetName.value = other.senderName
      await markRead()
      scrollBottom()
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
    fetching = false
    if (!silent) loading.value = false
  }
}

const postMessage = async ({ content, messageType }) => {
  if (sending.value) return false
  if (!checkLogin()) return false
  sending.value = true
  try {
    const res = await apiNeighborSendMessage({
      postCode: postCode.value,
      content,
      messageType,
      peerUserId: peerUserId.value,
    })
    if (res.code === 0) {
      if (res.data) {
        appendOrReplace(normalizeChatMessage(res.data))
      } else {
        await loadMessages(true)
      }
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

const closePanels = () => {
  emojiPanel.value = false
  morePanel.value = false
}

const toggleEmojiPanel = () => {
  if (recording.value) onRecordCancel()
  voiceMode.value = false
  morePanel.value = false
  emojiPanel.value = !emojiPanel.value
}

const toggleMorePanel = () => {
  if (recording.value) onRecordCancel()
  voiceMode.value = false
  emojiPanel.value = false
  morePanel.value = !morePanel.value
}

const onInputFocus = () => {
  closePanels()
}

const insertEmoji = (em) => {
  if (!em) return
  inputText.value = `${inputText.value || ''}${em}`
}

const pickAlbum = async () => {
  if (sending.value) return
  if (!checkLogin()) return
  closePanels()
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

const pickCamera = () => {
  if (sending.value) return
  if (!checkLogin()) return
  closePanels()
  uni.showActionSheet({
    itemList: ['拍照', '录像'],
    success: async (sheet) => {
      try {
        const mode = sheet.tapIndex === 1 ? 'video' : 'photo'
        const files = await captureByCamera(mode, MAX_VIDEO_SEC)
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
    },
  })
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
  if (sending.value) return
  if (draftMedia.value) await sendDraftMedia()
  if (inputText.value.trim()) await sendText()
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
    const durationSec = Math.max(1, Math.round((res.duration || elapsed) / 1000))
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
  if (recording.value) onRecordCancel()
  closePanels()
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

const onRealtime = (data) => {
  if (data?.biz !== 'neighbor_chat') return
  if (data.postCode && data.postCode !== postCode.value) return
  const payload = data.payload
  if (!payload) return
  // 推送只发给接收方；校验发送者是否为当前会话对方
  if (peerUserId.value != null && Number(payload.senderUserId) !== Number(peerUserId.value)) {
    return
  }
  appendOrReplace(normalizeChatMessage(payload))
  markRead()
}

const bindRealtime = () => {
  if (unsubscribeSocket) return
  unsubscribeSocket = subscribeNeighborChat(onRealtime)
}

const unbindRealtime = () => {
  if (unsubscribeSocket) {
    unsubscribeSocket()
    unsubscribeSocket = null
  }
}

onLoad(async (opts) => {
  postCode.value = resolvePostCode(decodeURIComponent(opts.neighborId || opts.id || ''))
  targetName.value = decodeURIComponent(opts.name || '发布者')
  postTitle.value = decodeURIComponent(opts.title || '')
  if (opts.peerUserId != null && opts.peerUserId !== '') {
    peerUserId.value = Number(opts.peerUserId)
  }
  if (!checkLogin()) return
  skipNextShowRefresh = true
  await loadPostBrief()
  await loadMessages()
  bindRealtime()
})

onShow(() => {
  if (!postCode.value) return
  if (skipNextShowRefresh) {
    skipNextShowRefresh = false
  } else {
    loadMessages(true)
  }
  bindRealtime()
})

onHide(() => {
  unbindRealtime()
  stopAudio()
})

onUnload(() => {
  unbindRealtime()
  stopAudio()
})

onUnmounted(() => {
  unbindRealtime()
  stopAudio()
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

.block-post-brief {
  flex-shrink: 0;
  padding: $sqx-gap-section $sqx-gap-page 0;
}

.info-bar {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.info-bar__main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.info-bar__title {
  font-size: 30rpx;
  font-weight: 700;
  color: $sqx-text-primary;
  line-height: 1.35;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.info-bar__peer {
  font-size: 24rpx;
  color: $sqx-text-secondary;
  line-height: 1.3;
}

.info-bar__price {
  flex-shrink: 0;
  font-size: 32rpx;
  font-weight: 700;
  color: $sqx-orange;
  line-height: 1.2;
}

.block-messages.chat-scroll {
  flex: 1;
  min-height: 0;
  height: 0;
}

.chat-list-inner {
  padding: $sqx-gap-page;
  box-sizing: border-box;
}

.chat-loading {
  padding: 80rpx 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
}

.chat-loading__text {
  font-size: 24rpx;
  color: $sqx-text-secondary;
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

.msg-row.other .bubble-wrap {
  align-items: flex-start;
}

.bubble {
  display: inline-block;
  width: fit-content;
  max-width: 100%;
  padding: 10rpx 16rpx;
  border-radius: 16rpx;
  font-size: 28rpx;
  line-height: 1.4;
  color: $sqx-text-body;
  background: $sqx-bg-card;
  box-shadow: $sqx-shadow-card;
  box-sizing: border-box;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.msg-row.mine .bubble {
  background: $sqx-brand;
  color: #fff;
  box-shadow: 0 2rpx 12rpx rgba(29, 185, 84, 0.28);
}

.bubble--emoji {
  padding: 6rpx 10rpx;
  font-size: 48rpx;
  line-height: 1.2;
  background: transparent !important;
  box-shadow: none !important;
}

.bubble--media {
  padding: 8rpx;
  background: $sqx-bg-card;
  overflow: hidden;
}

.msg-row.mine .bubble--media {
  background: $sqx-bg-card;
  box-shadow: $sqx-shadow-card;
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
  background: #f7f8fa;
  border-top: 1rpx solid rgba(0, 0, 0, 0.06);
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

.composer {
  display: flex;
  align-items: flex-end;
  gap: 12rpx;
  padding: 14rpx 20rpx 12rpx;
  box-sizing: border-box;
}

.composer__icon {
  width: 68rpx;
  height: 68rpx;
  border-radius: 34rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: transparent;

  &--pressed {
    opacity: 0.55;
  }
}

.composer__field {
  flex: 1;
  min-width: 0;
  min-height: 68rpx;
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 6rpx 8rpx 6rpx 18rpx;
  background: #fff;
  border-radius: 34rpx;
  border: 1rpx solid rgba(0, 0, 0, 0.06);
  box-sizing: border-box;
}

.composer__input {
  flex: 1;
  min-width: 0;
  height: 56rpx;
  font-size: 28rpx;
  color: $sqx-text-body;
  background: transparent;
}

.composer__placeholder {
  color: #b8bec8;
  font-size: 28rpx;
}

.composer__emoji-trigger {
  width: 56rpx;
  height: 56rpx;
  border-radius: 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.composer__emoji-glyph {
  font-size: 34rpx;
  line-height: 1;
}

.composer__emoji-aa {
  font-size: 26rpx;
  font-weight: 700;
  color: #5c6570;
  line-height: 1;
}

.composer__send {
  flex-shrink: 0;
  height: 68rpx;
  min-width: 108rpx;
  padding: 0 26rpx;
  border-radius: 34rpx;
  background: $sqx-brand;
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;

  &--pressed {
    opacity: 0.86;
  }
}

.composer__voice {
  flex: 1;
  min-width: 0;
}

.draft-inline {
  position: relative;
  width: 56rpx;
  height: 56rpx;
  border-radius: 12rpx;
  overflow: visible;
  flex-shrink: 0;
}

.draft-inline__img {
  width: 56rpx;
  height: 56rpx;
  border-radius: 12rpx;
  background: $sqx-bg-page;
  display: block;
}

.draft-inline__video {
  position: relative;
  width: 56rpx;
  height: 56rpx;
  border-radius: 12rpx;
  overflow: hidden;
}

.draft-inline__video-fallback {
  width: 56rpx;
  height: 56rpx;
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

.voice-hold {
  height: 68rpx;
  border-radius: 34rpx;
  background: #fff;
  border: 1rpx solid rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: $sqx-text-body;
  font-weight: 600;
  user-select: none;

  &--active {
    background: rgba($sqx-brand, 0.12);
    color: $sqx-brand;
    border-color: rgba($sqx-brand, 0.28);
  }
}

.record-tip {
  text-align: center;
  font-size: 22rpx;
  color: $sqx-brand;
  padding: 0 24rpx 10rpx;
}

.panel {
  background: #eef0f3;
  border-top: 1rpx solid rgba(0, 0, 0, 0.04);
}

.panel--emoji {
  height: 420rpx;
  display: flex;
  flex-direction: column;
}

.emoji-scroll {
  flex: 1;
  height: 0;
  padding: 12rpx 8rpx 0;
  box-sizing: border-box;
}

.emoji-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 0 8rpx 8rpx;
}

.emoji-cell {
  width: 12.5%;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12rpx;

  &--pressed {
    background: rgba(0, 0, 0, 0.06);
  }
}

.emoji-cell__text {
  font-size: 40rpx;
  line-height: 1;
}

.emoji-toolbar {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10rpx 20rpx 14rpx;
  background: #e8eaee;
}

.emoji-toolbar__hint {
  font-size: 22rpx;
  color: $sqx-text-placeholder;
}

.emoji-toolbar__send {
  height: 56rpx;
  min-width: 108rpx;
  padding: 0 24rpx;
  border-radius: 28rpx;
  background: $sqx-brand;
  color: #fff;
  font-size: 26rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;

  &--disabled {
    opacity: 0.45;
  }
}

.panel--more {
  padding: 28rpx 32rpx 36rpx;
}

.more-grid {
  display: flex;
  gap: 36rpx;
}

.more-item {
  width: 128rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;

  &--pressed {
    opacity: 0.72;
  }
}

.more-item__icon {
  width: 104rpx;
  height: 104rpx;
  border-radius: 24rpx;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.04);

  &--album {
    color: $sqx-brand;
  }

  &--camera {
    color: $sqx-blue;
  }
}

.more-item__label {
  font-size: 22rpx;
  color: $sqx-text-secondary;
}
</style>

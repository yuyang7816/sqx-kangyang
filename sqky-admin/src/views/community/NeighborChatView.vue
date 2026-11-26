<script setup>
import { onMounted, reactive, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import AppDialog from '@/components/common/AppDialog.vue'
import { neighborChatMessagesApi, neighborChatPageApi } from '@/api/modules/neighbor'
import { showError } from '@/utils/modal'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  senderPhone: '',
  keyword: '',
})

const chatVisible = ref(false)
const chatLoading = ref(false)
const chatTitle = ref('聊天记录')
const chatList = ref([])

async function loadData() {
  loading.value = true
  try {
    const data = await neighborChatPageApi({
      page: pageNum.value,
      limit: pageSize.value,
      senderPhone: filters.senderPhone || undefined,
      keyword: filters.keyword || undefined,
    })
    tableData.value = data.list
    total.value = data.total
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  Object.assign(filters, { senderPhone: '', keyword: '' })
  pageNum.value = 1
  loadData()
}

function messageTypeLabel(type) {
  const map = { 1: '文本', 2: '图片', 3: '语音', 4: '视频' }
  return map[Number(type)] || '文本'
}

/** 解析图片 URL / 音视频 JSON，与移动端一致 */
function parseMedia(msg) {
  const type = Number(msg?.messageType) || 1
  const raw = String(msg?.content || '').trim()
  if (type === 2) {
    return { url: raw, poster: '', duration: 0 }
  }
  if (type === 3 || type === 4) {
    if (raw.startsWith('{')) {
      try {
        const obj = JSON.parse(raw)
        return {
          url: obj.url || obj.path || '',
          poster: obj.poster || obj.thumb || '',
          duration: Number(obj.duration) || 0,
        }
      } catch (_) {
        /* fallthrough */
      }
    }
    return { url: raw, poster: '', duration: 0 }
  }
  return { url: '', poster: '', duration: 0 }
}

function formatDuration(sec) {
  const n = Math.max(0, Math.round(Number(sec) || 0))
  if (n < 60) return `${n}"`
  const m = Math.floor(n / 60)
  const s = n % 60
  return `${m}'${String(s).padStart(2, '0')}"`
}

async function openChat(row) {
  if (!row?.postCode || row.senderUserId == null || row.receiverUserId == null) {
    showError('会话信息不完整')
    return
  }
  chatTitle.value = `${row.postTitle || row.postCode} · 聊天记录`
  chatVisible.value = true
  chatLoading.value = true
  chatList.value = []
  try {
    const list = await neighborChatMessagesApi({
      postCode: row.postCode,
      userIdA: row.senderUserId,
      userIdB: row.receiverUserId,
    })
    const rows = Array.isArray(list) ? list : []
    chatList.value = rows.map((msg) => ({
      ...msg,
      media: parseMedia(msg),
    }))
  } catch (error) {
    showError(error?.msg || error?.message || '加载聊天记录失败')
  } finally {
    chatLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>邻里互助聊天</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="用户手机"><el-input v-model="filters.senderPhone" clearable placeholder="会话任一方" /></el-form-item>
      <el-form-item label="内容"><el-input v-model="filters.keyword" clearable placeholder="最近消息关键字" /></el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="postTitle" label="帖子标题" min-width="140" show-overflow-tooltip />
      <el-table-column label="用户一" min-width="150">
        <template #default="{ row }">
          <div>{{ row.senderName || '-' }}</div>
          <div class="muted">{{ row.senderPhone || '' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="用户二" min-width="150">
        <template #default="{ row }">
          <div>{{ row.receiverName || '-' }}</div>
          <div class="muted">{{ row.receiverPhone || '' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="最近消息" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">
          <span class="muted">{{ messageTypeLabel(row.messageType) }} · </span>{{ row.content || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="消息数" width="90" align="center">
        <template #default="{ row }">{{ row.messageCount ?? '-' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="最近时间" min-width="170" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openChat(row)">查看记录</el-button>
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

    <AppDialog v-model="chatVisible" :title="chatTitle" :show-footer="false" width="720px">
      <div v-loading="chatLoading" class="chat-panel">
        <el-empty v-if="!chatLoading && !chatList.length" description="暂无聊天记录" />
        <div v-else class="chat-list">
          <div v-for="(msg, idx) in chatList" :key="msg.chatCode || idx" class="chat-item">
            <div class="chat-meta">
              <span class="chat-name">{{ msg.senderName || '用户' }}</span>
              <span class="chat-time">{{ msg.createTime || '' }}</span>
            </div>
            <div class="chat-content">
              <template v-if="Number(msg.messageType) === 1">{{ msg.content || '-' }}</template>
              <template v-else-if="Number(msg.messageType) === 2">
                <el-image
                  v-if="msg.media?.url"
                  class="chat-image"
                  :src="msg.media.url"
                  fit="contain"
                  :preview-src-list="[msg.media.url]"
                  preview-teleported
                />
                <span v-else class="muted">[图片缺失]</span>
              </template>
              <template v-else-if="Number(msg.messageType) === 3">
                <audio
                  v-if="msg.media?.url"
                  class="chat-audio"
                  :src="msg.media.url"
                  controls
                  preload="none"
                />
                <span v-else class="muted">[语音缺失]</span>
                <span v-if="msg.media?.duration" class="muted chat-duration">
                  {{ formatDuration(msg.media.duration) }}
                </span>
              </template>
              <template v-else-if="Number(msg.messageType) === 4">
                <video
                  v-if="msg.media?.url"
                  class="chat-video"
                  :src="msg.media.url"
                  :poster="msg.media.poster || undefined"
                  controls
                  preload="metadata"
                />
                <span v-else class="muted">[视频缺失]</span>
              </template>
              <template v-else>{{ msg.content || `[${messageTypeLabel(msg.messageType)}]` }}</template>
            </div>
          </div>
        </div>
      </div>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
.muted { color: #909399; font-size: 12px; }
.chat-panel { min-height: 160px; max-height: 60vh; overflow: auto; }
.chat-list { display: flex; flex-direction: column; gap: 12px; }
.chat-item { padding: 10px 12px; background: #f7f8fa; border-radius: 8px; }
.chat-meta { display: flex; justify-content: space-between; gap: 12px; margin-bottom: 6px; }
.chat-name { font-weight: 600; color: #303133; }
.chat-time { color: #909399; font-size: 12px; white-space: nowrap; }
.chat-content { color: #606266; word-break: break-word; white-space: pre-wrap; }
.chat-image {
  max-width: 240px;
  max-height: 240px;
  border-radius: 6px;
  background: #fff;
  cursor: zoom-in;
}
.chat-video {
  display: block;
  width: 100%;
  max-width: 360px;
  max-height: 280px;
  border-radius: 6px;
  background: #000;
}
.chat-audio {
  width: 100%;
  max-width: 320px;
  vertical-align: middle;
}
.chat-duration { margin-left: 8px; }
</style>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import { consultationChatListApi, consultationRecordInfoApi, consultationRecordPageApi } from '@/api/modules/consultation'
import { RISK_LEVEL_OPTIONS, enumLabel } from '@/constants/labels'
import { showError } from '@/utils/modal'

const loading = ref(false)
const detailVisible = ref(false)
const detailLoading = ref(false)
const chatVisible = ref(false)
const chatLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const detail = ref(null)
const chatList = ref([])
const chatTitle = ref('医患聊天记录')
const filters = reactive({ userPhone: '', status: '', riskLevel: '' })
const statusMap = { 1: '分析中', 2: '已诊断', 3: '已预约', 4: '已完成' }

async function loadData() {
  loading.value = true
  try {
    const data = await consultationRecordPageApi({
      page: pageNum.value, limit: pageSize.value,
      userPhone: filters.userPhone || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
      riskLevel: filters.riskLevel || undefined,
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
  Object.assign(filters, { userPhone: '', status: '', riskLevel: '' })
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    detail.value = await consultationRecordInfoApi(row.id)
  } catch (error) {
    showError(error?.msg || error?.message || '加载详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

async function openChat(row) {
  chatTitle.value = `医患聊天 · ${row.userPhone || row.id}`
  chatVisible.value = true
  chatLoading.value = true
  chatList.value = []
  try {
    const list = await consultationChatListApi(row.id)
    const rows = Array.isArray(list) ? list : []
    chatList.value = rows.map((msg) => ({
      ...msg,
      media: parseMedia(msg),
    }))
  } catch (error) {
    showError(error?.msg || error?.message || '加载聊天记录失败')
    chatVisible.value = false
  } finally {
    chatLoading.value = false
  }
}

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

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>问诊记录</strong></template>
    <el-form inline class="filter-form" @submit.prevent="pageNum = 1; loadData()">
      <el-form-item label="用户手机"><el-input v-model="filters.userPhone" clearable /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable style="width: 120px">
          <el-option label="分析中" :value="1" /><el-option label="已诊断" :value="2" /><el-option label="已预约" :value="3" /><el-option label="已完成" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item label="风险等级">
        <el-select v-model="filters.riskLevel" clearable placeholder="全部" style="width: 120px">
          <el-option label="低风险" value="low" />
          <el-option label="中风险" value="medium" />
          <el-option label="高风险" value="high" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" native-type="submit">查询</el-button><el-button @click="resetFilters">重置</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="userPhone" label="用户手机" width="130" />
      <el-table-column prop="symptomSummary" label="症状摘要" min-width="160" show-overflow-tooltip />
      <el-table-column label="状态" width="100"><template #default="{ row }">{{ statusMap[row.status] ?? row.status }}</template></el-table-column>
      <el-table-column label="风险等级" width="100">
        <template #default="{ row }">{{ enumLabel(RISK_LEVEL_OPTIONS, row.riskLevel, row.riskLevel || '-') }}</template>
      </el-table-column>
      <el-table-column prop="bookDoctorName" label="预约医生" width="110" />
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button link type="success" @click="openChat(row)">聊天记录</el-button>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination :current-page="pageNum" :page-size="pageSize" :total="total" @update:current-page="pageNum = $event; loadData()" @update:page-size="pageSize = $event; pageNum = 1; loadData()" />
    <AppDialog v-model="detailVisible" title="问诊详情" :show-footer="false">
      <div v-loading="detailLoading">
        <el-descriptions v-if="detail" :column="1" border>
          <el-descriptions-item label="用户手机">{{ detail.userPhone }}</el-descriptions-item>
          <el-descriptions-item label="症状描述">{{ detail.description }}</el-descriptions-item>
          <el-descriptions-item label="诊断结论">{{ detail.conclusion || '-' }}</el-descriptions-item>
          <el-descriptions-item label="可靠性">{{ detail.reliability != null ? `${detail.reliability}%` : '-' }}</el-descriptions-item>
          <el-descriptions-item label="风险等级">{{ enumLabel(RISK_LEVEL_OPTIONS, detail.riskLevel, detail.riskLevel || '-') }}</el-descriptions-item>
          <el-descriptions-item label="推荐药品">{{ (detail.drugNames || []).join('、') || '-' }}</el-descriptions-item>
          <el-descriptions-item label="预约医生">{{ detail.bookDoctorName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="预约时段">{{ detail.bookSlotLabel || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </AppDialog>

    <AppDialog v-model="chatVisible" :title="chatTitle" :show-footer="false" width="720px">
      <div v-loading="chatLoading" class="chat-panel">
        <el-empty v-if="!chatLoading && !chatList.length" description="暂无聊天记录" />
        <div v-else class="chat-list">
          <div v-for="(msg, idx) in chatList" :key="msg.chatCode || idx" class="chat-item">
            <div class="chat-meta">
              <span class="chat-name">{{ msg.senderName || '用户' }}</span>
              <span class="chat-arrow">→</span>
              <span class="chat-name">{{ msg.receiverName || '用户' }}</span>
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
                <audio v-if="msg.media?.url" class="chat-audio" :src="msg.media.url" controls preload="none" />
                <span v-else class="muted">[语音缺失]</span>
                <span v-if="msg.media?.duration" class="muted"> {{ formatDuration(msg.media.duration) }}</span>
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
              <template v-else>{{ msg.content || '-' }}</template>
            </div>
          </div>
        </div>
      </div>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.filter-form { margin-bottom: 12px; }
.chat-panel { min-height: 160px; max-height: 60vh; overflow: auto; }
.chat-list { display: flex; flex-direction: column; gap: 12px; }
.chat-item {
  padding: 10px 12px;
  background: #f7f8fa;
  border-radius: 8px;
}
.chat-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
  font-size: 12px;
  color: #909399;
}
.chat-name { color: #606266; font-weight: 500; }
.chat-time { margin-left: auto; }
.chat-content {
  font-size: 14px;
  color: #303133;
  white-space: pre-wrap;
  word-break: break-word;
}
.chat-image { max-width: 240px; max-height: 240px; border-radius: 6px; }
.chat-audio, .chat-video { max-width: 100%; }
.chat-video { max-height: 280px; }
.muted { color: #999; }
</style>

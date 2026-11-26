<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import {
  deleteAppUserApi,
  getAppUserInfo,
  updateAppUserApi,
  userAddressPageApi,
  userFavoritesPageApi,
  userTeamMembersApi,
  userTeamSummaryApi,
} from '@/api/modules/app-user'
import { activityApi, activityRegistrationsApi } from '@/api/modules/activity'
import { consultationChatListApi, consultationRecordPageApi } from '@/api/modules/consultation'
import { jobApplicationPageApi, jobPostingApi } from '@/api/modules/job'
import { orderPageApi, userPaymentPageApi } from '@/api/modules/mall-order'
import { neighborPageApi } from '@/api/modules/neighbor'
import { newsArticleApi } from '@/api/modules/news'
import { referralCommissionApi } from '@/api/modules/referral-commission'
import { repairPageApi } from '@/api/modules/repair'
import { communityApi } from '@/api/modules/community-base'
import { updateUserWalletAmountApi, userWalletApi } from '@/api/modules/user-wallet'
import { userWalletTransactionApi } from '@/api/modules/user-wallet-transaction'
import { pointsAdjustApi, pointsLogPageApi } from '@/api/modules/points'
import { volunteerActivityApi, volunteerApplyPageApi } from '@/api/modules/volunteer'
import {
  enumLabel,
  ACTIVITY_STATUS_OPTIONS,
  FAVORITE_TYPE_OPTIONS,
  JOB_APPLY_STATUS_OPTIONS,
  JOB_STATUS_OPTIONS,
  NEIGHBOR_POST_TYPE_OPTIONS,
  NEWS_STATUS_OPTIONS,
  ORDER_TYPE_OPTIONS,
  PAY_METHOD_OPTIONS,
  PLATFORM_OPTIONS,
  REFERRAL_COMMISSION_TYPE_OPTIONS,
  REPAIR_TYPE_OPTIONS,
  WALLET_DIRECTION_OPTIONS,
  WALLET_TX_STATUS_OPTIONS,
  WALLET_TX_TYPE_OPTIONS,
} from '@/constants/labels'
import { confirmAction, showError, showSuccess } from '@/utils/modal'

const route = useRoute()
const router = useRouter()

const REALNAME_STATUS_MAP = {
  0: '未认证',
  1: '待审核',
  2: '已通过',
  3: '已驳回',
}

const ORDER_STATUS_MAP = {
  0: '已取消',
  1: '待付款',
  2: '待发货',
  3: '待收货',
  4: '已完成',
  5: '待使用',
}

const CONSULT_STATUS_MAP = {
  1: '分析中',
  2: '已诊断',
  3: '已预约',
  4: '已完成',
}

const REPAIR_STATUS_MAP = {
  1: '待处理',
  2: '处理中',
  3: '已完成',
}

const SEX_MAP = { 1: '男', 2: '女' }

const NEIGHBOR_AUDIT_MAP = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const VOLUNTEER_STATUS_MAP = { 1: '报名中', 2: '已满', 3: '已结束' }

const platformSelectOptions = PLATFORM_OPTIONS.filter(
  (o, i, arr) => arr.findIndex((x) => String(x.value) === String(o.value)) === i,
)

function paymentTitleText(row) {
  const raw = row?.title
  if (!raw) return '-'
  let text = String(raw)
  const typeCn = enumLabel(ORDER_TYPE_OPTIONS, row.orderType, '')
  if (typeCn) {
    text = text.replace(/订单支付\s*[·.．]\s*\S+/g, `订单支付 · ${typeCn}`)
  }
  text = text
    .replace(/\brefund_only\b/gi, '仅退款')
    .replace(/\brefund_return\b/gi, '退货退款')
  for (const opt of ORDER_TYPE_OPTIONS) {
    text = text.replace(new RegExp(`\\b${opt.value}\\b`, 'gi'), opt.label)
  }
  return text
}

const userId = computed(() => Number(route.params.userId))
const loading = ref(false)
const detail = ref(null)
const activeTab = ref('profile')
const isStaff = computed(() => !!(detail.value?.isServiceStaff))

const editVisible = ref(false)
const editLoading = ref(false)
const walletDialogVisible = ref(false)
const walletDialogLoading = ref(false)
const walletForm = reactive({
  operator: 'incr',
  amount: null,
})
const pointsDialogVisible = ref(false)
const pointsDialogLoading = ref(false)
const pointsForm = reactive({
  operator: 'incr',
  points: null,
  remark: '',
})
const chatVisible = ref(false)
const chatLoading = ref(false)
const chatList = ref([])
const chatTitle = ref('医患聊天记录')
const editForm = reactive({
  userName: '',
  phone: '',
  sex: null,
  age: null,
  avatar: '',
  status: 1,
  invitationCode: '',
  inviterCode: '',
  zhiRate: null,
  feiRate: null,
  inviteMoney: null,
  platform: '',
  isDoctor: 0,
  isServiceStaff: 0,
  communityId: null,
  staffCommunityId: null,
})

const communityOptions = ref([])
const tabState = reactive({
  orders: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  favorites: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  address: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  appointments: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  volunteer: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  repair: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  jobs: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  activities: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  team: {
    loading: false,
    summary: null,
    list: [],
    total: 0,
    page: 1,
    limit: 10,
    level: 1,
    loaded: false,
  },
  earnings: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  wallet: {
    loading: false,
    balance: 0,
    list: [],
    total: 0,
    page: 1,
    limit: 10,
    loaded: false,
  },
  points: {
    loading: false,
    balance: 0,
    list: [],
    total: 0,
    page: 1,
    limit: 10,
    loaded: false,
  },
  payments: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  neighbor: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  staffJobs: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  staffActivities: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  staffVolunteers: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
  staffNews: { loading: false, list: [], total: 0, page: 1, limit: 10, loaded: false },
})

function realnameTagType(status) {
  if (status === 2) return 'success'
  if (status === 3) return 'danger'
  if (status === 1) return 'warning'
  return 'info'
}

function display(v) {
  return v === null || v === undefined || v === '' ? '-' : v
}

async function loadDetail() {
  if (!userId.value) return
  loading.value = true
  try {
    detail.value = await getAppUserInfo(userId.value)
  } catch (error) {
    showError(error?.msg || error?.message || '加载用户详情失败')
    detail.value = null
  } finally {
    loading.value = false
  }
}

function openEdit() {
  const d = detail.value || {}
  Object.assign(editForm, {
    userName: d.userName || '',
    phone: d.phone || '',
    sex: d.sex ?? null,
    age: d.age ?? null,
    avatar: d.avatar || '',
    status: d.status ?? 1,
    invitationCode: d.invitationCode || '',
    inviterCode: d.inviterCode || '',
    zhiRate: d.zhiRate ?? null,
    feiRate: d.feiRate ?? null,
    inviteMoney: d.inviteMoney ?? null,
    platform: d.platform || '',
    isDoctor: d.isDoctor ? 1 : 0,
    isServiceStaff: d.isServiceStaff ? 1 : 0,
    communityId: d.communityId || null,
    staffCommunityId: d.staffCommunityId || null,
  })
  editVisible.value = true
}

async function submitEdit() {
  editLoading.value = true
  try {
    await updateAppUserApi({
      userId: userId.value,
      userName: editForm.userName,
      phone: editForm.phone,
      sex: editForm.sex,
      age: editForm.age,
      avatar: editForm.avatar,
      status: editForm.status,
      invitationCode: editForm.invitationCode || null,
      inviterCode: editForm.inviterCode || null,
      zhiRate: editForm.zhiRate,
      feiRate: editForm.feiRate,
      inviteMoney: editForm.inviteMoney,
      platform: editForm.platform || null,
      isDoctor: editForm.isDoctor ? 1 : 0,
      isServiceStaff: editForm.isServiceStaff ? 1 : 0,
      communityId: editForm.communityId || null,
      staffCommunityId: editForm.isServiceStaff ? (editForm.staffCommunityId || null) : null,
    })
    showSuccess(editForm.isDoctor ? '已保存（医生档案已自动绑定/新建）' : '已保存')
    editVisible.value = false
    await loadDetail()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    editLoading.value = false
  }
}

async function handleDelete() {
  const d = detail.value
  if (!d) return
  await confirmAction(`确认删除用户「${d.userName || d.phone}」吗？`)
  await deleteAppUserApi({ userId: d.userId })
  showSuccess('用户已删除')
  router.push('/users')
}

async function loadTab(name, force = false) {
  const state = tabState[name]
  if (!state || (!force && state.loaded) || !detail.value) return
  state.loading = true
  try {
    const phone = detail.value.phone
    const uid = detail.value.userId
    if (name === 'orders') {
      const data = await orderPageApi({ page: state.page, limit: state.limit, userPhone: phone })
      state.list = data.list
      state.total = data.total
    } else if (name === 'favorites') {
      const data = await userFavoritesPageApi({ page: state.page, limit: state.limit, userId: uid })
      state.list = data.list
      state.total = data.total
    } else if (name === 'address') {
      const data = await userAddressPageApi({ page: state.page, limit: state.limit, userId: uid })
      state.list = data.list
      state.total = data.total
    } else if (name === 'appointments') {
      const data = await consultationRecordPageApi({
        page: state.page,
        limit: state.limit,
        userPhone: phone,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'volunteer') {
      const data = await volunteerApplyPageApi({
        page: state.page,
        limit: state.limit,
        userPhone: phone,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'repair') {
      const data = await repairPageApi({ page: state.page, limit: state.limit, userPhone: phone })
      state.list = data.list
      state.total = data.total
    } else if (name === 'jobs') {
      const data = await jobApplicationPageApi({
        page: state.page,
        limit: state.limit,
        userPhone: phone,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'activities') {
      const data = await activityRegistrationsApi({
        page: state.page,
        limit: state.limit,
        userPhone: phone,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'team') {
      state.summary = await userTeamSummaryApi(uid)
      const data = await userTeamMembersApi({
        userId: uid,
        level: state.level,
        page: state.page,
        limit: state.limit,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'earnings') {
      const data = await referralCommissionApi.page({
        page: state.page,
        limit: state.limit,
        userId: uid,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'wallet') {
      const walletPage = await userWalletApi.page({ page: 1, limit: 1, userId: uid })
      state.balance = Number(walletPage.list?.[0]?.amount ?? 0)
      const data = await userWalletTransactionApi.page({
        page: state.page,
        limit: state.limit,
        userId: uid,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'points') {
      state.balance = Number(detail.value?.points ?? 0)
      const data = await pointsLogPageApi({
        page: state.page,
        limit: state.limit,
        userId: uid,
      })
      state.list = data.list
      state.total = data.total
      if (data.list?.length && data.list[0].balanceAfter != null && state.page === 1) {
        state.balance = Number(data.list[0].balanceAfter)
      }
    } else if (name === 'payments') {
      const data = await userPaymentPageApi({
        page: state.page,
        limit: state.limit,
        userId: uid,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'neighbor') {
      const data = await neighborPageApi({ page: state.page, limit: state.limit, userId: uid })
      state.list = data.list
      state.total = data.total
    } else if (name === 'staffJobs') {
      const data = await jobPostingApi.page({
        page: state.page,
        limit: state.limit,
        publisherUserId: uid,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'staffActivities') {
      const data = await activityApi.page({
        page: state.page,
        limit: state.limit,
        publisherUserId: uid,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'staffVolunteers') {
      const data = await volunteerActivityApi.page({
        page: state.page,
        limit: state.limit,
        publisherUserId: uid,
      })
      state.list = data.list
      state.total = data.total
    } else if (name === 'staffNews') {
      const data = await newsArticleApi.page({
        page: state.page,
        limit: state.limit,
        publisherUserId: uid,
      })
      state.list = data.list
      state.total = data.total
    }
    state.loaded = true
  } catch (error) {
    showError(error?.msg || error?.message || '加载失败')
  } finally {
    state.loading = false
  }
}

function onTabChange(name) {
  if (name !== 'profile') {
    loadTab(name)
  }
}

function changePage(name, page) {
  tabState[name].page = page
  tabState[name].loaded = false
  loadTab(name, true)
}

function changeSize(name, size) {
  tabState[name].limit = size
  tabState[name].page = 1
  tabState[name].loaded = false
  loadTab(name, true)
}

function changeTeamLevel(level) {
  tabState.team.level = level
  tabState.team.page = 1
  tabState.team.loaded = false
  loadTab('team', true)
}

function openWalletAdjust() {
  Object.assign(walletForm, { operator: 'incr', amount: null })
  walletDialogVisible.value = true
}

async function submitWalletAdjust() {
  const amount = Number(walletForm.amount)
  if (!amount || amount <= 0) {
    showError('请输入大于 0 的金额')
    return
  }
  walletDialogLoading.value = true
  try {
    await updateUserWalletAmountApi({
      userId: userId.value,
      operator: walletForm.operator,
      amount,
    })
    showSuccess(walletForm.operator === 'incr' ? '已增加余额' : '已扣除余额')
    walletDialogVisible.value = false
    tabState.wallet.loaded = false
    await loadTab('wallet', true)
  } catch (error) {
    showError(error?.msg || error?.message || '调额失败')
  } finally {
    walletDialogLoading.value = false
  }
}

function openPointsAdjust() {
  Object.assign(pointsForm, { operator: 'incr', points: null, remark: '' })
  pointsDialogVisible.value = true
}

async function submitPointsAdjust() {
  const points = Number(pointsForm.points)
  if (!points || points <= 0 || !Number.isInteger(points)) {
    showError('请输入大于 0 的整数积分')
    return
  }
  pointsDialogLoading.value = true
  try {
    await pointsAdjustApi({
      userId: userId.value,
      operator: pointsForm.operator,
      points,
      remark: pointsForm.remark || undefined,
    })
    showSuccess(pointsForm.operator === 'incr' ? '已增加积分' : '已扣除积分')
    pointsDialogVisible.value = false
    await loadDetail()
    tabState.points.loaded = false
    await loadTab('points', true)
  } catch (error) {
    showError(error?.msg || error?.message || '调整积分失败')
  } finally {
    pointsDialogLoading.value = false
  }
}

async function openConsultChat(row) {
  chatTitle.value = `医患聊天 · ${row.consultCode || row.id}`
  chatVisible.value = true
  chatLoading.value = true
  chatList.value = []
  try {
    const list = await consultationChatListApi(row.id)
    const rows = Array.isArray(list) ? list : []
    chatList.value = rows.map((msg) => ({
      ...msg,
      media: parseChatMedia(msg),
    }))
  } catch (error) {
    showError(error?.msg || error?.message || '加载聊天记录失败')
    chatVisible.value = false
  } finally {
    chatLoading.value = false
  }
}

/** 解析图片 URL / 音视频 JSON，与移动端一致 */
function parseChatMedia(msg) {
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

function formatChatDuration(sec) {
  const n = Math.max(0, Math.round(Number(sec) || 0))
  if (n < 60) return `${n}"`
  const m = Math.floor(n / 60)
  const s = n % 60
  return `${m}'${String(s).padStart(2, '0')}"`
}

watch(
  () => route.params.userId,
  () => {
    activeTab.value = 'profile'
    Object.keys(tabState).forEach((key) => {
      tabState[key].loaded = false
      tabState[key].page = 1
      tabState[key].list = []
      tabState[key].total = 0
    })
    loadDetail()
  },
)

async function loadCommunities() {
  try {
    const data = await communityApi.page({ page: 1, limit: 500 })
    communityOptions.value = data.list || []
  } catch (_) {
    communityOptions.value = []
  }
}

onMounted(() => {
  loadCommunities()
  loadDetail()
})
</script>

<template>
  <el-card v-loading="loading" shadow="never" class="page-card detail-page">
    <template v-if="detail">
      <div class="detail-header">
        <div class="detail-header__left">
          <el-avatar :size="64" :src="detail.avatar || undefined">
            {{ (detail.userName || detail.phone || '?').slice(0, 1) }}
          </el-avatar>
          <div class="detail-header__meta">
            <div class="detail-header__name">
              <span>{{ detail.userName || '未命名用户' }}</span>
              <el-tag size="small" :type="detail.status === 1 ? 'success' : 'danger'">
                {{ detail.status === 1 ? '正常' : '禁用' }}
              </el-tag>
              <el-tag v-if="detail.isDoctor" size="small" type="success">医生</el-tag>
              <el-tag v-if="detail.isServiceStaff" size="small" type="warning">员工</el-tag>
            </div>
            <div class="detail-header__sub">
              {{ detail.phone || '-' }}
            </div>
          </div>
        </div>
        <div class="detail-header__actions">
          <el-button @click="router.push('/users')">返回列表</el-button>
          <el-button type="primary" @click="openEdit">修改资料</el-button>
          <el-button type="danger" @click="handleDelete">删除用户</el-button>
        </div>
      </div>

      <el-tabs v-model="activeTab" class="detail-tabs" @tab-change="onTabChange">
        <el-tab-pane label="用户详情" name="profile">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="邀请人邀请码">
              <span>{{ display(detail.inviterCode) }}</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="邀请码">
              <span>{{ display(detail.invitationCode) }}</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="来源平台">
              <span>{{ enumLabel(PLATFORM_OPTIONS, detail.platform, display(detail.platform)) }}</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ display(detail.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="最近更新">{{ display(detail.updateTime) }}</el-descriptions-item>
            <el-descriptions-item label="昵称">
              <span>{{ display(detail.userName) }}</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="性别">
              <span>{{ SEX_MAP[detail.sex] || '-' }}</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="年龄">
              <span>{{ display(detail.age) }}</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="头像">
              <el-avatar v-if="detail.avatar" :size="40" :src="detail.avatar" />
              <span v-else>-</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="用户状态">
              <span>{{ detail.status === 1 ? '正常' : detail.status === 2 ? '禁用' : '-' }}</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="实名状态">
              <el-tag :type="realnameTagType(detail.realnameStatus)" size="small">
                {{ detail.realnameStatusText || REALNAME_STATUS_MAP[detail.realnameStatus] || '-' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="生活社区">{{ display(detail.communityName) }}</el-descriptions-item>
            <el-descriptions-item label="工作社区">{{ display(detail.staffCommunityName) }}</el-descriptions-item>
            <el-descriptions-item label="绑定医生">{{ display(detail.doctorName) }}</el-descriptions-item>
            <el-descriptions-item label="二级邀请码">{{ display(detail.superiorInvitationCode) }}</el-descriptions-item>
            <el-descriptions-item label="一级分佣">
              <span>{{ display(detail.zhiRate) }}</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="二级分佣">
              <span>{{ display(detail.feiRate) }}</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="分销收益">
              <span>{{ display(detail.inviteMoney) }}</span>
              <el-button link type="primary" @click="openEdit">修改</el-button>
            </el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <el-tab-pane label="我的订单" name="orders" lazy>
          <el-table v-loading="tabState.orders.loading" :data="tabState.orders.list" border empty-text="暂无订单">
            <el-table-column prop="orderNo" label="订单号" min-width="160" />
            <el-table-column label="类型" width="110">
              <template #default="{ row }">{{ enumLabel(ORDER_TYPE_OPTIONS, row.orderType) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">{{ ORDER_STATUS_MAP[row.status] ?? row.status ?? '-' }}</template>
            </el-table-column>
            <el-table-column prop="payAmount" label="实付" width="100" />
            <el-table-column prop="createTime" label="下单时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.orders.page"
            :page-size="tabState.orders.limit"
            :total="tabState.orders.total"
            @update:current-page="changePage('orders', $event)"
            @update:page-size="changeSize('orders', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="支付明细" name="payments" lazy>
          <el-table
            v-loading="tabState.payments.loading"
            :data="tabState.payments.list"
            border
            empty-text="暂无支付/退款记录"
          >
            <el-table-column label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="row.itemType === 'refund' ? 'danger' : 'success'" size="small">
                  {{ row.itemTypeName || (row.itemType === 'refund' ? '退款' : '支付成功') }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="orderNo" label="订单号" min-width="160" />
            <el-table-column prop="aftersaleNo" label="售后单号" min-width="140" />
            <el-table-column label="业务" width="110">
              <template #default="{ row }">{{ enumLabel(ORDER_TYPE_OPTIONS, row.orderType) }}</template>
            </el-table-column>
            <el-table-column label="支付方式" width="110">
              <template #default="{ row }">{{ enumLabel(PAY_METHOD_OPTIONS, row.payMethod) }}</template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" width="100" />
            <el-table-column prop="statusName" label="状态" width="100" />
            <el-table-column prop="title" label="说明" min-width="160" show-overflow-tooltip>
              <template #default="{ row }">{{ paymentTitleText(row) }}</template>
            </el-table-column>
            <el-table-column prop="payTradeNo" label="支付流水号" min-width="160" show-overflow-tooltip />
            <el-table-column prop="occurTime" label="时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.payments.page"
            :page-size="tabState.payments.limit"
            :total="tabState.payments.total"
            @update:current-page="changePage('payments', $event)"
            @update:page-size="changeSize('payments', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="我的收藏" name="favorites" lazy>
          <el-table v-loading="tabState.favorites.loading" :data="tabState.favorites.list" border empty-text="暂无收藏">
            <el-table-column label="类型" width="120">
              <template #default="{ row }">{{ enumLabel(FAVORITE_TYPE_OPTIONS, row.targetType) }}</template>
            </el-table-column>
            <el-table-column prop="targetTitle" label="标题" min-width="180" />
            <el-table-column prop="createTime" label="收藏时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.favorites.page"
            :page-size="tabState.favorites.limit"
            :total="tabState.favorites.total"
            @update:current-page="changePage('favorites', $event)"
            @update:page-size="changeSize('favorites', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="收货地址" name="address" lazy>
          <el-table v-loading="tabState.address.loading" :data="tabState.address.list" border empty-text="暂无地址">
            <el-table-column prop="receiverName" label="收货人" width="100" />
            <el-table-column prop="receiverPhone" label="手机号" width="130" />
            <el-table-column label="地址" min-width="240">
              <template #default="{ row }">
                {{ [row.province, row.city, row.district, row.detailAddress].filter(Boolean).join(' ') || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="默认" width="80">
              <template #default="{ row }">{{ row.isDefault === 1 ? '是' : '否' }}</template>
            </el-table-column>
          </el-table>
          <BasePagination
            :current-page="tabState.address.page"
            :page-size="tabState.address.limit"
            :total="tabState.address.total"
            @update:current-page="changePage('address', $event)"
            @update:page-size="changeSize('address', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="我的预约" name="appointments" lazy>
          <el-alert
            type="info"
            :closable="false"
            show-icon
            class="tab-tip"
            title="医患聊天也可在：健康管理 → 问诊记录 → 聊天。"
          />
          <el-table
            v-loading="tabState.appointments.loading"
            :data="tabState.appointments.list"
            border
            empty-text="暂无预约/问诊"
          >
            <el-table-column prop="bookDoctorName" label="医生" width="120" />
            <el-table-column prop="bookSlotLabel" label="预约时段" min-width="140" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">{{ CONSULT_STATUS_MAP[row.status] ?? row.status ?? '-' }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" min-width="170" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openConsultChat(row)">聊天</el-button>
              </template>
            </el-table-column>
          </el-table>
          <BasePagination
            :current-page="tabState.appointments.page"
            :page-size="tabState.appointments.limit"
            :total="tabState.appointments.total"
            @update:current-page="changePage('appointments', $event)"
            @update:page-size="changeSize('appointments', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="我的志愿" name="volunteer" lazy>
          <el-table v-loading="tabState.volunteer.loading" :data="tabState.volunteer.list" border empty-text="暂无志愿报名">
            <el-table-column prop="activityTitle" label="活动标题" min-width="160" />
            <el-table-column label="签到" width="90">
              <template #default="{ row }">{{ row.checkinStatus === 1 ? '已签到' : '未签到' }}</template>
            </el-table-column>
            <el-table-column prop="applyTime" label="报名时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.volunteer.page"
            :page-size="tabState.volunteer.limit"
            :total="tabState.volunteer.total"
            @update:current-page="changePage('volunteer', $event)"
            @update:page-size="changeSize('volunteer', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="我的报修" name="repair" lazy>
          <el-table v-loading="tabState.repair.loading" :data="tabState.repair.list" border empty-text="暂无报修">
            <el-table-column prop="orderNo" label="报修单号" min-width="140" />
            <el-table-column label="类型" width="120">
              <template #default="{ row }">{{ enumLabel(REPAIR_TYPE_OPTIONS, row.repairType) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">{{ REPAIR_STATUS_MAP[row.status] ?? row.status ?? '-' }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="提交时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.repair.page"
            :page-size="tabState.repair.limit"
            :total="tabState.repair.total"
            @update:current-page="changePage('repair', $event)"
            @update:page-size="changeSize('repair', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="我的投递" name="jobs" lazy>
          <el-table v-loading="tabState.jobs.loading" :data="tabState.jobs.list" border empty-text="暂无投递">
            <el-table-column prop="jobTitle" label="岗位名称" min-width="160" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">{{ enumLabel(JOB_APPLY_STATUS_OPTIONS, row.status) }}</template>
            </el-table-column>
            <el-table-column prop="applyTime" label="投递时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.jobs.page"
            :page-size="tabState.jobs.limit"
            :total="tabState.jobs.total"
            @update:current-page="changePage('jobs', $event)"
            @update:page-size="changeSize('jobs', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="我的活动" name="activities" lazy>
          <el-table
            v-loading="tabState.activities.loading"
            :data="tabState.activities.list"
            border
            empty-text="暂无活动报名"
          >
            <el-table-column prop="activityTitle" label="活动标题" min-width="160" />
            <el-table-column prop="registerTime" label="报名时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.activities.page"
            :page-size="tabState.activities.limit"
            :total="tabState.activities.total"
            @update:current-page="changePage('activities', $event)"
            @update:page-size="changeSize('activities', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="我的团队" name="team" lazy>
          <div v-if="tabState.team.summary" class="team-summary">
            <el-statistic title="邀请总数" :value="tabState.team.summary.inviteCount || 0" />
            <el-statistic title="一级" :value="tabState.team.summary.level1Count || 0" />
            <el-statistic title="二级" :value="tabState.team.summary.level2Count || 0" />
            <el-statistic title="累计收益" :value="Number(tabState.team.summary.totalEarnings || 0)" :precision="2" />
          </div>
          <el-radio-group :model-value="tabState.team.level" class="team-level" @change="changeTeamLevel">
            <el-radio-button :value="1">一级成员</el-radio-button>
            <el-radio-button :value="2">二级成员</el-radio-button>
          </el-radio-group>
          <el-table v-loading="tabState.team.loading" :data="tabState.team.list" border empty-text="暂无团队成员">
            <el-table-column prop="nickname" label="昵称" min-width="120" />
            <el-table-column prop="joinTime" label="加入时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.team.page"
            :page-size="tabState.team.limit"
            :total="tabState.team.total"
            @update:current-page="changePage('team', $event)"
            @update:page-size="changeSize('team', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="我的收益" name="earnings" lazy>
          <el-table v-loading="tabState.earnings.loading" :data="tabState.earnings.list" border empty-text="暂无收益记录">
            <el-table-column prop="title" label="说明" min-width="160" />
            <el-table-column prop="amount" label="金额" width="100" />
            <el-table-column label="层级" width="80">
              <template #default="{ row }">{{ row.level === 2 ? '二级' : row.level === 1 ? '一级' : '-' }}</template>
            </el-table-column>
            <el-table-column label="类型" width="110">
              <template #default="{ row }">
                {{ enumLabel(REFERRAL_COMMISSION_TYPE_OPTIONS, row.type) }}
              </template>
            </el-table-column>
            <el-table-column label="方向" width="80">
              <template #default="{ row }">
                {{ enumLabel(WALLET_DIRECTION_OPTIONS, row.direction) }}
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.earnings.page"
            :page-size="tabState.earnings.limit"
            :total="tabState.earnings.total"
            @update:current-page="changePage('earnings', $event)"
            @update:page-size="changeSize('earnings', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="我的钱包" name="wallet" lazy>
          <div class="wallet-bar">
            <el-statistic title="当前余额（元）" :value="Number(tabState.wallet.balance || 0)" :precision="2" />
            <el-space>
              <el-button type="primary" @click="openWalletAdjust">增加/扣除</el-button>
              <el-button @click="tabState.wallet.loaded = false; loadTab('wallet', true)">刷新</el-button>
            </el-space>
          </div>
          <el-table
            v-loading="tabState.wallet.loading"
            :data="tabState.wallet.list"
            border
            empty-text="暂无钱包流水"
          >
            <el-table-column prop="title" label="标题" min-width="140" />
            <el-table-column prop="amount" label="金额" width="100" />
            <el-table-column label="类型" width="100">
              <template #default="{ row }">
                {{ enumLabel(WALLET_TX_TYPE_OPTIONS, row.transactionType) }}
              </template>
            </el-table-column>
            <el-table-column label="方向" width="80">
              <template #default="{ row }">
                {{ enumLabel(WALLET_DIRECTION_OPTIONS, row.direction) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                {{ enumLabel(WALLET_TX_STATUS_OPTIONS, row.status) }}
              </template>
            </el-table-column>
            <el-table-column prop="description" label="说明" min-width="180" show-overflow-tooltip />
            <el-table-column prop="createTime" label="时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.wallet.page"
            :page-size="tabState.wallet.limit"
            :total="tabState.wallet.total"
            @update:current-page="changePage('wallet', $event)"
            @update:page-size="changeSize('wallet', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="邻里发布" name="neighbor" lazy>
          <el-table v-loading="tabState.neighbor.loading" :data="tabState.neighbor.list" border empty-text="暂无邻里发布">
            <el-table-column prop="title" label="标题" min-width="160" />
            <el-table-column label="类型" width="90">
              <template #default="{ row }">{{ enumLabel(NEIGHBOR_POST_TYPE_OPTIONS, row.postType) }}</template>
            </el-table-column>
            <el-table-column label="审核" width="90">
              <template #default="{ row }">{{ NEIGHBOR_AUDIT_MAP[row.auditStatus] ?? row.auditStatus ?? '-' }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="发布时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.neighbor.page"
            :page-size="tabState.neighbor.limit"
            :total="tabState.neighbor.total"
            @update:current-page="changePage('neighbor', $event)"
            @update:page-size="changeSize('neighbor', $event)"
          />
        </el-tab-pane>

        <el-tab-pane label="我的积分" name="points" lazy>
          <div class="wallet-bar">
            <el-statistic title="当前积分" :value="Number(tabState.points.balance || 0)" />
            <el-space>
              <el-button type="primary" @click="openPointsAdjust">增加/扣除</el-button>
              <el-button @click="tabState.points.loaded = false; loadTab('points', true)">刷新</el-button>
            </el-space>
          </div>
          <el-table
            v-loading="tabState.points.loading"
            :data="tabState.points.list"
            border
            empty-text="暂无积分明细"
          >
            <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />
            <el-table-column label="变化" width="100">
              <template #default="{ row }">
                <el-tag :type="row.direction === 1 ? 'success' : 'warning'" size="small">
                  {{ row.direction === 1 ? '增加' : row.direction === 2 ? '减少' : '-' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="变动积分" width="110">
              <template #default="{ row }">
                <span :style="{ color: row.direction === 1 ? 'var(--el-color-success)' : 'var(--el-color-warning)' }">
                  {{ row.direction === 1 ? '+' : '' }}{{ row.changePoints }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="balanceAfter" label="变动后余额" width="110" />
            <el-table-column label="来源" width="120">
              <template #default="{ row }">
                {{
                  ({
                    order_confirm: '确认收货',
                    order_refund: '售后退款',
                    volunteer_complete: '志愿完成',
                    exchange: '积分兑换',
                    admin_adjust: '后台调整',
                  })[row.sourceType] || row.sourceType || '-'
                }}
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
            <el-table-column prop="createTime" label="时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.points.page"
            :page-size="tabState.points.limit"
            :total="tabState.points.total"
            @update:current-page="changePage('points', $event)"
            @update:page-size="changeSize('points', $event)"
          />
        </el-tab-pane>

        <el-tab-pane v-if="isStaff" label="发布岗位" name="staffJobs" lazy>
          <el-table v-loading="tabState.staffJobs.loading" :data="tabState.staffJobs.list" border empty-text="暂无发布岗位">
            <el-table-column prop="title" label="岗位名称" min-width="160" />
            <el-table-column prop="companyName" label="公司" min-width="120" />
            <el-table-column label="招聘状态" width="100">
              <template #default="{ row }">{{ enumLabel(JOB_STATUS_OPTIONS, row.status) }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="发布时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.staffJobs.page"
            :page-size="tabState.staffJobs.limit"
            :total="tabState.staffJobs.total"
            @update:current-page="changePage('staffJobs', $event)"
            @update:page-size="changeSize('staffJobs', $event)"
          />
        </el-tab-pane>

        <el-tab-pane v-if="isStaff" label="发布活动" name="staffActivities" lazy>
          <el-table
            v-loading="tabState.staffActivities.loading"
            :data="tabState.staffActivities.list"
            border
            empty-text="暂无发布活动（仅记录迁移后新发布）"
          >
            <el-table-column prop="title" label="标题" min-width="160" />
            <el-table-column prop="activityType" label="类型" width="100" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">{{ enumLabel(ACTIVITY_STATUS_OPTIONS, row.status) }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.staffActivities.page"
            :page-size="tabState.staffActivities.limit"
            :total="tabState.staffActivities.total"
            @update:current-page="changePage('staffActivities', $event)"
            @update:page-size="changeSize('staffActivities', $event)"
          />
        </el-tab-pane>

        <el-tab-pane v-if="isStaff" label="发布志愿" name="staffVolunteers" lazy>
          <el-table
            v-loading="tabState.staffVolunteers.loading"
            :data="tabState.staffVolunteers.list"
            border
            empty-text="暂无发布志愿（仅记录迁移后新发布）"
          >
            <el-table-column prop="title" label="标题" min-width="160" />
            <el-table-column prop="location" label="地点" min-width="120" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">{{ VOLUNTEER_STATUS_MAP[row.status] ?? enumLabel(ACTIVITY_STATUS_OPTIONS, row.status) }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" min-width="170" />
          </el-table>
          <BasePagination
            :current-page="tabState.staffVolunteers.page"
            :page-size="tabState.staffVolunteers.limit"
            :total="tabState.staffVolunteers.total"
            @update:current-page="changePage('staffVolunteers', $event)"
            @update:page-size="changeSize('staffVolunteers', $event)"
          />
        </el-tab-pane>

        <el-tab-pane v-if="isStaff" label="发布资讯" name="staffNews" lazy>
          <el-table
            v-loading="tabState.staffNews.loading"
            :data="tabState.staffNews.list"
            border
            empty-text="暂无发布资讯（仅记录迁移后新发布）"
          >
            <el-table-column prop="title" label="标题" min-width="180" />
            <el-table-column prop="categoryName" label="分类" width="120" />
            <el-table-column prop="publishDate" label="发布日期" width="120" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">{{ enumLabel(NEWS_STATUS_OPTIONS, row.status) }}</template>
            </el-table-column>
          </el-table>
          <BasePagination
            :current-page="tabState.staffNews.page"
            :page-size="tabState.staffNews.limit"
            :total="tabState.staffNews.total"
            @update:current-page="changePage('staffNews', $event)"
            @update:page-size="changeSize('staffNews', $event)"
          />
        </el-tab-pane>
      </el-tabs>
    </template>
    <el-empty v-else-if="!loading" description="用户不存在或已删除" />

    <AppDialog v-model="editVisible" title="修改用户资料" :loading="editLoading" width="560px" @confirm="submitEdit">
      <el-form :model="editForm" label-width="110px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.userName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="editForm.sex" clearable placeholder="请选择" style="width: 100%">
            <el-option label="男" :value="1" />
            <el-option label="女" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="年龄">
          <el-input-number v-model="editForm.age" :min="0" :max="150" style="width: 100%" />
        </el-form-item>
        <el-form-item label="头像">
          <ImageUpload v-model="editForm.avatar" />
        </el-form-item>
        <el-form-item label="用户状态">
          <el-select v-model="editForm.status" style="width: 100%">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="履约角色">
          <el-checkbox :model-value="!!editForm.isDoctor" @change="(v) => (editForm.isDoctor = v ? 1 : 0)">医生</el-checkbox>
          <el-checkbox :model-value="!!editForm.isServiceStaff" @change="(v) => (editForm.isServiceStaff = v ? 1 : 0)">员工</el-checkbox>
        </el-form-item>
        <el-form-item label="生活社区">
          <el-select v-model="editForm.communityId" clearable filterable placeholder="居民浏览/切换社区" style="width: 100%">
            <el-option
              v-for="c in communityOptions"
              :key="c.id"
              :label="c.communityName"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="editForm.isServiceStaff" label="工作社区">
          <el-select v-model="editForm.staffCommunityId" clearable filterable placeholder="员工履约社区" style="width: 100%">
            <el-option
              v-for="c in communityOptions"
              :key="`staff-${c.id}`"
              :label="c.communityName"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="editForm.isDoctor" label="绑定医生">
          <div class="form-tip">保存后自动绑定：已有医生档案则绑定同一人，没有则按用户信息新建医生档案</div>
        </el-form-item>
        <el-form-item label="来源平台">
          <el-select v-model="editForm.platform" clearable filterable allow-create placeholder="请选择或输入" style="width: 100%">
            <el-option
              v-for="opt in platformSelectOptions"
              :key="String(opt.value)"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="邀请码">
          <el-input v-model="editForm.invitationCode" />
        </el-form-item>
        <el-form-item label="邀请人邀请码">
          <el-input v-model="editForm.inviterCode" />
        </el-form-item>
        <el-form-item label="一级分佣">
          <el-input-number v-model="editForm.zhiRate" :min="0" :max="1" :step="0.01" :precision="4" style="width: 100%" />
        </el-form-item>
        <el-form-item label="二级分佣">
          <el-input-number v-model="editForm.feiRate" :min="0" :max="1" :step="0.01" :precision="4" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分销收益">
          <el-input-number v-model="editForm.inviteMoney" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog
      v-model="walletDialogVisible"
      title="调整钱包余额"
      :loading="walletDialogLoading"
      width="420px"
      @confirm="submitWalletAdjust"
    >
      <el-form :model="walletForm" label-width="88px">
        <el-form-item label="操作">
          <el-radio-group v-model="walletForm.operator">
            <el-radio value="incr">增加</el-radio>
            <el-radio value="decr">扣除</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="walletForm.amount" :min="0.01" :precision="2" :step="1" style="width: 100%" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog
      v-model="pointsDialogVisible"
      title="调整用户积分"
      :loading="pointsDialogLoading"
      width="420px"
      @confirm="submitPointsAdjust"
    >
      <el-form :model="pointsForm" label-width="88px">
        <el-form-item label="操作">
          <el-radio-group v-model="pointsForm.operator">
            <el-radio value="incr">增加</el-radio>
            <el-radio value="decr">扣除</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="积分">
          <el-input-number v-model="pointsForm.points" :min="1" :step="1" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="pointsForm.remark" type="textarea" :rows="2" placeholder="选填，会写入积分明细" />
        </el-form-item>
      </el-form>
    </AppDialog>

    <AppDialog v-model="chatVisible" :title="chatTitle" :show-footer="false" width="720px">
      <div v-loading="chatLoading" class="chat-box">
        <el-empty v-if="!chatLoading && !chatList.length" description="暂无聊天记录" />
        <div v-for="(msg, idx) in chatList" :key="msg.chatCode || idx" class="chat-item">
          <div class="chat-item__meta">
            <span>{{ msg.senderName || '用户' }} → {{ msg.receiverName || '用户' }}</span>
            <span>{{ msg.createTime || '' }}</span>
          </div>
          <div class="chat-item__content">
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
              <span v-if="msg.media?.duration" class="muted"> {{ formatChatDuration(msg.media.duration) }}</span>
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
    </AppDialog>
  </el-card>
</template>

<style scoped>
.detail-page {
  min-height: 480px;
}
.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 8px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.detail-header__left {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}
.detail-header__name {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
}
.detail-header__sub {
  margin-top: 6px;
  color: #666;
  font-size: 13px;
}
.sep {
  margin: 0 8px;
  color: #ccc;
}
.detail-header__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.detail-tabs :deep(.el-descriptions__label) {
  width: 120px;
}
.detail-tabs :deep(.el-descriptions__content) {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.team-summary {
  display: flex;
  flex-wrap: wrap;
  gap: 28px;
  margin-bottom: 16px;
}
.team-level {
  margin-bottom: 12px;
}
.wallet-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.tab-tip {
  margin-bottom: 12px;
}
.chat-box {
  min-height: 200px;
  max-height: 480px;
  overflow: auto;
}
.chat-item {
  padding: 10px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.chat-item__meta {
  display: flex;
  justify-content: space-between;
  color: #999;
  font-size: 12px;
  margin-bottom: 4px;
}
.chat-item__content {
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.5;
}
.chat-image {
  max-width: 240px;
  max-height: 240px;
  border-radius: 6px;
}
.chat-audio,
.chat-video {
  max-width: 100%;
}
.chat-video {
  max-height: 280px;
}
.muted {
  color: #999;
}
.form-tip {
  font-size: 12px;
  color: #999;
  line-height: 1.5;
}
</style>

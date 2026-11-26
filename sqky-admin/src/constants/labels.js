/** 管理端列表枚举文案（面向运营人员） */

export function enumLabel(options, value, fallback = '-') {
  if (value === null || value === undefined || value === '') return fallback
  const hit = (options || []).find((item) => String(item.value) === String(value))
  return hit?.label ?? fallback
}

export const BANNER_JUMP_TYPE_OPTIONS = [
  { label: '外链', value: 1 },
  { label: '活动', value: 2 },
  { label: '商品', value: 3 },
  { label: '页面', value: 4 },
  { label: '资讯', value: 5 },
]

export const BANNER_STATE_OPTIONS = [
  { label: '启用', value: 1 },
  { label: '隐藏', value: 2 },
]

/** banner.state：1启用；2隐藏；历史脏数据 0 视为隐藏 */
export function normalizeBannerState(value) {
  const n = Number(value)
  if (n === 2 || n === 0) return 2
  return 1
}

export const ENABLE_STATUS_OPTIONS = [
  { label: '启用', value: 1 },
  { label: '停用', value: 2 },
]

export const PUBLISH_STATUS_OPTIONS = [
  { label: '已发布', value: 1 },
  { label: '草稿', value: 2 },
]

export const GROUP_BUY_TYPE_STR_OPTIONS = [
  { label: '拼团', value: 'group' },
  { label: '秒杀', value: 'seckill' },
]

export const USER_COUPON_STATUS_OPTIONS = [
  { label: '未使用', value: 1 },
  { label: '已使用', value: 2 },
  { label: '已过期', value: 3 },
]

export const SHELF_STATUS_OPTIONS = [
  { label: '上架', value: 1 },
  { label: '下架', value: 0 },
]

export const SHELF_STATUS_12_OPTIONS = [
  { label: '上架', value: 1 },
  { label: '下架', value: 2 },
]

export const YES_NO_OPTIONS = [
  { label: '是', value: 1 },
  { label: '否', value: 0 },
]

export const PAY_ACCOUNT_TYPE_OPTIONS = [
  { label: '微信', value: 1 },
  { label: '支付宝', value: 2 },
]

export const WITHDRAW_STATUS_OPTIONS = [
  { label: '待处理', value: 1 },
  { label: '提现成功', value: 2 },
  { label: '已拒绝', value: 3 },
]

export const WALLET_DIRECTION_OPTIONS = [
  { label: '收入', value: 1 },
  { label: '支出', value: 2 },
]

export const WALLET_TX_STATUS_OPTIONS = [
  { label: '待处理', value: 1 },
  { label: '已完成', value: 2 },
  { label: '已取消', value: 3 },
]

export const WALLET_TX_TYPE_OPTIONS = [
  { label: '余额变动', value: 1 },
  { label: '充值', value: 2 },
  { label: '消费', value: 3 },
  { label: '退款', value: 4 },
  { label: '提现', value: 5 },
]

export const REFERRAL_COMMISSION_TYPE_OPTIONS = [
  { label: '提现', value: 0 },
  { label: '订单佣金', value: 1 },
]

export const GROUP_BUY_TYPE_OPTIONS = [
  { label: '拼团', value: 1 },
  { label: '秒杀', value: 2 },
]

export const GROUP_BUY_STATUS_OPTIONS = [
  { label: '未开始', value: 0 },
  { label: '进行中', value: 1 },
  { label: '已结束', value: 2 },
  { label: '已下架', value: 3 },
]

export const COUPON_STATUS_OPTIONS = [
  { label: '未开始', value: 0 },
  { label: '进行中', value: 1 },
  { label: '已结束', value: 2 },
  { label: '已停用', value: 3 },
]

export const JOB_STATUS_OPTIONS = [
  { label: '招聘中', value: 1 },
  { label: '已停招', value: 2 },
]

export const JOB_APPLY_STATUS_OPTIONS = [
  { label: '已投递', value: 1 },
  { label: '已查看', value: 2 },
  { label: '不合适', value: 3 },
  { label: '已录用', value: 4 },
]

export const ACTIVITY_REG_STATUS_OPTIONS = [
  { label: '已报名', value: 1 },
  { label: '已取消', value: 2 },
  { label: '已签到', value: 3 },
]

export const GENDER_OPTIONS = [
  { label: '男', value: 1 },
  { label: '女', value: 2 },
  { label: '未知', value: 0 },
]

export const HEALTH_DATA_STATUS_OPTIONS = [
  { label: '正常', value: 1 },
  { label: '异常', value: 2 },
]

export const HEALTH_DATA_SOURCE_OPTIONS = [
  { label: '设备上报', value: 1 },
  { label: '手工录入', value: 2 },
  { label: '家属代录', value: 3 },
]

/** 健康指标类型兜底（优先读业务字典「健康指标类型」） */
export const HEALTH_METRIC_OPTIONS = [
  { label: '血压', value: 'blood_pressure' },
  { label: '心率', value: 'heart_rate' },
  { label: '血糖', value: 'blood_sugar' },
  { label: '睡眠', value: 'sleep' },
]

export const HEALTH_SOURCE_OPTIONS = [
  { label: '手动录入', value: 'manual' },
  { label: '设备上报', value: 'device' },
]

/** 食堂餐次 */
export const MEAL_TYPE_OPTIONS = [
  { label: '早餐', value: 'breakfast' },
  { label: '午餐', value: 'lunch' },
  { label: '晚餐', value: 'dinner' },
]

/** 菜品分类 */
export const DISH_CATEGORY_OPTIONS = [
  { label: '热菜', value: 'hot' },
  { label: '凉菜', value: 'cold' },
  { label: '主食', value: 'staple' },
  { label: '汤品', value: 'soup' },
]

export const SMS_BIZ_LABELS = {
  login: '登录验证码',
  register: '注册验证码',
  reset: '重置密码',
  bind: '绑定手机',
  realname: '实名认证',
}

export const RISK_LEVEL_OPTIONS = [
  { label: '低风险', value: 'low' },
  { label: '中风险', value: 'medium' },
  { label: '高风险', value: 'high' },
  { label: '低风险', value: 1 },
  { label: '中风险', value: 2 },
  { label: '高风险', value: 3 },
]

/** 订单业务类型 */
export const ORDER_TYPE_OPTIONS = [
  { label: '商城商品', value: 'product' },
  { label: '商城', value: 'mall' },
  { label: '食堂订餐', value: 'canteen' },
  { label: '上门服务', value: 'service' },
  { label: '拼团', value: 'groupbuy' },
  { label: '秒杀', value: 'seckill' },
  { label: '钱包充值', value: 'wallet' },
  { label: '会员', value: 'vip' },
  { label: '充值', value: 'recharge' },
  { label: '问诊', value: 'consultation' },
]

/** 支付方式 */
export const PAY_METHOD_OPTIONS = [
  { label: '模拟支付', value: 'mock' },
  { label: '微信支付', value: 'wxpay' },
  { label: '微信支付', value: 'wx' },
  { label: '微信支付', value: 'wechat' },
  { label: '支付宝', value: 'alipay' },
  { label: '支付宝', value: 'ali' },
  { label: '钱包余额', value: 'wallet' },
]

/** 注册来源平台 */
export const PLATFORM_OPTIONS = [
  { label: '手机网页', value: 'H5' },
  { label: '手机网页', value: 'h5' },
  { label: '微信小程序', value: 'mp' },
  { label: '微信小程序', value: 'mini' },
  { label: '微信小程序', value: 'miniprogram' },
  { label: '微信公众号', value: 'wechat' },
  { label: '安卓', value: 'android' },
  { label: '苹果', value: 'ios' },
  { label: '应用', value: 'app' },
  { label: '管理端', value: 'admin' },
]

/** 收藏目标类型 */
export const FAVORITE_TYPE_OPTIONS = [
  { label: '商品', value: 'product' },
  { label: '菜品', value: 'dish' },
  { label: '资讯', value: 'news' },
  { label: '活动', value: 'activity' },
  { label: '邻里', value: 'neighbor' },
  { label: '岗位', value: 'job' },
  { label: '服务', value: 'service' },
]

/** 报修类型（与 sys_dict repair_type / 小程序兜底一致） */
export const REPAIR_TYPE_OPTIONS = [
  { label: '水电', value: 'water_electric' },
  { label: '门窗', value: 'door_window' },
  { label: '电梯', value: 'elevator' },
  { label: '设施故障', value: 'facility' },
  { label: '环境卫生', value: 'sanitation' },
  { label: '噪音投诉', value: 'noise' },
  { label: '其他', value: 'other' },
]

/** 邻里帖子类型 */
export const NEIGHBOR_POST_TYPE_OPTIONS = [
  { label: '闲置', value: 'secondhand' },
  { label: '闲置', value: 'idle' },
  { label: '求助', value: 'help' },
  { label: '分享', value: 'rent' },
  { label: '分享', value: 'share' },
]

export const NEWS_STATUS_OPTIONS = [
  { label: '已发布', value: 1 },
  { label: '草稿', value: 2 },
  { label: '已下架', value: 3 },
]

export const ACTIVITY_STATUS_OPTIONS = [
  { label: '报名中', value: 1 },
  { label: '名额紧张', value: 2 },
  { label: '已结束', value: 3 },
]

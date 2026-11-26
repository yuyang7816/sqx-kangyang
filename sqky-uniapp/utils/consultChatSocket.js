import config from '@/common/config.js'

const listeners = new Set()
/** @type {UniApp.SocketTask | null} */
let socketTask = null
let connecting = false
/** @type {ReturnType<typeof setTimeout> | null} */
let reconnectTimer = null
/** @type {ReturnType<typeof setInterval> | null} */
let pingTimer = null
let manualClose = false

const RECONNECT_MS = 3000
const PING_MS = 30000

const buildWsUrl = () => {
  const token = uni.getStorageSync('token')
  if (!token) return ''
  const base = String(config.WSHOST1 || '').replace(/\/$/, '')
  return `${base}/ws?token=${encodeURIComponent(token)}`
}

const sendPing = () => {
  if (!socketTask) return
  socketTask.send({
    data: JSON.stringify({ messageType: 'ping', targetId: '0', content: 'ping' }),
    fail: () => {},
  })
}

const startPing = () => {
  stopPing()
  pingTimer = setInterval(sendPing, PING_MS)
}

const stopPing = () => {
  if (pingTimer) {
    clearInterval(pingTimer)
    pingTimer = null
  }
}

const scheduleReconnect = () => {
  if (manualClose || reconnectTimer) return
  reconnectTimer = setTimeout(() => {
    reconnectTimer = null
    connectConsultChatSocket()
  }, RECONNECT_MS)
}

export const connectConsultChatSocket = () => {
  const url = buildWsUrl()
  if (!url || connecting || socketTask) return
  connecting = true
  manualClose = false
  socketTask = uni.connectSocket({
    url,
    complete: () => {
      connecting = false
    },
  })

  socketTask.onOpen(() => {
    connecting = false
    startPing()
  })

  socketTask.onMessage((res) => {
    if (!res?.data || typeof res.data !== 'string') return
    try {
      const data = JSON.parse(res.data)
      if (data?.biz === 'consult_chat' || data?.biz === 'neighbor_chat') {
        listeners.forEach((fn) => fn(data))
      }
    } catch (e) {
      // 忽略 pong 等非 JSON 帧
    }
  })

  socketTask.onClose(() => {
    socketTask = null
    connecting = false
    stopPing()
    if (!manualClose) scheduleReconnect()
  })

  socketTask.onError(() => {
    socketTask = null
    connecting = false
    stopPing()
    if (!manualClose) scheduleReconnect()
  })
}

export const disconnectConsultChatSocket = () => {
  manualClose = true
  stopPing()
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
  if (socketTask) {
    socketTask.close({})
    socketTask = null
  }
  connecting = false
}

/** @param {(msg: { biz: string, consultId?: number, postCode?: string, peerUserId?: number, payload: object }) => void} handler */
export const subscribeConsultChat = (handler) => {
  const wrapped = (data) => {
    if (data?.biz === 'consult_chat') handler(data)
  }
  listeners.add(wrapped)
  connectConsultChatSocket()
  return () => {
    listeners.delete(wrapped)
    if (!listeners.size) disconnectConsultChatSocket()
  }
}

/** 邻里咨询实时消息 */
export const subscribeNeighborChat = (handler) => {
  const wrapped = (data) => {
    if (data?.biz === 'neighbor_chat') handler(data)
  }
  listeners.add(wrapped)
  connectConsultChatSocket()
  return () => {
    listeners.delete(wrapped)
    if (!listeners.size) disconnectConsultChatSocket()
  }
}

export const isConsultChatSocketConnected = () => !!socketTask

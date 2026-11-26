import config from '@/common/config.js'

// 登录 / 实名门禁（统一 Shell composable）
export { checkLoginGate as checkLogin, checkRealnameGate as checkRealname } from '@/composables/useShellGate.js'

// 实名状态工具
export { isRealnameVerified, isRealnamePending } from './user.js'

// 格式化时间戳
export const formatDate = (ts, fmt = 'YYYY-MM-DD HH:mm') => {
  if (!ts) return ''
  const d = new Date(typeof ts === 'number' && ts < 1e12 ? ts * 1000 : ts)
  const map = {
    YYYY: d.getFullYear(),
    MM: String(d.getMonth() + 1).padStart(2, '0'),
    DD: String(d.getDate()).padStart(2, '0'),
    HH: String(d.getHours()).padStart(2, '0'),
    mm: String(d.getMinutes()).padStart(2, '0'),
    ss: String(d.getSeconds()).padStart(2, '0'),
  }
  return fmt.replace(/YYYY|MM|DD|HH|mm|ss/g, k => map[k])
}

// 相对时间
export const relativeTime = (ts) => {
  if (ts == null || ts === '') return ''
  const now = Date.now()
  const t = typeof ts === 'number' && ts < 1e12 ? ts * 1000 : new Date(ts).getTime()
  if (Number.isNaN(t)) return ''
  const diff = now - t
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  if (diff < 2592000000) return Math.floor(diff / 86400000) + '天前'
  return formatDate(ts, 'MM-DD')
}

// 价格格式化
export const formatPrice = (v) => {
  if (v == null) return '0.00'
  return Number(v).toFixed(2)
}

// 手机号脱敏
export const maskPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// Toast封装
export const showToast = (title, icon = 'none', duration = 2000) => {
  uni.showToast({ title, icon, duration })
}

// 选择本地图片（不上传）
export const uploadImage = (count = 1) => {
  return new Promise((resolve, reject) => {
    uni.chooseImage({
      count,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => resolve(res.tempFilePaths),
      fail: reject
    })
  })
}

// 选择本地视频（不上传）
export const chooseLocalVideo = (maxDuration = 60) => {
  return new Promise((resolve, reject) => {
    uni.chooseVideo({
      sourceType: ['album', 'camera'],
      compressed: true,
      maxDuration,
      success: (res) => resolve(res),
      fail: reject
    })
  })
}

/**
 * 相册：从已有图库选图片/视频（可多选）
 * @returns {Promise<Array<{ path: string, fileType: 'image'|'video', duration: number, thumb: string }>>}
 */
export const chooseFromAlbum = (count = 9, maxDuration = 60) => {
  return new Promise((resolve, reject) => {
    const mapFiles = (tempFiles = []) =>
      (tempFiles || [])
        .map((f) => {
          const fileType =
            f.fileType === 'video' || /\.(mp4|mov|avi|m4v)$/i.test(f.tempFilePath || '')
              ? 'video'
              : 'image'
          return {
            path: f.tempFilePath,
            fileType,
            duration: Math.max(1, Math.round(Number(f.duration) || 1)),
            thumb: f.thumbTempFilePath || '',
          }
        })
        .filter((f) => !!f.path)

    if (typeof uni.chooseMedia === 'function') {
      uni.chooseMedia({
        count,
        mediaType: ['image', 'video'],
        sourceType: ['album'],
        maxDuration,
        sizeType: ['compressed'],
        success: (res) => resolve(mapFiles(res.tempFiles)),
        fail: reject,
      })
      return
    }

    uni.showActionSheet({
      itemList: ['选择图片', '选择视频'],
      success: async (sheet) => {
        try {
          if (sheet.tapIndex === 0) {
            const paths = await new Promise((res, rej) => {
              uni.chooseImage({
                count,
                sizeType: ['compressed'],
                sourceType: ['album'],
                success: (r) => res(r.tempFilePaths || []),
                fail: rej,
              })
            })
            resolve(paths.map((path) => ({ path, fileType: 'image', duration: 1, thumb: '' })))
          } else {
            const video = await new Promise((res, rej) => {
              uni.chooseVideo({
                sourceType: ['album'],
                compressed: true,
                maxDuration,
                success: res,
                fail: rej,
              })
            })
            resolve([
              {
                path: video.tempFilePath,
                fileType: 'video',
                duration: Math.max(1, Math.round(Number(video.duration) || 1)),
                thumb: video.thumbTempFilePath || '',
              },
            ])
          }
        } catch (e) {
          reject(e)
        }
      },
      fail: reject,
    })
  })
}

/**
 * 拍摄：现场拍照或录视频（不打开相册）
 * @param {'photo'|'video'} mode
 */
export const captureByCamera = (mode = 'photo', maxDuration = 60) => {
  return new Promise((resolve, reject) => {
    if (mode === 'video') {
      uni.chooseVideo({
        sourceType: ['camera'],
        compressed: true,
        maxDuration,
        success: (video) => {
          resolve([
            {
              path: video.tempFilePath,
              fileType: 'video',
              duration: Math.max(1, Math.round(Number(video.duration) || 1)),
              thumb: video.thumbTempFilePath || '',
            },
          ])
        },
        fail: reject,
      })
      return
    }

    // 拍照：优先 chooseMedia 仅相机+图片，否则 chooseImage
    if (typeof uni.chooseMedia === 'function') {
      uni.chooseMedia({
        count: 1,
        mediaType: ['image'],
        sourceType: ['camera'],
        sizeType: ['compressed'],
        success: (res) => {
          const f = (res.tempFiles || [])[0]
          if (!f?.tempFilePath) {
            resolve([])
            return
          }
          resolve([
            {
              path: f.tempFilePath,
              fileType: 'image',
              duration: 1,
              thumb: '',
            },
          ])
        },
        fail: reject,
      })
      return
    }

    uni.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['camera'],
      success: (r) => {
        const path = (r.tempFilePaths || [])[0]
        resolve(path ? [{ path, fileType: 'image', duration: 1, thumb: '' }] : [])
      },
      fail: reject,
    })
  })
}

/** @deprecated 使用 chooseFromAlbum / captureByCamera */
export const chooseChatMedia = (source = 'album', count = 9, maxDuration = 60) => {
  if (source === 'camera') return captureByCamera('photo', maxDuration)
  return chooseFromAlbum(count, maxDuration)
}

// 单张图片上传到服务器
export const uploadFileToServer = (filePath) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    uni.uploadFile({
      url: `${config.APIHOST}/file/upload`,
      filePath,
      name: 'file',
      header: token ? { token } : {},
      success: (res) => {
        try {
          const body = typeof res.data === 'string' ? JSON.parse(res.data) : res.data
          if (body.code === 0 && body.data?.path) {
            resolve(body.data.path)
          } else {
            reject(new Error(body.msg || '上传失败'))
          }
        } catch (e) {
          reject(e)
        }
      },
      fail: reject
    })
  })
}

// 选择图片并上传到服务器（失败时不回退本地路径，避免提交无效图片）
export const chooseAndUploadImages = async (count = 1) => {
  const paths = await uploadImage(count)
  uni.showLoading({ title: '上传中...', mask: true })
  const urls = []
  try {
    for (const p of paths) {
      urls.push(await uploadFileToServer(p))
    }
    return urls
  } catch (e) {
    showToast(e?.message || '图片上传失败，请重试')
    throw e
  } finally {
    uni.hideLoading()
  }
}

// 倒计时格式化 (秒 -> HH:mm:ss)
export const formatCountdown = (seconds) => {
  if (seconds <= 0) return '00:00:00'
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  return [h, m, s].map(v => String(v).padStart(2, '0')).join(':')
}

// 获取 / 应用当前字体倍率（实现见 fontScale.js）
export { getFontScale, getCssFontScale, applyFontScale } from './fontScale.js'

// 导航到登录并携带回跳地址
export const goLogin = () => {
  const pages = getCurrentPages()
  const cur = pages[pages.length - 1]
  const redirect = cur ? encodeURIComponent('/' + cur.route) : ''
  uni.navigateTo({ url: `/pages/auth/login?redirect=${redirect}` })
}

// 复制文本
export const copyText = (text) => {
  uni.setClipboardData({
    data: text,
    success: () => showToast('已复制')
  })
}

// 生成日期数组 (今天开始 n 天)
export const generateDates = (n = 7) => {
  const res = []
  for (let i = 0; i < n; i++) {
    const d = new Date()
    d.setDate(d.getDate() + i)
    const month = d.getMonth() + 1
    const day = d.getDate()
    const weekMap = ['日', '一', '二', '三', '四', '五', '六']
    res.push({
      date: `${d.getFullYear()}-${String(month).padStart(2,'0')}-${String(day).padStart(2,'0')}`,
      label: i === 0 ? '今天' : i === 1 ? '明天' : `${month}-${day}`,
      week: `周${weekMap[d.getDay()]}`,
    })
  }
  return res
}

export { getNavBarInfo, useNavBar } from './navBar.js'
export { previewImages } from './previewImage.js'

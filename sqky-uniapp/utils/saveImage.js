import { showToast } from '@/utils/index.js'

/**
 * 多端保存图片：小程序/App 写入相册；H5 触发浏览器下载
 * @param {string} filePath 临时路径或 dataURL
 * @param {{ fileName?: string }} [options]
 */
export function saveImageToAlbum(filePath, options = {}) {
  const name = options.fileName || `invite-poster-${Date.now()}.png`
  if (!filePath) {
    return Promise.reject(new Error('empty file'))
  }

  // #ifdef H5
  return new Promise((resolve, reject) => {
    try {
      const a = document.createElement('a')
      a.href = filePath
      a.download = name
      a.style.display = 'none'
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      resolve({ platform: 'h5' })
    } catch (e) {
      reject(e)
    }
  })
  // #endif

  // #ifndef H5
  return new Promise((resolve, reject) => {
    const doSave = () => {
      uni.saveImageToPhotosAlbum({
        filePath,
        success: () => resolve({ platform: 'native' }),
        fail: (err) => {
          const msg = String(err?.errMsg || err?.message || '')
          if (/auth deny|authorize|permission/i.test(msg)) {
            uni.showModal({
              title: '需要相册权限',
              content: '保存海报需要相册权限，请在设置中开启',
              confirmText: '去设置',
              success: (res) => {
                if (res.confirm) uni.openSetting({})
              },
            })
          }
          reject(err)
        },
      })
    }

    // #ifdef MP-WEIXIN
    uni.getSetting({
      success: (setting) => {
        if (setting.authSetting['scope.writePhotosAlbum'] === false) {
          uni.showModal({
            title: '需要相册权限',
            content: '保存海报需要相册权限，请在设置中开启',
            confirmText: '去设置',
            success: (res) => {
              if (res.confirm) uni.openSetting({})
              reject(new Error('no album permission'))
            },
          })
          return
        }
        if (setting.authSetting['scope.writePhotosAlbum']) {
          doSave()
          return
        }
        uni.authorize({
          scope: 'scope.writePhotosAlbum',
          success: doSave,
          fail: () => {
            uni.showModal({
              title: '需要相册权限',
              content: '保存海报需要相册权限，请在设置中开启',
              confirmText: '去设置',
              success: (res) => {
                if (res.confirm) uni.openSetting({})
              },
            })
            reject(new Error('authorize fail'))
          },
        })
      },
      fail: () => doSave(),
    })
    // #endif

    // #ifndef MP-WEIXIN
    doSave()
    // #endif
  })
  // #endif
}

export function toastSaveSuccess() {
  // #ifdef H5
  showToast('海报已开始下载', 'success')
  // #endif
  // #ifndef H5
  showToast('海报已保存到相册', 'success')
  // #endif
}

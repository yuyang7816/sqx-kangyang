import { get, post, postJson, postT, getT } from './httpRequest.js'

export default {
  install(app) {
    app.config.globalProperties.$http = {
      get: (url, data) => get(url, data),
      post: (url, data) => post(url, data),
      postJson: (url, data) => postJson(url, data),
    }
  }
}

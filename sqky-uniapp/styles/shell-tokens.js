/**
 * 社区康养 uniapp 壳层 Token（JS 侧，供 inline style / 图表色等使用）
 */
export const SHELL_TOKENS = {
  brand: '#1DB954',
  brandDark: '#17a648',
  brandLight: '#E8F9EF',
  orange: '#FF6B00',
  orangeLight: '#FFF3E8',
  purple: '#7C3AED',
  topBarTint: '#E2D6FE',
  danger: '#FF4444',
  bgPage: '#F5F7F9',
  bgCard: '#FFFFFF',
  textPrimary: '#222222',
  textBody: '#333333',
  textSecondary: '#999999',
  tabColor: '#999999',
  tabActive: '#1DB954',
  radiusLg: '20rpx',
  radiusXl: '24rpx',
}

/** u-tabs 等 uview 组件统一主色 props */
export const UVIEW_TAB_PROPS = {
  lineColor: SHELL_TOKENS.brand,
  activeStyle: `color:${SHELL_TOKENS.brand};font-weight:bold`,
  activeColor: SHELL_TOKENS.brand,
}

export default SHELL_TOKENS

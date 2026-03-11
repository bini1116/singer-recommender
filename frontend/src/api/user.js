import request from '@/utils/request'

/**
 * 保存用户偏好
 */
export function saveUserPreferences(data) {
  return request({
    url: '/user/preferences',
    method: 'post',
    data
  })
}

/**
 * 获取用户偏好
 */
export function getUserPreferences() {
  return request({
    url: '/user/preferences',
    method: 'get'
  })
}

/**
 * 检查用户是否已设置偏好
 */
export function checkPreferencesStatus() {
  return request({
    url: '/user/preferences/status',
    method: 'get'
  })
}

/**
 * 更新用户偏好
 */
export function updateUserPreferences(data) {
  return request({
    url: '/user/preferences',
    method: 'put',
    data
  })
}

/**
 * 更新用户资料
 */
export function updateUserProfile(data) {
  return request({
    url: '/user/profile',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 */
export function updateUserPassword(data) {
  return request({
    url: '/user/password',
    method: 'put',
    data
  })
}

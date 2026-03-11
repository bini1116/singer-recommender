import request from '@/utils/request'

/**
 * 收藏歌手
 */
export function addFavorite(singerId) {
  return request({
    url: `/favorites/${singerId}`,
    method: 'post'
  })
}

/**
 * 取消收藏
 */
export function removeFavorite(singerId) {
  return request({
    url: `/favorites/${singerId}`,
    method: 'delete'
  })
}

/**
 * 获取我的收藏列表
 */
export function getMyFavorites(params) {
  return request({
    url: '/favorites/my',
    method: 'get',
    params
  })
}

/**
 * 检查是否已收藏某个歌手
 */
export function checkFavoriteStatus(singerId) {
  return request({
    url: `/favorites/check/${singerId}`,
    method: 'get'
  })
}

/**
 * 获取收藏数量
 */
export function getFavoriteCount(singerId) {
  return request({
    url: `/favorites/count/${singerId}`,
    method: 'get'
  })
}

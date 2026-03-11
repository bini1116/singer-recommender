import request from '@/utils/request'

/**
 * 提交评价
 */
export function submitReview(data) {
  return request({
    url: '/reviews',
    method: 'post',
    data
  })
}

/**
 * 获取歌手的评价列表
 */
export function getSingerReviews(singerId, params) {
  return request({
    url: `/reviews/singer/${singerId}`,
    method: 'get',
    params
  })
}

/**
 * 获取我的评价列表
 */
export function getMyReviews(params) {
  return request({
    url: '/reviews/my',
    method: 'get',
    params
  })
}

/**
 * 检查是否已评价某个歌手
 */
export function checkReviewStatus(singerId) {
  return request({
    url: `/reviews/check/${singerId}`,
    method: 'get'
  })
}

/**
 * 获取我对某位歌手的评价
 */
export function getMySingerReview(singerId) {
  return request({
    url: `/reviews/singer/${singerId}/my`,
    method: 'get'
  })
}

/**
 * 更新评价
 */
export function updateReview(reviewId, data) {
  return request({
    url: `/reviews/${reviewId}`,
    method: 'put',
    data
  })
}

/**
 * 删除评价
 */
export function deleteReview(reviewId) {
  return request({
    url: `/reviews/${reviewId}`,
    method: 'delete'
  })
}

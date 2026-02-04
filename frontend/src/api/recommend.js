import request from '@/utils/request'

/**
 * 获取热门推荐
 */
export function getHotRecommend(params) {
  return request({
    url: '/recommend/hot',
    method: 'get',
    params
  })
}

/**
 * 获取个性化推荐
 */
export function getPersonalizedRecommend(params) {
  return request({
    url: '/recommend/personalized',
    method: 'get',
    params
  })
}

/**
 * 获取相似歌手推荐
 */
export function getSimilarSingers(singerId, params) {
  return request({
    url: `/recommend/similar/${singerId}`,
    method: 'get',
    params
  })
}

/**
 * 协同过滤推荐（基于用户相似度）
 */
export function getCollaborativeRecommend(params) {
  return request({
    url: '/recommend/collaborative',
    method: 'get',
    params
  })
}

/**
 * 基于内容的推荐（基于歌手特征）
 */
export function getContentBasedRecommend(params) {
  return request({
    url: '/recommend/content',
    method: 'get',
    params
  })
}

/**
 * 混合推荐算法
 */
export function getHybridRecommend(params) {
  return request({
    url: '/recommend/hybrid',
    method: 'get',
    params
  })
}


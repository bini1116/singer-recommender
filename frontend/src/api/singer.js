import request from '@/utils/request'

/**
 * 获取歌手列表
 */
export function getSingers(params) {
  return request({
    url: '/singers',
    method: 'get',
    params
  })
}

/**
 * 获取歌手详情
 */
export function getSingerDetail(id) {
  return request({
    url: `/singers/${id}`,
    method: 'get'
  })
}

/**
 * 添加歌手（管理员）
 */
export function addSinger(data) {
  return request({
    url: '/singers',
    method: 'post',
    data
  })
}

/**
 * 更新歌手（管理员）
 */
export function updateSinger(id, data) {
  return request({
    url: `/singers/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除歌手（管理员）
 */
export function deleteSinger(id) {
  return request({
    url: `/singers/${id}`,
    method: 'delete'
  })
}


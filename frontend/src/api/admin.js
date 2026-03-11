import request from '@/utils/request'

export function getAdminStatistics() {
  return request({
    url: '/admin/statistics',
    method: 'get'
  })
}

export function getAdminUsers(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

export function updateAdminUserStatus(id, data) {
  return request({
    url: `/admin/users/${id}/status`,
    method: 'put',
    data
  })
}

export function batchUpdateAdminUserStatus(data) {
  return request({
    url: '/admin/users/batch-status',
    method: 'put',
    data
  })
}

export function searchSingerSyncCandidates(params) {
  return request({
    url: '/admin/singer-sync/search',
    method: 'get',
    params
  })
}

export function previewSingerSync(data) {
  return request({
    url: '/admin/singer-sync/preview',
    method: 'post',
    data
  })
}

export function importSingerSync(data) {
  return request({
    url: '/admin/singer-sync/import',
    method: 'post',
    data
  })
}

export function importSingerSyncFile(data, mode = 'UPSERT') {
  return request({
    url: '/admin/singer-sync/import-file',
    method: 'post',
    params: { mode },
    data
  })
}

export function startSingerEnrichTask(limit = 300) {
  return request({
    url: '/admin/singer-sync/enrich-missing-works',
    method: 'post',
    params: { limit }
  })
}

export function getSingerEnrichTask(taskId) {
  return request({
    url: `/admin/singer-sync/enrich-missing-works/${taskId}`,
    method: 'get'
  })
}

export function previewAdminRecommendations(params) {
  return request({
    url: '/admin/recommendations/preview',
    method: 'get',
    params
  })
}

export function batchRefreshAdminRecommendations(data) {
  return request({
    url: '/admin/recommendations/batch-refresh',
    method: 'post',
    data
  })
}

export function getAdminRecommendConfig() {
  return request({
    url: '/admin/recommendations/config',
    method: 'get'
  })
}

export function updateAdminRecommendConfig(data) {
  return request({
    url: '/admin/recommendations/config',
    method: 'put',
    data
  })
}

export function getAdminRecommendLogs(params) {
  return request({
    url: '/admin/recommendations/logs',
    method: 'get',
    params
  })
}

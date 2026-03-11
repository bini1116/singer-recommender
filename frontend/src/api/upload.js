import request from '@/utils/request'

function createUploadData(file) {
  const formData = new FormData()
  formData.append('file', file)
  return formData
}

export function uploadAvatar(file) {
  return request({
    url: '/upload/avatar',
    method: 'post',
    data: createUploadData(file),
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function uploadSingerImage(file) {
  return request({
    url: '/upload/singer',
    method: 'post',
    data: createUploadData(file),
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

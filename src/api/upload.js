import api from './index'

export default {
  // 单文件上传
  uploadFile(formData) {
    return api({
      url: '/upload/',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  // 多文件上传
  uploadMultiFile(formData) {
    return api({
      url: '/upload/multi',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  // 更新文件
  updateFile(formData) {
    return api({
      url: '/upload/',
      method: 'put',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}
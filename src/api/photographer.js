import api from './index'

export default {
  addPhotographer(data) {
    return api({ url: '/photographer/add', method: 'post', data })
  },
  
  updatePhotographer(id, data) {
    return api({ url: `/photographer/${id}`, method: 'put', data })
  },

  deletePhotographer(id) {
    return api({ url: `/photographer/${id}`, method: 'delete' })
  },

  // 根据ID获取单个摄影师
  getPhotographerById(id) {
    return api({ url: `/photographer/${id}`, method: 'get' })
  },

  // 根据条件查询摄影师（姓名、手机号、认证状态）
  getPhotographerByConditions(params) {
    const apiParams = {}
    
    if (params.name !== undefined && params.name !== null && params.name !== '') {
      apiParams.name = params.name
    }
    if (params.phone !== undefined && params.phone !== null && params.phone !== '') {
      apiParams.phone = params.phone
    }
    if (params.certificationStatus !== undefined && params.certificationStatus !== null && params.certificationStatus !== '') {
      apiParams.certificationStatus = params.certificationStatus
    }
    
    return api({ 
      url: '/photographer/photographer', 
      method: 'get', 
      params: apiParams
    })
  },

  getPhotographersByPage(params) {
    return api({
      url: '/photographer',
      method: 'get',
      params: {
        pageNum: params.pageNum || 1,
        pageSize: params.pageSize || 10
      }
    })
  }
}
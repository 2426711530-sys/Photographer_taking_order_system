import api from './index'

export default {
  // 分页查询套餐信息
  getPackageList(params) {
    return api({
      url: '/package/page',
      method: 'get',
      params: {
        PageNum: params.pageNum || 1,
        PageSize: params.pageSize || 10
      }
    })
  },

  // 根据ID查询套餐详情
  getPackageById(id) {
    return api({
      url: `/package/${id}`,
      method: 'get'
    })
  },

  // 添加套餐
  addPackage(data) {
    return api({
      url: '/package/',
      method: 'post',
      data
    })
  },

  // 修改套餐信息
  updatePackage(data) {
    return api({
      url: '/package/',
      method: 'put',
      data
    })
  },

  // 删除套餐
  deletePackage(id) {
    return api({
      url: `/package/${id}`,
      method: 'delete'
    })
  }
}

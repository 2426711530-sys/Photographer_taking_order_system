import api from './index'

export default {
  // 分页查询分类信息
  getCategoryList(params) {
    return api({
      url: '/category/page',
      method: 'get',
      params: {
        pageNum: params.pageNum || 1,
        pageSize: params.pageSize || 10
      }
    })
  },

  // 获取所有分类列表（不分页）
  getAllCategories() {
    return api({
      url: '/category/',
      method: 'get'
    })
  },

  // 添加分类
  addCategory(data) {
    return api({
      url: '/category/',
      method: 'post',
      data
    })
  },

  // 修改分类信息
  updateCategory(data) {
    return api({
      url: '/category/',
      method: 'put',
      data
    })
  },

  // 删除分类
  deleteCategory(id) {
    return api({
      url: `/category/${id}`,
      method: 'delete'
    })
  }
}

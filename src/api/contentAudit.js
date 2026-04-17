import api from './index'

export default {
  // 分页查询待审核帖子列表
  getContentAuditList(params) {
    return api({
      url: '/contentAudit/list',
      method: 'get',
      params: {
        pageNum: params.pageNum || 1,
        pageSize: params.pageSize || 10,
        statusCode: params.statusCode || undefined
      }
    })
  },

  // 根据ID查询帖子详细内容
  getContentAuditById(id) {
    return api({
      url: `/contentAudit/${id}`,
      method: 'get'
    })
  },

  // 提交审核结果
  submitAuditResult(data) {
    return api({
      url: '/contentAudit/audit',
      method: 'post',
      data
    })
  }
}

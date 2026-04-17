import api from './index'

export default {
  // 分页查询所有订单
  getOrderList(params) {
    return api({
      url: '/order/list',
      method: 'get',
      params: {
        PageNum: params.pageNum || 1,
        PageSize: params.pageSize || 10,
        OrderNo: params.orderNo && params.orderNo.trim() !== '' ? params.orderNo.trim() : undefined,
        PackageTitle: params.packageTitle && params.packageTitle.trim() !== '' ? params.packageTitle.trim() : undefined,
        Status: (params.status !== '' && params.status !== null && params.status !== undefined) ? params.status : undefined
      }
    })
  },

  // 根据ID查询订单详情
  getOrderById(id) {
    return api({
      url: `/order/${id}`,
      method: 'get'
    })
  },

  // 修改订单状态
  updateOrderStatus(id, status) {
    return api({
      url: `/order/${id}/status/${status}`,
      method: 'put'
    })
  },

  // 审批退款(同意)
  approveRefund(id, amount, refundNo) {
    return api({
      url: `/order/${id}/refund/approve`,
      method: 'post',
      params: {
        amount,
        refundNo
      }
    })
  },

  // 审批退款(拒绝)
  rejectRefund(id, note) {
    return api({
      url: `/order/${id}/refund/reject`,
      method: 'post',
      params: {
        note
      }
    })
  }
}

// src/utils/apiHelper.js
export function handlePageResponse(response) {
  // 处理不同的分页数据结构
  if (response.hasOwnProperty('list')) {
    // 后端返回格式: {list: [...], total: 5, ...}
    return {
      rows: response.list,
      total: response.total
    }
  } else if (response.hasOwnProperty('rows')) {
    // 后端返回格式: {rows: [...], total: 5, ...}
    return {
      rows: response.rows,
      total: response.total
    }
  } else {
    // 其他格式
    return {
      rows: [],
      total: 0
    }
  }
}
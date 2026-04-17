import api from './index'

export function getOperationLocationList() {
  return api({
    url: '/operation-location/list',
    method: 'get'
  })
}

export function addOperationLocation(data) {
  return api({
    url: '/operation-location',
    method: 'post',
    data
  })
}

export function updateOperationLocation(data) {
  return api({
    url: '/operation-location',
    method: 'put',
    data
  })
}

export function updateOperationLocationStatus(id, status) {
  return api({
    url: `/operation-location/${id}/status`,
    method: 'put',
    params: { status }
  })
}

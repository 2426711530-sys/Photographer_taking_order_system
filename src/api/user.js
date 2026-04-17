import api from './index'

// 用户登录
export function login(data) {
  return api({
    url: '/admin/login',
    method: 'post',
    data
  })
}

// 用户注册
export function register(data) {
  return api({
    url: '/admin/register',
    method: 'post',
    data
  })
}

// 用户退出登录
export function logout() {
  return api({
    url: '/admin/logout',
    method: 'post'
  })
}

// 获取用户列表
export function getUserList(params) {
  return api({
    url: '/user/list',
    method: 'get',
    params
  })
}

// 获取单个用户
export function getUser(id) {
  return api({
    url: `/user/${id}`,
    method: 'get'
  })
}

// 添加用户
export function addUser(data) {
  return api({
    url: '/user/',
    method: 'post',
    data
  })
}

// 更新用户
export function updateUser(data) {
  return api({
    url: '/user/',
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id) {
  return api({
    url: `/user/${id}`,
    method: 'delete'
  })
}
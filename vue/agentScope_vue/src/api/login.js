import request from './request'

export const login = (data) => {
  return request({
    url: '/api/login',
    method: 'post',
    data
  })
}

export const register = (data) => {
  return request({
    url: '/api/register',
    method: 'post',
    data
  })
}

export const logout = () => {
  return request({
    url: '/api/logout',
    method: 'post'
  })
}

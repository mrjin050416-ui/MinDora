import request from './request'

export const listSessionKey = () => {
  return request({
    url: '/api/v1/listSessionKey',
    method: 'get'
  })
}

export const listDetail = (sessionId) => {
  return request({
    url: '/api/v1/listDetail',
    method: 'post',
    params: { sessionId }
  })
}

export const chat = (message, sessionId, agentId) => {
  return request({
    url: '/api/v1/chat',
    method: 'post',
    data: { message, sessionId, agentId }
  })
}

export const listAgents = (userId) => {
  return request({
    url: '/api/agengList',
    method: 'get',
    params: { userId }
  })
}

export const addAgent = (data) => {
  return request({
    url: '/api/add',
    method: 'post',
    data
  })
}

export const deleteAgent = (agentId) => {
  return request({
    url: '/api/delete',
    method: 'post',
    params: { agentId }
  })
}

export const deleteSession = (sessionId, userId) => {
  return request({
    url: '/api/v1/deleteSession',
    method: 'delete',
    params: { sessionId, userId }
  })
}

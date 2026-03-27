import request from '@/utils/request'

export function getEventList(params) {
  return request({
    url: '/events',
    method: 'get',
    params
  })
}

export function getEventById(id) {
  return request({
    url: `/events/${id}`,
    method: 'get'
  })
}

export function createEvent(data) {
  return request({
    url: '/events',
    method: 'post',
    data
  })
}

export function updateEvent(id, data) {
  return request({
    url: `/events/${id}`,
    method: 'put',
    data
  })
}

export function deleteEvent(id) {
  return request({
    url: `/events/${id}`,
    method: 'delete'
  })
}

export function getRecentEvents() {
  return request({
    url: '/events/recent',
    method: 'get'
  })
}

import request from '@/utils/request'

export function getEventList(params) {
  return request({
    url: '/events',
    method: 'get',
    params
  })
}

export function getEventDetail(id) {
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

export function getEventRegistrations(id, params) {
  return request({
    url: `/events/${id}/registrations`,
    method: 'get',
    params
  })
}

export function getEventStats(id) {
  return request({
    url: `/events/${id}/stats`,
    method: 'get'
  })
}

export function publishEvent(id) {
  return request({
    url: `/events/${id}/publish`,
    method: 'post'
  })
}

export function cancelEvent(id) {
  return request({
    url: `/events/${id}/cancel`,
    method: 'post'
  })
}

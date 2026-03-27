import request from '@/utils/request'

export function getRegistrationList(params) {
  return request({
    url: '/registrations',
    method: 'get',
    params
  })
}

export function approveRegistration(id) {
  return request({
    url: `/registrations/${id}/approve`,
    method: 'post'
  })
}

export function rejectRegistration(id, reason) {
  return request({
    url: `/registrations/${id}/reject`,
    method: 'post',
    data: { reason }
  })
}

export function batchApprove(ids) {
  return request({
    url: '/registrations/batch-approve',
    method: 'post',
    data: { ids }
  })
}

export function exportRegistrations(eventId) {
  return request({
    url: `/registrations/export`,
    method: 'get',
    params: { eventId },
    responseType: 'blob'
  })
}

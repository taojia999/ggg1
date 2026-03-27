import request from '@/utils/request'

export function getDashboardStats() {
  return request({
    url: '/dashboard/stats',
    method: 'get'
  })
}

export function getEventTrend(params) {
  return request({
    url: '/dashboard/event-trend',
    method: 'get',
    params
  })
}

export function getRegistrationTrend(params) {
  return request({
    url: '/dashboard/registration-trend',
    method: 'get',
    params
  })
}

export function getCategoryStats() {
  return request({
    url: '/dashboard/category-stats',
    method: 'get'
  })
}

export function getRecentActivities() {
  return request({
    url: '/dashboard/recent-activities',
    method: 'get'
  })
}

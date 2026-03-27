import request from '@/utils/request'

export function getUserStats(userId) {
  return request({
    url: '/mobile/user/stats',
    method: 'get',
    params: { userId }
  })
}

export function getUserRegistrations(userId, status, page = 1, size = 10) {
  return request({
    url: '/mobile/user/registrations',
    method: 'get',
    params: { userId, status, page, size }
  })
}

export function getUserTickets(userId) {
  return request({
    url: '/mobile/user/tickets',
    method: 'get',
    params: { userId }
  })
}

export function getUserFavorites(userId) {
  return request({
    url: '/mobile/user/favorites',
    method: 'get',
    params: { userId }
  })
}

export function addFavorite(userId, eventId) {
  return request({
    url: `/mobile/user/favorites/${eventId}`,
    method: 'post',
    params: { userId }
  })
}

export function removeFavorite(userId, eventId) {
  return request({
    url: `/mobile/user/favorites/${eventId}`,
    method: 'delete',
    params: { userId }
  })
}

export function getMessages(userId, type) {
  return request({
    url: '/mobile/messages',
    method: 'get',
    params: { userId, type }
  })
}

export function markMessageRead(id) {
  return request({
    url: `/mobile/messages/${id}/read`,
    method: 'post'
  })
}

export function markAllMessagesRead(userId) {
  return request({
    url: '/mobile/messages/read-all',
    method: 'post',
    params: { userId }
  })
}

export function getTodaySigninEvents(userId) {
  return request({
    url: '/mobile/signin/today',
    method: 'get',
    params: { userId }
  })
}

export function signinByQrcode(userId, qrcode) {
  return request({
    url: '/mobile/signin/qrcode',
    method: 'post',
    params: { userId, qrcode }
  })
}

export function signinByLocation(userId, eventId, latitude, longitude) {
  return request({
    url: '/mobile/signin/location',
    method: 'post',
    params: { userId, eventId, latitude, longitude }
  })
}

export function getHotEvents() {
  return request({
    url: '/mobile/events/hot',
    method: 'get'
  })
}

export function getLatestEvents() {
  return request({
    url: '/mobile/events/latest',
    method: 'get'
  })
}

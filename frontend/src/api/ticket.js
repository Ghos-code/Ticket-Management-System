import request from './request'

export function listTickets({ pageNum = 1, pageSize = 10, status = '', keyword = '' } = {}) {
  const params = { pageNum, pageSize }
  if (status) params.status = status
  if (keyword && keyword.trim()) params.keyword = keyword.trim()
  return request.get('/tickets', { params })
}

export function getTicketStats() {
  return request.get('/tickets/stats')
}

export function getTicketById(id) {
  return request.get(`/tickets/${id}`)
}

export function createTicket(payload) {
  return request.post('/tickets', payload)
}

export function assignTicket(id, assigneeId) {
  return request.patch(`/tickets/${id}/assign`, null, { params: { assigneeId } })
}

export function updateTicketStatus(id, status) {
  return request.patch(`/tickets/${id}/status`, null, { params: { status } })
}

export function deleteTicket(id) {
  return request.delete(`/tickets/${id}`)
}

export function getTicketHistory(id) {
  return request.get(`/tickets/${id}/history`)
}

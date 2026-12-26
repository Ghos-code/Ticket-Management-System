export const STATUS_META = {
  OPEN: { label: '待分配', type: 'info', effect: 'light', color: '#64748b' },
  ASSIGNED: { label: '已指派', type: 'warning', effect: 'light', color: '#d97706' },
  IN_PROGRESS: { label: '处理中', type: 'primary', effect: 'light', color: '#2563eb' },
  RESOLVED: { label: '已解决', type: 'success', effect: 'light', color: '#16a34a' },
  CLOSED: { label: '已关闭', type: 'info', effect: 'dark', color: '#334155' }
}

export const STATUS_LIST = Object.entries(STATUS_META).map(([value, meta]) => ({
  value,
  ...meta
}))

// 严格对齐后端 com.springboot.enums.TicketStatus.canTransitTo
export const STATUS_TRANSITIONS = {
  OPEN: [{ target: 'ASSIGNED', label: '转为已指派', type: 'primary', plain: false }],
  ASSIGNED: [
    { target: 'IN_PROGRESS', label: '开始处理', type: 'primary', plain: false },
    { target: 'OPEN', label: '退回待分配', type: 'warning', plain: true }
  ],
  IN_PROGRESS: [
    { target: 'RESOLVED', label: '标记已解决', type: 'success', plain: false },
    { target: 'ASSIGNED', label: '退回改派', type: 'warning', plain: true }
  ],
  RESOLVED: [
    { target: 'CLOSED', label: '验收并关闭', type: 'success', plain: false },
    { target: 'IN_PROGRESS', label: '打回重修', type: 'warning', plain: true }
  ],
  CLOSED: []
}

export const CATEGORY_OPTIONS = ['设备故障', '网络故障', '软件问题', '账号权限', '资源请求']

export function getStatusLabel(status) {
  return STATUS_META[status]?.label || status || '未知状态'
}

export function getStatusTagType(status) {
  return STATUS_META[status]?.type || 'info'
}

export function getStatusTagEffect(status) {
  return STATUS_META[status]?.effect || 'light'
}

export function formatTime(val) {
  if (!val) return '-'
  if (typeof val === 'string') {
    return val.replace('T', ' ').slice(0, 19)
  }
  if (Array.isArray(val) && val.length >= 5) {
    const [y, m, d, hh = 0, mm = 0, ss = 0] = val
    const pad = (n) => String(n).padStart(2, '0')
    return `${y}-${pad(m)}-${pad(d)} ${pad(hh)}:${pad(mm)}:${pad(ss)}`
  }
  return String(val)
}

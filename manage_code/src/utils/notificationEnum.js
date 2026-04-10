export const SendStatusEnum = {
  PENDING: { code: 0, desc: '待发送' },
  SENDING: { code: 1, desc: '发送中' },
  SUCCESS: { code: 2, desc: '发送成功' },
  FAILED: { code: 3, desc: '发送失败' }
}

export const NotificationTypeEnum = {
  BOOKING_SUCCESS: { code: 1, desc: '预约成功提醒' },
  ONE_DAY_BEFORE: { code: 2, desc: '就诊前1天提醒' },
  ONE_HOUR_BEFORE: { code: 3, desc: '就诊前1小时提醒' }
}

export function getSendStatusDesc(code) {
  for (const key in SendStatusEnum) {
    if (SendStatusEnum[key].code === code) {
      return SendStatusEnum[key].desc
    }
  }
  return ''
}

export function getNotificationTypeDesc(code) {
  for (const key in NotificationTypeEnum) {
    if (NotificationTypeEnum[key].code === code) {
      return NotificationTypeEnum[key].desc
    }
  }
  return ''
}

export function getSendStatusOptions() {
  return Object.values(SendStatusEnum).map(item => ({
    value: item.code,
    label: item.desc
  }))
}

export function getNotificationTypeOptions() {
  return Object.values(NotificationTypeEnum).map(item => ({
    value: item.code,
    label: item.desc
  }))
}

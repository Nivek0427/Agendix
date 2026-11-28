export const pad = (value) => String(value).padStart(2, '0')

export const toDateKey = (date) => {
  const value = new Date(date)
  return `${value.getFullYear()}-${pad(value.getMonth() + 1)}-${pad(value.getDate())}`
}

export const parseDateKey = (key) => {
  const [year, month, day] = key.split('-').map(Number)
  return new Date(year, month - 1, day)
}

export const startOfWeek = (date) => {
  const value = new Date(date)
  value.setHours(0, 0, 0, 0)
  const mondayOffset = (value.getDay() + 6) % 7
  value.setDate(value.getDate() - mondayOffset)
  return value
}

export const addDays = (date, amount) => {
  const value = new Date(date)
  value.setDate(value.getDate() + amount)
  return value
}

export const combineDateAndTime = (date, time) => {
  const [hours, minutes] = time.split(':').map(Number)
  const value = new Date(date)
  value.setHours(hours, minutes, 0, 0)
  return value
}

export const formatTime = (date) => new Intl.DateTimeFormat('es-CO', {
  hour: 'numeric',
  minute: '2-digit',
}).format(new Date(date))

export const formatLongDate = (date) => new Intl.DateTimeFormat('es-CO', {
  weekday: 'long',
  day: 'numeric',
  month: 'long',
  year: 'numeric',
}).format(new Date(date))

export const formatWeekRange = (start) => {
  const end = addDays(start, 6)
  const format = (value, options) => new Intl.DateTimeFormat('es-CO', options).format(value).replace(/de ([a-záéíóúñ]+)/i, (_, month) => `de ${month.charAt(0).toUpperCase()}${month.slice(1)}`)
  const startText = format(start, { day: 'numeric', month: 'long' })
  const endText = format(end, { day: 'numeric', month: 'long', year: 'numeric' })
  return `${startText} – ${endText}`
}

export const minutesFromTime = (time) => {
  const [hours, minutes] = time.split(':').map(Number)
  return hours * 60 + minutes
}

export const formatDateTime = (value) => `${formatLongDate(value)} · ${formatTime(value)}`

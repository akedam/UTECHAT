import english from './messages-en.json' with { type: 'json' }

const preference = 'utechat.web.language'
const listeners = new Set()
let language = 'vi'
try { if (globalThis.localStorage?.getItem(preference) === 'en') language = 'en' } catch { /* Storage may be blocked. */ }

export const getLanguage = () => language
export const getLocale = () => language === 'en' ? 'en-US' : 'vi-VN'
export function watchLanguage(listener) {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

export function setLanguage(next) {
  if (!['vi', 'en'].includes(next) || language === next) return
  language = next
  try { globalThis.localStorage?.setItem(preference, next) } catch { /* Keep the selection for this session. */ }
  for (const listener of listeners) listener()
}

export function t(message, ...values) {
  if (typeof message === 'string') return language === 'en' && Object.hasOwn(english, message) ? english[message] : message
  if (!Array.isArray(message)) return message
  const key = message.map((part, index) => (index ? `{${index - 1}}` : '') + part).join('')
  const translation = language === 'en' && english[key]
  if (translation) return translation.replace(/\{(\d+)\}/g, (_, index) => String(values[index]))
  return message.reduce((result, part, index) => result + (index ? String(values[index - 1]) : '') + part, '')
}

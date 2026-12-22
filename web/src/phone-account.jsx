import { getLanguage, t } from './i18n'
import { useEffect, useId, useRef, useState } from 'react'
import { Eye, EyeOff, MessageSquareLock } from 'lucide-react'
import { RecaptchaVerifier, signInWithCustomToken, signInWithPhoneNumber, signOut } from 'firebase/auth'
import { auth, backend, otpDemo, phoneVerificationAuth } from './firebase'
import { normalizePhoneNumber } from './phone-number'

const failures = {
  'invalid-phone-credentials': 'Số điện thoại hoặc mật khẩu chưa đúng.',
  'phone-login-rate-limited': 'Bạn đã thử quá nhiều lần. Hãy chờ rồi đăng nhập lại.',
  'phone-password-policy': 'Dùng mật khẩu từ 8 ký tự, tối đa 256 byte.',
  'phone-password-reused': 'Mật khẩu mới trùng với một mật khẩu gần đây.',
  'phone-account-exists': 'Số này đã có tài khoản. Hãy đăng nhập hoặc khôi phục mật khẩu.',
  'email-account-unavailable': 'Tài khoản đăng ký bằng email không dùng được với đăng nhập số điện thoại.',
  'phone-account-unavailable': 'Số này chưa được thiết lập để đăng nhập UTEChat.',
  'fresh-phone-proof-required': 'Phiên xác minh đã hết hạn. Hãy gửi mã OTP mới.',
  'auth/invalid-verification-code': 'Mã OTP chưa đúng.',
  'auth/code-expired': 'Mã OTP đã hết hạn. Hãy gửi lại mã.',
  'auth/too-many-requests': 'Bạn đã yêu cầu quá nhiều mã. Hãy chờ rồi thử lại.',
  'auth/quota-exceeded': 'Dịch vụ gửi mã đã đạt giới hạn. Hãy thử lại sau.',
  'auth/network-request-failed': 'Kết nối bị gián đoạn. Hãy thử lại.',
  'auth/invalid-app-credential': 'Chưa xác minh được trang web. Tải lại trang rồi thử lại.',
  'auth/captcha-check-failed': 'Chưa xác minh được trang web. Tải lại trang rồi thử lại.',
  'auth/unauthorized-domain': 'Tên miền này chưa được bật để xác minh số điện thoại.',
  'auth/billing-not-enabled': 'Dự án Firebase chưa bật gửi SMS cho số điện thoại thật.',
  'auth/missing-client-identifier': 'Chưa xác minh được trang web. Tải lại trang rồi thử lại.',
  'auth/operation-not-allowed': 'Dịch vụ xác minh số điện thoại chưa được bật.'
}

function PasswordField({ label, name, autoComplete, disabled }) {
  const id = useId()
  const [visible, setVisible] = useState(false)
  const Icon = visible ? EyeOff : Eye
  return <div className="phone-password-field">
    <label htmlFor={id}>{label}</label>
    <div className="password">
      <input id={id} name={name} type={visible ? 'text' : 'password'} autoComplete={autoComplete} required disabled={disabled} />
      <button className="icon-button" type="button" disabled={disabled} aria-label={t(visible ? 'Ẩn mật khẩu' : 'Hiện mật khẩu')}
        onClick={() => setVisible(value => !value)}><Icon size={19} aria-hidden="true" /></button>
    </div>
  </div>
}

export async function phoneAuthAvailable(signal) {
  const response = await fetch(backend + '/api/phone-auth/status', { cache: 'no-store', signal })
  return response.ok && (await response.json()).enabled === true
}

function phoneNumber(input) {
  const number = normalizePhoneNumber(input)
  if (!number) throw new Error(t('Nhập số di động hợp lệ, ví dụ 0912345678 hoặc +84912345678.'))
  return number
}

async function session(action, body, proof) {
  const headers = { 'Content-Type': 'application/json' }
  if (proof) headers.Authorization = `Bearer ${await proof.getIdToken(true)}`
  const response = await fetch(backend + '/api/phone-auth/' + action, {
    method: 'POST', headers, body: JSON.stringify(body), cache: 'no-store'
  })
  const data = await response.json().catch(() => ({}))
  if (!response.ok || typeof data.token !== 'string') {
    const error = new Error(t(failures[data.error] || 'Xác thực số điện thoại chưa khả dụng. Hãy thử lại sau.'))
    error.serverCode = data.error
    if (response.status === 429 && Number.isInteger(data.retryAfter) && data.retryAfter > 0) error.retryAfter = data.retryAfter
    throw error
  }
  return signInWithCustomToken(auth, data.token)
}

export function PhoneAccountForm({ mode, user, onDone }) {
  const [busy, setBusy] = useState(false)
  const [requestingCode, setRequestingCode] = useState(false)
  const [feedback, setFeedback] = useState(null)
  const [codeSession, setCodeSession] = useState(null)
  const [lockedPhone, setLockedPhone] = useState('')
  const [retryAt, setRetryAt] = useState(0)
  const [now, setNow] = useState(Date.now())
  const form = useRef(null)
  const captchaRegion = useRef(null)
  const captcha = useRef(null)
  const verificationInput = useRef(null)
  const mounted = useRef(true)
  const register = mode === 'register'
  const login = mode === 'login'
  const change = mode === 'change'
  const wait = Math.max(0, Math.ceil((retryAt - now) / 1000))
  useEffect(() => {
    mounted.current = true
    const interval = setInterval(() => setNow(Date.now()), 1000)
    return () => {
      mounted.current = false
      clearInterval(interval)
      captcha.current?.clear()
    }
  }, [])

  async function run(task) {
    if (busy) return
    setBusy(true)
    setFeedback(null)
    try { await task() }
    catch (error) {
      if (!mounted.current) return
      if (error.serverCode === 'phone-login-rate-limited' || error.serverCode === 'rate-limited' || error.code === 'auth/too-many-requests') {
        setNow(Date.now())
        setRetryAt(Date.now() + (error.retryAfter || 60) * 1000)
      }
      const text = failures[error.code] ? t(failures[error.code]) :
        error.code?.startsWith('auth/') ? t('Firebase chưa xác minh được số điện thoại. Hãy thử lại.') : error.message
      setFeedback({ text, error: true })
    } finally { if (mounted.current) setBusy(false) }
  }

  async function sendCode(fields) {
    if (wait) return
    const number = change ? user.phoneNumber : phoneNumber(fields.get('phone'))
    if (!await phoneAuthAvailable()) throw new Error(t('Xác thực số điện thoại chưa khả dụng. Hãy thử lại sau.'))
    if (!mounted.current) return
    const verifier = phoneVerificationAuth()
    verifier.languageCode = getLanguage()
    if (!captcha.current) captcha.current = new RecaptchaVerifier(verifier, captchaRegion.current, { size: 'invisible' })
    try {
      setRequestingCode(true)
      setCodeSession(await signInWithPhoneNumber(verifier, number, captcha.current))
      setLockedPhone(number)
      setRetryAt(Date.now() + 60_000)
      setFeedback({ text: otpDemo ? t`Đã tạo mã OTP demo cho ${number}. Xem mã trong PowerShell.` : t`Đã yêu cầu mã cho ${number}.` })
    } catch (error) {
      captcha.current.clear()
      captcha.current = null
      throw error
    } finally {
      if (mounted.current) setRequestingCode(false)
    }
  }

  function editPhone() {
    setLockedPhone('')
    setCodeSession(null)
    setFeedback(null)
    form.current.elements.phone.focus()
  }

  async function submit(event) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    await run(async () => {
      const number = change ? user.phoneNumber : phoneNumber(fields.get('phone'))
      const password = fields.get('password')
      if (new TextEncoder().encode(password).length > 256 || (!login && [...password].length < 8)) throw new Error(t('Dùng mật khẩu từ 8 ký tự, tối đa 256 byte.'))
      if (!login && password !== fields.get('confirm')) throw new Error(t('Hai mật khẩu chưa khớp.'))
      if (login) { await session('login', { phone: number, password }); onDone?.(); return }
      if (!codeSession || lockedPhone !== number) throw new Error(t('Hãy yêu cầu mã OTP cho số điện thoại này.'))
      if (register && !fields.get('name').trim()) throw new Error(t('Hãy nhập tên hiển thị.'))
      const proof = (await codeSession.confirm(fields.get('otp'))).user
      try {
        if (change && proof.uid !== user.uid) throw new Error(t('Số điện thoại không khớp với tài khoản hiện tại.'))
        await session(register ? 'register' : 'reset', { password, displayName: fields.get('name') }, proof)
        onDone?.()
      } finally {
        await signOut(phoneVerificationAuth()).catch(() => {})
        if (mounted.current) setCodeSession(null)
      }
    })
  }

  useEffect(() => {
    if (codeSession && !busy && !verificationInput.current?.value) verificationInput.current?.focus()
  }, [codeSession, busy])

  return <form ref={form} className="stack phone-form" onSubmit={submit} aria-busy={busy}>
    {otpDemo && !login && <p className="feedback">{t('OTP demo hiện trong PowerShell trên máy tính.')}</p>}
    {register && <label>{t("Tên hiển thị")}<input name="name" required maxLength={80} autoComplete="name" disabled={busy} /></label>}
    <label>{t("Số điện thoại")}<input name="phone" type="tel" autoComplete="tel" required maxLength={24}
      defaultValue={user?.phoneNumber || ''} readOnly={change || Boolean(lockedPhone)} disabled={busy} /></label>
    {!login && <section className="phone-verification" aria-label={t('Xác minh số điện thoại')}>
      <div className="phone-verification-heading"><MessageSquareLock size={20} aria-hidden="true" />
        <strong>{t('Xác minh số điện thoại')}</strong></div>
      <p>{t('Nhập mã 6 chữ số từ lần yêu cầu trên thiết bị này.')}</p>
      {requestingCode && !otpDemo && <p role="status">{t('Nếu reCAPTCHA xuất hiện, hãy hoàn tất bước xác minh trên trình duyệt.')}</p>}
      <div ref={captchaRegion} />
      {codeSession && <label>{t("Mã OTP")}<input ref={verificationInput} className="otp-input" key={codeSession.verificationId}
        name="otp" inputMode="numeric" autoComplete="one-time-code" pattern="[0-9]{6}" maxLength={6} required disabled={busy} /></label>}
      <div className="phone-verification-actions">
        <button type="button" className="secondary" disabled={busy || wait > 0} onClick={() => {
          const fields = new FormData(form.current)
          run(() => sendCode(fields))
        }}>
          {requestingCode ? t('Đang yêu cầu mã…') : wait ? t`Gửi lại sau ${wait}s` : codeSession ? t('Gửi lại mã OTP') : t('Gửi mã OTP')}
        </button>
        {lockedPhone && !change && <button type="button" className="text-button" disabled={busy} onClick={editPhone}>{t('Sửa số điện thoại')}</button>}
      </div>
      {feedback && !feedback.error && <p className="feedback success" role="status">{feedback.text}</p>}
    </section>}
    <PasswordField name="password" label={login || register ? t('Mật khẩu') : t('Mật khẩu mới')}
      autoComplete={login ? 'current-password' : 'new-password'} disabled={busy} />
    {!login && <>
      <PasswordField name="confirm" label={t('Nhập lại mật khẩu')} autoComplete="new-password" disabled={busy} />
      <p className="phone-password-hint">{t('Mật khẩu cần ít nhất 8 ký tự.')}</p>
    </>}
    {feedback?.error && <p className="feedback error" role="alert">{feedback.text}</p>}
    <button className="primary wide" disabled={busy || (login ? wait > 0 : !codeSession)}>
      {busy ? t('Đang xử lý…') : login ? (wait ? t`Thử lại sau ${wait}s` : t('Đăng nhập')) : t('Xác minh và tiếp tục')}
    </button>
  </form>
}

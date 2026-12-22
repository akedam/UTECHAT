import { onValue, ref } from 'firebase/database'
import { presenceDb } from './firebase'

let sample
let serverOffset
let connected = false
const waiting = new Set()

function sampleServerTime() {
  if (!connected || !Number.isFinite(serverOffset)) return
  sample = { serverMillis: new Date().getTime() + serverOffset, measuredAt: performance.now() }
  for (const resume of waiting) resume()
  waiting.clear()
}

onValue(ref(presenceDb, '.info/serverTimeOffset'), snapshot => {
  serverOffset = snapshot.val()
  sampleServerTime()
})
onValue(ref(presenceDb, '.info/connected'), snapshot => {
  connected = snapshot.val() === true
  sampleServerTime()
})

export function callTime() {
  if (!sample) return null
  return Math.round(sample.serverMillis + performance.now() - sample.measuredAt)
}

export function syncCallTime() {
  if (sample) return Promise.resolve(callTime())
  return new Promise((resolve, reject) => {
    const resume = () => {
      clearTimeout(timer)
      resolve(callTime())
    }
    const timer = setTimeout(() => {
      waiting.delete(resume)
      reject(new Error('call-clock-unavailable'))
    }, 8_000)
    waiting.add(resume)
  })
}

export function whenCallTimeReady(resume) {
  if (sample) resume()
  else waiting.add(resume)
  return () => waiting.delete(resume)
}

import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { test } from 'node:test'
import { runInNewContext } from 'node:vm'

const source = readFileSync(new URL('../src/call-clock.js', import.meta.url), 'utf8')
  .replace(/^import .*$/gm, '').replace(/^export /gm, '')

test('call deadlines use Firebase time with clocks seven hours fast or slow', async () => {
  const serverTime = 1_800_000_000_000
  for (const skew of [-25_200_000, 25_200_000]) {
    const listeners = new Map()
    let elapsed = 0
    let wallTime = serverTime + skew
    const clock = runInNewContext(source + '\n({ callTime, syncCallTime, whenCallTimeReady })', {
      presenceDb: {}, ref: (_, path) => path,
      onValue: (path, callback) => listeners.set(path, value => callback({ val: () => value })),
      Date: class { getTime() { return wallTime } },
      performance: { now: () => elapsed }, setTimeout, clearTimeout
    })
    listeners.get('.info/serverTimeOffset')(0)
    assert.equal(clock.callTime(), null)
    const ready = clock.syncCallTime()
    listeners.get('.info/serverTimeOffset')(-skew)
    listeners.get('.info/connected')(true)
    assert.equal(await ready, serverTime)
    const expiresAt = clock.callTime() + 45_000
    elapsed += 12_000
    wallTime += 3_600_000
    assert.equal(expiresAt - clock.callTime(), 33_000)
  }
})

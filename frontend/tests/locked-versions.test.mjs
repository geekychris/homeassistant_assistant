// HAASST-2: installed frontend dependencies must be at or above the fixed versions.
import { test } from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'

const lock = JSON.parse(readFileSync(new URL('../package-lock.json', import.meta.url)))
const min = {
  vite: '6.4.4',
  browserslist: '4.28.7',
  postcss: '8.5.23',
  'source-map-js': '1.2.2',
  nanoid: '3.3.18',
  'baseline-browser-mapping': '2.11.0',
  '@babel/core': '7.29.6',
}
const cmp = (a, b) => {
  const x = a.split('.').map(Number), y = b.split('.').map(Number)
  for (let i = 0; i < 3; i++) if (x[i] !== y[i]) return x[i] - y[i]
  return 0
}
for (const [name, fixed] of Object.entries(min)) {
  test(`${name} locked at >= ${fixed}`, () => {
    const versions = Object.entries(lock.packages)
      .filter(([p]) => p === `node_modules/${name}` || p.endsWith(`/node_modules/${name}`))
      .map(([, v]) => v.version)
    assert.ok(versions.length, `${name} not in lockfile`)
    for (const v of versions) assert.ok(cmp(v, fixed) >= 0, `${name} ${v} < ${fixed}`)
  })
}

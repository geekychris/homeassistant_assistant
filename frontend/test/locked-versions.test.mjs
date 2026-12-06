import { test } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';

const lock = JSON.parse(readFileSync(new URL('../package-lock.json', import.meta.url), 'utf8'));

const cmp = (a, b) => {
  const pa = a.split('.').map(Number), pb = b.split('.').map(Number);
  for (let i = 0; i < 3; i++) if (pa[i] !== pb[i]) return pa[i] - pb[i];
  return 0;
};

const MIN = {
  vite: '6.4.4',
  browserslist: '4.28.7',
  postcss: '8.5.23',
  nanoid: '3.3.18',
  'source-map-js': '1.2.2',
  'baseline-browser-mapping': '2.11.0',
  '@babel/core': '7.29.6',
};

for (const [name, min] of Object.entries(MIN)) {
  test(`locked ${name} >= ${min}`, () => {
    const entry = lock.packages[`node_modules/${name}`];
    assert.ok(entry, `${name} missing from lockfile`);
    assert.ok(cmp(entry.version, min) >= 0, `${name} locked at ${entry.version}, need >= ${min}`);
  });
}

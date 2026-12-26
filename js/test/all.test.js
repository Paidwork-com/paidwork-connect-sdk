import test from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { connectLink, openConnect } from '../index.js';
import { InvalidCallError, verifyCall } from '../server.js';

const spec = JSON.parse(readFileSync(new URL('../../spec/vectors.json', import.meta.url), 'utf8'));

for (const c of spec.calls) {
  test(`call: ${c.name}`, () => {
    for (const body of [c.body, Buffer.from(c.body)]) {
      const run = () => verifyCall(body, c.signature, spec.secret, { now: spec.now });
      if (c.valid) {
        const call = run();
        assert.equal(call.event, c.event);
        assert.equal(call.player, c.player);
      } else {
        assert.throws(run, InvalidCallError);
      }
    }
  });
}
test('links', () => {
  for (const l of spec.links) {
    if (l.url) assert.equal(connectLink(l.app, l.player), l.url);
    else assert.throws(() => connectLink(l.app, l.player), TypeError, JSON.stringify(l));
  }
});
test('no header, empty secret, parsed body', () => {
  const c = spec.calls[0];
  assert.throws(() => verifyCall(c.body, undefined, spec.secret), InvalidCallError);
  assert.throws(() => verifyCall(c.body, c.signature, ''), TypeError);
  assert.throws(() => verifyCall(JSON.parse(c.body), c.signature, spec.secret), TypeError);
});
test('opens a new tab', () => {
  const opened = [];
  globalThis.window = { open: (...a) => opened.push(a) };
  openConnect('blockfox', '1');
  assert.deepEqual(opened, [['https://www.paidwork.com/connect/blockfox?player=1', '_blank', 'noopener']]);
});

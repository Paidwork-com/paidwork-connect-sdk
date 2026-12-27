import test from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { connectLink, offerwallLink, openConnect, openOfferwall } from '../index.js';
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
        const { id, coins, currency, offer, offerId, kind, yourShareUsd, country, amount, reverses, test } = call;
        assert.deepEqual({ id, coins, currency, offer, offer_id: offerId, kind, your_share_usd: yourShareUsd, country, amount, reverses, test }, c.fields);
      } else {
        assert.throws(run, InvalidCallError);
      }
    }
  });
}
test('links', () => {
  for (const l of spec.links) {
    if (l.url) {
      assert.equal(connectLink(l.app, l.player), l.url);
      assert.equal(offerwallLink(l.app, l.player), l.url.replace('/connect/', '/wall/'));
    } else {
      assert.throws(() => connectLink(l.app, l.player), TypeError, JSON.stringify(l));
      assert.throws(() => offerwallLink(l.app, l.player), TypeError, JSON.stringify(l));
    }
  }
  assert.equal(offerwallLink('blockfox', '1', { inFrame: true }), 'https://www.paidwork.com/wall/blockfox?player=1&in=frame');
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
  openOfferwall('blockfox', '1');
  assert.deepEqual(opened, [
    ['https://www.paidwork.com/connect/blockfox?player=1', '_blank', 'noopener'],
    ['https://www.paidwork.com/wall/blockfox?player=1', '_blank', 'noopener'],
  ]);
});

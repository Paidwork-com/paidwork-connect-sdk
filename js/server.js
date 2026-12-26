import { createHmac, timingSafeEqual } from 'node:crypto';

/** The call did not come from Paidwork, is too old, or cannot be read. Answer 403 and do nothing. */
export class InvalidCallError extends Error {
  constructor(message) {
    super(message);
    this.name = 'InvalidCallError';
  }
}

/**
 * Checks a call from Paidwork and returns what happened.
 * @param {string | Uint8Array} body the request body exactly as it came, before any JSON parsing
 * @param {string | undefined | null} signature the Paidwork-Signature header
 * @param {string} secret your app's secret
 * @param {{ now?: number, tolerance?: number }} [options] now: Unix time in seconds; tolerance: 300 seconds
 */
export function verifyCall(body, signature, secret, options = {}) {
  if (typeof secret !== 'string' || secret === '') {
    throw new TypeError('secret is empty');
  }
  if (typeof body !== 'string' && !(body instanceof Uint8Array)) {
    throw new TypeError('body must be the raw request body, not parsed JSON');
  }
  const now = options.now ?? Math.floor(Date.now() / 1000);
  const parts = /^t=(\d{1,12}),v1=([a-f0-9]{64})$/.exec(signature ?? '');
  if (!parts) {
    throw new InvalidCallError('missing or malformed signature');
  }
  if (Math.abs(now - Number(parts[1])) > (options.tolerance ?? 300)) {
    throw new InvalidCallError('too old');
  }
  const expected = createHmac('sha256', secret).update(`${parts[1]}.`).update(body).digest();
  if (!timingSafeEqual(expected, Buffer.from(parts[2], 'hex'))) {
    throw new InvalidCallError('wrong signature');
  }
  let call;
  try {
    call = JSON.parse(typeof body === 'string' ? body : new TextDecoder().decode(body));
  } catch {
    throw new InvalidCallError('not JSON');
  }
  const { event, player, app, time } = call ?? {};
  if (![event, player, app, time].every((v) => typeof v === 'string')) {
    throw new InvalidCallError('unexpected content');
  }
  return { event, player, app, time };
}

export interface Call {
  /**
   * Connect: connected, active or disconnected. Offerwall: reward (add the coins) or reversal (take them back). Both: test.
   * New names may be added: ignore the ones you do not know.
   */
  event: 'connected' | 'active' | 'disconnected' | 'reward' | 'reversal' | 'test' | (string & {});
  /** Your own ID of the person, as you put it in the link. */
  player: string;
  /** Your app's name in the link. */
  app: string;
  /** When it happened, ISO 8601. */
  time: string;
  /** Offerwall: the number of the call, the same when it is repeated. Give coins once per id. The fields below are null in Connect calls. */
  id: string | null;
  /** Offerwall: how much of your currency, never negative, also in a reversal. With real money: cents. */
  coins: number | null;
  /** Offerwall: the name of your currency, or USD with real money. */
  currency: string | null;
  /** Offerwall: the name of the offer. */
  offer: string | null;
  /** Offerwall: the ID of the offer, the same as in the API. Null for surveys. */
  offerId: string | null;
  /** Offerwall: game, survey or task; test for Send a test. */
  kind: 'game' | 'survey' | 'task' | 'test' | (string & {}) | null;
  /** Offerwall: what you earned on this offer in US dollars, before the coins for the person, for example "1.400". */
  yourShareUsd: string | null;
  /** Offerwall: country of the person as two letters. */
  country: string | null;
  /** Offerwall with real money: what the person gets in US dollars, for example "0.98". */
  amount: string | null;
  /** Offerwall, only in a reversal: the id of the reward that is taken back. */
  reverses: string | null;
  /** True only in test calls. */
  test: boolean;
}
export class InvalidCallError extends Error {}
/** Checks a call from Paidwork. Throws InvalidCallError when it must not be trusted. */
export function verifyCall(
  body: string | Uint8Array,
  signature: string | undefined | null,
  secret: string,
  options?: { now?: number; tolerance?: number },
): Call;

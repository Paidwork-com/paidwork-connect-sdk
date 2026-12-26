export interface Call {
  /** connected, active, disconnected or test. New names may be added: ignore the ones you do not know. */
  event: 'connected' | 'active' | 'disconnected' | 'test' | (string & {});
  /** Your own ID of the person, as you put it in the link. */
  player: string;
  /** Your app's name in the link. */
  app: string;
  /** When it happened, ISO 8601. */
  time: string;
}
export class InvalidCallError extends Error {}
/** Checks a call from Paidwork. Throws InvalidCallError when it must not be trusted. */
export function verifyCall(
  body: string | Uint8Array,
  signature: string | undefined | null,
  secret: string,
  options?: { now?: number; tolerance?: number },
): Call;

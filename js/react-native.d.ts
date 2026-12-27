export { connectLink, offerwallLink } from './index.js';
/** Opens the connect page in the phone's browser. Rejects when app or player cannot be used, or no browser opens. */
export function openConnect(app: string, player: string): Promise<void>;
/** Opens your offerwall in the phone's browser. Rejects when app or player cannot be used, or no browser opens. */
export function openOfferwall(app: string, player: string): Promise<void>;

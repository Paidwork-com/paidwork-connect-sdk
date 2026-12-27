/** The address of the connect page for one person. Throws a TypeError when app or player cannot be used. */
export function connectLink(app: string, player: string): string;
/** Opens the connect page in a new tab. Call it from a click, otherwise the browser blocks the tab. */
export function openConnect(app: string, player: string): void;
/** The address of your offerwall for one person. inFrame: for an iframe on your website. Throws a TypeError when app or player cannot be used. */
export function offerwallLink(app: string, player: string, options?: { inFrame?: boolean }): string;
/** Opens your offerwall in a new tab. Call it from a click, otherwise the browser blocks the tab. */
export function openOfferwall(app: string, player: string): void;

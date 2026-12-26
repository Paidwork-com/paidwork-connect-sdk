/** The address of the connect page for one person. Throws a TypeError when app or player cannot be used. */
export function connectLink(app: string, player: string): string;
/** Opens the connect page in a new tab. Call it from a click, otherwise the browser blocks the tab. */
export function openConnect(app: string, player: string): void;

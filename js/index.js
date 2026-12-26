/**
 * The address of the connect page for one person.
 * @param {string} app your app's name in the link, from Connect in the Paidwork Ads dashboard
 * @param {string} player your own ID of the person: letters, digits and _ . : - (1-100). Never a name or an email.
 */
export function connectLink(app, player) {
  if (typeof app !== 'string' || !/^[a-z0-9-]{2,40}$/.test(app)) {
    throw new TypeError('app: copy it from your link, for example "blockfox"');
  }
  if (typeof player !== 'string' || !/^[A-Za-z0-9_.:-]{1,100}$/.test(player)) {
    throw new TypeError('player: use 1-100 letters, digits and _ . : -');
  }
  return `https://www.paidwork.com/connect/${app}?player=${player}`;
}

/** Opens the connect page in a new tab. Call it from a click, otherwise the browser blocks the tab. */
export function openConnect(app, player) {
  window.open(connectLink(app, player), '_blank', 'noopener');
}

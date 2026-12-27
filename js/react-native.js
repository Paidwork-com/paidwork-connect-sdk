import { Linking } from 'react-native';
import { connectLink, offerwallLink } from './index.js';

export { connectLink, offerwallLink };

/** Opens the connect page in the phone's browser. */
export async function openConnect(app, player) {
  await Linking.openURL(connectLink(app, player));
}

/** Opens your offerwall in the phone's browser. */
export async function openOfferwall(app, player) {
  await Linking.openURL(offerwallLink(app, player));
}

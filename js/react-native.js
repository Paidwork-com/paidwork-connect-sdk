import { Linking } from 'react-native';
import { connectLink } from './index.js';

export { connectLink };

/** Opens the connect page in the phone's browser. */
export async function openConnect(app, player) {
  await Linking.openURL(connectLink(app, player));
}

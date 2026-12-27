/// Opens the page where a person connects a Paidwork account, and your offerwall. Your server learns the result.
library;

import 'package:url_launcher/url_launcher.dart';

/// Paidwork Connect and the offerwall of one app.
class PaidworkConnect {
  /// [app] is your app's name in the link, from Connect in the Paidwork Ads dashboard.
  const PaidworkConnect(this.app);

  /// Your app's name in the link.
  final String app;

  static final _app = RegExp(r'^[a-z0-9-]{2,40}$');
  static final _player = RegExp(r'^[A-Za-z0-9_.:-]{1,100}$');

  /// The address of the connect page.
  ///
  /// [player] is your own ID of the person: letters, digits and _ . : - (1-100). Never a name or an email.
  /// Throws an [ArgumentError] when the app or the player cannot be used.
  Uri link(String player) => _link('connect', player);

  /// The address of your offerwall, with the same rules as [link].
  Uri offerwallLink(String player) => _link('wall', player);

  Uri _link(String page, String player) {
    if (!_app.hasMatch(app)) {
      throw ArgumentError.value(
          app, 'app', 'copy it from your link, for example "blockfox"');
    }
    if (!_player.hasMatch(player)) {
      throw ArgumentError.value(
          player, 'player', 'use 1-100 letters, digits and _ . : -');
    }
    return Uri.parse('https://www.paidwork.com/$page/$app?player=$player');
  }

  /// Opens the connect page in the browser. False when it could not be opened.
  Future<bool> open(String player) =>
      launchUrl(link(player), mode: LaunchMode.externalApplication);

  /// Opens your offerwall in the browser. False when it could not be opened.
  Future<bool> openOfferwall(String player) =>
      launchUrl(offerwallLink(player), mode: LaunchMode.externalApplication);
}

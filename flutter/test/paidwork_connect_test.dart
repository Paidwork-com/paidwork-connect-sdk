import 'dart:convert';
import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:paidwork_connect/paidwork_connect.dart';
import 'package:url_launcher_platform_interface/link.dart';
import 'package:url_launcher_platform_interface/url_launcher_platform_interface.dart';

class _Launcher extends UrlLauncherPlatform {
  final opened = <(String, PreferredLaunchMode)>[];

  @override
  LinkDelegate? get linkDelegate => null;

  @override
  Future<bool> launchUrl(String url, LaunchOptions options) async {
    opened.add((url, options.mode));
    return true;
  }
}

void main() {
  test('links', () {
    final spec = jsonDecode(File('../spec/vectors.json').readAsStringSync())
        as Map<String, dynamic>;
    final links = (spec['links'] as List).cast<Map<String, dynamic>>();
    expect(links.length, greaterThan(10));
    for (final l in links) {
      Uri run() =>
          PaidworkConnect(l['app'] as String).link(l['player'] as String);
      if (l['url'] == null) {
        expect(run, throwsArgumentError, reason: '$l');
      } else {
        expect(run().toString(), l['url']);
      }
    }
  });

  test('opens the browser, not a page inside the app', () async {
    final launcher = _Launcher();
    UrlLauncherPlatform.instance = launcher;
    expect(await const PaidworkConnect('blockfox').open('88120'), isTrue);
    expect(launcher.opened, [
      (
        'https://www.paidwork.com/connect/blockfox?player=88120',
        PreferredLaunchMode.externalApplication
      )
    ]);
  });
}

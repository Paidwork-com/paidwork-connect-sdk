import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:paidwork_connect_example/main.dart';
import 'package:url_launcher_platform_interface/link.dart';
import 'package:url_launcher_platform_interface/url_launcher_platform_interface.dart';

class _Launcher extends UrlLauncherPlatform {
  _Launcher({required this.works});

  final bool works;
  final opened = <String>[];

  @override
  LinkDelegate? get linkDelegate => null;

  @override
  Future<bool> launchUrl(String url, LaunchOptions options) async {
    opened.add(url);
    return works;
  }
}

void main() {
  for (final works in [true, false]) {
    testWidgets('the button opens the page, works: $works', (tester) async {
      final launcher = _Launcher(works: works);
      UrlLauncherPlatform.instance = launcher;
      await tester.pumpWidget(const ExampleApp());
      await tester.tap(find.byType(FilledButton));
      await tester.pumpAndSettle();
      expect(launcher.opened, [
        'https://www.paidwork.com/connect/blockfox?player=88120',
      ]);
      expect(find.byType(SnackBar), works ? findsNothing : findsOneWidget);
    });
  }
}

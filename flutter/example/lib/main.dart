import 'package:material_ui/material_ui.dart';
import 'package:paidwork_connect/paidwork_connect.dart';

/// Your app's name in the link, from Connect in the Paidwork Ads dashboard.
const connect = PaidworkConnect('blockfox');

/// Your own ID of the person who is signed in. Never a name or an email.
const playerId = '88120';

void main() => runApp(const ExampleApp());

class ExampleApp extends StatelessWidget {
  const ExampleApp({super.key});

  @override
  Widget build(BuildContext context) {
    return const MaterialApp(
      title: 'Paidwork Connect example',
      home: RewardPage(),
    );
  }
}

class RewardPage extends StatelessWidget {
  const RewardPage({super.key});

  Future<void> _connect(BuildContext context) async {
    final messenger = ScaffoldMessenger.of(context);
    // Opens the browser. Your server gets a signed call when the person
    // connects, so give the reward there and not here.
    final opened = await connect.open(playerId);
    if (!opened) {
      messenger.showSnackBar(
        const SnackBar(content: Text('The page could not be opened.')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Block Fox')),
      body: Center(
        child: FilledButton(
          onPressed: () => _connect(context),
          child: const Text('Connect Paidwork, get 500 coins'),
        ),
      ),
    );
  }
}

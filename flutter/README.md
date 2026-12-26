# paidwork_connect

[![pub.dev](https://img.shields.io/pub/v/paidwork_connect?label=pub.dev&logo=flutter&logoColor=white)](https://pub.dev/packages/paidwork_connect)

Part of the [Paidwork Connect SDK](https://github.com/Paidwork-com/paidwork-connect-sdk). Send your app for approval at [ads.paidwork.com/connect](https://ads.paidwork.com/connect); you get your app's name for the link and a secret for your server.

```dart
import 'package:paidwork_connect/paidwork_connect.dart';

const connect = PaidworkConnect('blockfox');

FilledButton(
  onPressed: () => connect.open(player.id),
  child: const Text('Connect Paidwork, get 500 coins'),
)
```

`player` is your own ID of the person: 1-100 letters, digits and `_ . : -`. Never a name or an email. Your server gets a signed call when the person connects: [how to check it](https://github.com/Paidwork-com/paidwork-connect-sdk#2-on-your-server).

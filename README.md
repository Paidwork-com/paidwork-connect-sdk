# Paidwork Connect SDK

[![tests](https://github.com/Paidwork-com/paidwork-connect-sdk/actions/workflows/test.yml/badge.svg)](https://github.com/Paidwork-com/paidwork-connect-sdk/actions/workflows/test.yml)
[![License: MIT](https://img.shields.io/github/license/Paidwork-com/paidwork-connect-sdk)](https://github.com/Paidwork-com/paidwork-connect-sdk/blob/main/LICENSE)

[![pub.dev](https://img.shields.io/pub/v/paidwork_connect?label=pub.dev&logo=flutter&logoColor=white)](https://pub.dev/packages/paidwork_connect)
[![JitPack](https://img.shields.io/jitpack/version/com.github.Paidwork-com/paidwork-connect-sdk?label=JitPack&logo=android&logoColor=white)](https://jitpack.io/#Paidwork-com/paidwork-connect-sdk)
[![Swift Package Manager](https://img.shields.io/badge/Swift%20Package%20Manager-iOS%2013%2B-F05138?logo=swift&logoColor=white)](https://github.com/Paidwork-com/paidwork-connect-sdk#1-in-your-app)
[![Unity](https://img.shields.io/badge/Unity-2021.3%2B-222222?logo=unity&logoColor=white)](https://github.com/Paidwork-com/paidwork-connect-sdk#1-in-your-app)
[![npm](https://img.shields.io/npm/v/paidwork-connect?label=npm&logo=npm&logoColor=white)](https://www.npmjs.com/package/paidwork-connect)
[![Packagist](https://img.shields.io/packagist/v/paidwork/connect?label=Packagist&logo=php&logoColor=white)](https://packagist.org/packages/paidwork/connect)
[![PyPI](https://img.shields.io/pypi/v/paidwork-connect?label=PyPI&logo=python&logoColor=white)](https://pypi.org/project/paidwork-connect/)
[![Go](https://img.shields.io/badge/Go-reference-00ADD8?logo=go&logoColor=white)](https://pkg.go.dev/github.com/Paidwork-com/paidwork-connect-sdk/go)
[![NuGet](https://img.shields.io/nuget/v/Paidwork.Connect?label=NuGet&logo=nuget&logoColor=white)](https://www.nuget.org/packages/Paidwork.Connect)
[![RubyGems](https://img.shields.io/gem/v/paidwork-connect?label=RubyGems&logo=rubygems&logoColor=white)](https://rubygems.org/gems/paidwork-connect)

Add one button to your app or game. People connect a [Paidwork](https://www.paidwork.com) account and get your reward, and you are paid for each new person who becomes active: $2.00, $0.80 or $0.30 by country, as Paidwork Ads balance. [How it works and who can join](https://ads.paidwork.com/connect).

It also works with the [Paidwork offerwall](https://ads.paidwork.com/offerwall): a page of games, surveys and tasks with rewards in your own currency.

The SDK has two small parts:

1. **In your app:** open the connect page or your offerwall for a person.
2. **On your server:** check our signed call and give the reward.

It collects nothing: no device identifiers, no analytics, no permissions.

## Before you start

Add your app under [Connect or Offerwall](https://ads.paidwork.com/connect-app) in the Paidwork Ads dashboard. You get your app's name for the link (`blockfox` below) and a secret for your server.

`player` is your own ID of the person: 1-100 letters, digits and `_ . : -`. Never a name or an email.

## 1. In your app

| Platform | Folder | Install |
|---|---|---|
| Flutter | [flutter](flutter) | [pub.dev](https://pub.dev/packages/paidwork_connect), see below |
| Android | [android](android) | JitPack `com.github.Paidwork-com.paidwork-connect-sdk:android:1.1.0` |
| iOS | [ios](ios) | Swift Package Manager, this repository's address |
| Unity | [unity](unity) | Package Manager, git URL |
| React Native | [js](js) | npm `paidwork-connect` |
| Web | [js](js) | npm `paidwork-connect` or jsDelivr, see below |

**Flutter**

```yaml
dependencies:
  paidwork_connect: ^1.1.0
```

```dart
import 'package:paidwork_connect/paidwork_connect.dart';

const connect = PaidworkConnect('blockfox');

FilledButton(
  onPressed: () => connect.open(player.id),
  child: const Text('Connect Paidwork, get 500 coins'),
)
```

**Android** (Android 5.0 and later)

```kotlin
// settings.gradle.kts, dependencyResolutionManagement { repositories { ... } }
maven("https://jitpack.io")

// build.gradle.kts
implementation("com.github.Paidwork-com.paidwork-connect-sdk:android:1.1.0")

// your button
PaidworkConnect.open(this, "blockfox", player.id)
```

**iOS** (iOS 13 and later). In Xcode: File > Add Package Dependencies, paste `https://github.com/Paidwork-com/paidwork-connect-sdk`.

```swift
import PaidworkConnect

Button("Connect Paidwork, get 500 coins") {
    Task { try await PaidworkConnect.open(app: "blockfox", player: player.id) }
}
```

**Unity** (2021.3 and later). In Package Manager: Add package from git URL:
`https://github.com/Paidwork-com/paidwork-connect-sdk.git?path=/unity#1.1.0`

```csharp
using Paidwork.Connect;

public void OnConnectButton() => PaidworkConnect.Open("blockfox", player.Id);
```

**React Native**: `npm install paidwork-connect`

```js
import { openConnect } from 'paidwork-connect/react-native';

<Button title="Connect Paidwork, get 500 coins" onPress={() => openConnect('blockfox', player.id)} />
```

**Web**

```html
<button id="connect">Connect Paidwork, get 500 coins</button>
<script type="module">
  import { openConnect } from 'https://cdn.jsdelivr.net/gh/Paidwork-com/paidwork-connect-sdk@1.1.0/js/index.js';
  document.getElementById('connect').onclick = () => openConnect('blockfox', '88120');
</script>
```

Another language or engine? Open `https://www.paidwork.com/connect/<your app>?player=<your ID>` in the browser. That is all the button does.

### Your offerwall

| Platform | Open it |
|---|---|
| Flutter | `connect.openOfferwall(player.id)` |
| Android | `PaidworkConnect.openOfferwall(this, "blockfox", player.id)` |
| iOS | `try await PaidworkConnect.openOfferwall(app: "blockfox", player: player.id)` |
| Unity | `PaidworkConnect.OpenOfferwall("blockfox", player.Id)` |
| React Native, web | `openOfferwall('blockfox', player.id)` |

It opens `https://www.paidwork.com/wall/<your app>?player=<your ID>` in the browser. For an iframe on your website: `offerwallLink('blockfox', player.id, { inFrame: true })`. For a web view, see [what it needs](https://ads.paidwork.com/developers/offerwall-app).

## 2. On your server

We send a POST with JSON for every event. Connect:

```json
{"event":"connected","player":"88120","app":"blockfox","time":"2026-12-26T12:00:00+00:00"}
```

| Event | Meaning |
|---|---|
| `connected` | The person connected an account. Give the reward now, once per player |
| `active` | A new person earned their first $1 on Paidwork. You are paid after a 30-day check |
| `disconnected` | The person disconnected your app. You get no more events about them |
| `test` | You pressed "Send a test" in the dashboard |

Offerwall:

```json
{"event":"reward","id":"ow_5512","player":"88120","coins":980,"currency":"coins","offer":"Dragon Nook: level 10","kind":"game","app":"blockfox","time":"2026-12-27T12:00:00+00:00","your_share_usd":"1.400","offer_id":"k3Vd9","country":"US"}
```

| Event | Meaning |
|---|---|
| `reward` | Add `coins` to the person, once per `id` |
| `reversal` | An earlier reward was taken back: take `coins` away, once per `id`. `reverses` is the id of the reward |
| `test` | You pressed "Send a test" in the dashboard |

The library returns all of these fields; in Connect calls the offerwall ones are empty. [What each field means](https://ads.paidwork.com/developers/offerwall-rewards).

Ignore events you do not know: new ones may be added.

**Three rules**

- Give the reward only from this call, never from your app. The app cannot know whether the person really connected.
- The same event can come more than once. Connect: remember which players already got the reward. Offerwall: remember the `id` of every call.
- Answer 200 within 8 seconds. Anything else is sent again for about two days.

Pass the **raw request body**, not parsed JSON, and keep the secret on the server.

**Node.js** ([js](js)): `npm install paidwork-connect`

```js
import express from 'express';
import { verifyCall, InvalidCallError } from 'paidwork-connect/server';

app.post('/paidwork', express.raw({ type: 'application/json' }), async (req, res) => {
  let call;
  try {
    call = verifyCall(req.body, req.get('Paidwork-Signature'), process.env.PAIDWORK_SECRET);
  } catch (e) {
    if (e instanceof InvalidCallError) return res.sendStatus(403);
    throw e;
  }
  if (call.event === 'connected') await giveRewardOnce(call.player);
  res.sendStatus(200);
});
```

**Offerwall.** The same function checks its calls. Give coins once per `id`:

```js
if (call.event === 'reward') await addCoinsOnce(call.id, call.player, call.coins);
if (call.event === 'reversal') await takeCoinsBackOnce(call.id, call.player, call.coins); // call.reverses is the id of the reward
```

The names in the other languages: `offerId` and `yourShareUsd` in JavaScript, PHP and Java, `offer_id` and `your_share_usd` in Python and Ruby, `OfferID` and `YourShareUSD` in Go, `OfferId` and `YourShareUsd` in C#.

**PHP** ([php](php), PHP 8.1 and later)

```php
use Paidwork\Connect\{Call, InvalidCall};

try {
    $call = Call::verify(file_get_contents('php://input'), $_SERVER['HTTP_PAIDWORK_SIGNATURE'] ?? null, $secret);
} catch (InvalidCall) {
    http_response_code(403);
    exit;
}
if ($call->event === 'connected') {
    giveRewardOnce($call->player);
}
```

Install: `composer require paidwork/connect`.

**Python** ([python](python), 3.10 and later)

```
pip install paidwork-connect
```

```python
from paidwork_connect import InvalidCall, verify_call

@app.post("/paidwork")
async def paidwork(request: Request):
    try:
        call = verify_call(await request.body(), request.headers.get("Paidwork-Signature"), SECRET)
    except InvalidCall:
        return Response(status_code=403)
    if call.event == "connected":
        await give_reward_once(call.player)
    return Response(status_code=200)
```

**Go** ([go](go), 1.22 and later)

```
go get github.com/Paidwork-com/paidwork-connect-sdk/go@v1.1.0
```

```go
call, err := paidworkconnect.VerifyCall(body, r.Header.Get(paidworkconnect.SignatureHeader), secret)
if errors.Is(err, paidworkconnect.ErrInvalidCall) {
	w.WriteHeader(http.StatusForbidden)
	return
}
```

**Java and Kotlin** ([java](java), 11 and later): JitPack `com.github.Paidwork-com.paidwork-connect-sdk:java:1.1.0`

```java
Call call = Call.verify(body, request.getHeader("Paidwork-Signature"), secret); // throws InvalidCallException
```

**C#** ([dotnet](dotnet), .NET 8 and later): `dotnet add package Paidwork.Connect`

```csharp
var call = PaidworkConnect.VerifyCall(body, Request.Headers["Paidwork-Signature"], secret); // throws InvalidCallException
```

**Ruby** ([ruby](ruby), 3.0 and later): `gem install paidwork-connect`

```ruby
# Gemfile
gem "paidwork-connect"

call = PaidworkConnect.verify_call(request.raw_post, request.headers["Paidwork-Signature"], secret) # raises InvalidCall
```

**Another language:** the header is `Paidwork-Signature: t=<unix time>,v1=<hex>`, where `v1` is the HMAC-SHA256 of `t + "." + body` with your secret. Compare in constant time and refuse calls more than 5 minutes old. [spec/vectors.json](spec/vectors.json) has cases to test against; every language here is tested with the same file.

## More from Paidwork

[Paidwork Ads MCP server](https://github.com/Paidwork-com/paidwork-ads-mcp): let an AI agent pay real people to test, compare, label or visit.

## Help

[Documentation](https://ads.paidwork.com/developers#connect) · [Issues](https://github.com/Paidwork-com/paidwork-connect-sdk/issues) · ads@paidwork.com

License: [MIT](LICENSE)
